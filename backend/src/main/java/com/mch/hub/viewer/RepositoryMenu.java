package com.mch.hub.viewer;

import ca.bkaw.mch.repository.MchRepository;
import ca.bkaw.mch.repository.TrackedWorld;
import ca.bkaw.mch.viewer.standalone.CommitMenu;
import ca.bkaw.mch.viewer.standalone.Dialog;
import ca.bkaw.mch.viewer.standalone.ViewerMenu;
import ca.bkaw.mch.viewer.standalone.protocol.PlayerConnection;
import com.mch.hub.domain.OrganizationEntity;
import com.mch.hub.domain.RepositoryEntity;
import com.mch.hub.domain.UserEntity;
import com.mch.hub.dto.RepositoryDto;
import com.mch.hub.service.RepositoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Lets the player choose a user or organization and then a repository, before choosing a commit.
 */
@Component
public class RepositoryMenu implements ViewerMenu {
    private static final Logger LOGGER = LoggerFactory.getLogger(RepositoryMenu.class);
    private static final String TITLE = "Mch Hub";

    /**
     * A user or organization. The details contain the slug, which is unique for all owners.
     */
    private record Owner(String name, String details) {
        static Owner of(RepositoryEntity repository) {
            OrganizationEntity organization = repository.getOwnerOrganization();
            if (organization != null) {
                return new Owner(organization.getDisplayName(), "Organization: " + organization.getSlug());
            }
            UserEntity user = repository.getOwnerUser();
            return new Owner(user.getDisplayName(), "User: " + user.getUsername());
        }
    }

    private final RepositoryService repositoryService;

    public RepositoryMenu(RepositoryService repositoryService) {
        this.repositoryService = repositoryService;
    }

    @Override
    public void open(PlayerConnection connection) throws IOException {
        // Owners without anything to view are not shown. There is no way to enter a password
        // in the menu, so protected repositories must not be available here.
        Map<Owner, List<RepositoryDto>> repositoriesByOwner = new TreeMap<>(
            Comparator.comparing(Owner::name, String.CASE_INSENSITIVE_ORDER).thenComparing(Owner::details)
        );
        for (RepositoryEntity repository : this.repositoryService.listPublicEntities()) {
            repositoriesByOwner.computeIfAbsent(Owner.of(repository), _ -> new ArrayList<>())
                .add(RepositoryService.toDto(repository));
        }
        if (repositoriesByOwner.isEmpty()) {
            // A dialog must have a button.
            Dialog.Button refresh = new Dialog.Button("Refresh", null, () -> this.open(connection));
            connection.showDialog(new Dialog(TITLE, "There are no public repositories", List.of(refresh)));
            return;
        }
        List<Dialog.Button> buttons = new ArrayList<>();
        repositoriesByOwner.forEach((owner, repositories) -> buttons.add(new Dialog.Button(
            owner.name(),
            owner.details(),
            () -> this.showRepositories(connection, owner, repositories)
        )));
        connection.showDialog(new Dialog(TITLE, "Choose a user or organization", buttons));
    }

    private void showRepositories(PlayerConnection connection, Owner owner, List<RepositoryDto> repositories) throws IOException {
        List<Dialog.Button> buttons = new ArrayList<>();
        Dialog dialog = new Dialog(TITLE, "Choose a repository of " + owner.name(), buttons);
        for (RepositoryDto repository : repositories) {
            buttons.add(new Dialog.Button(
                repository.name(),
                repository.description(),
                () -> this.openRepository(connection, repository, dialog)
            ));
        }
        buttons.add(new Dialog.Button("Back", null, () -> this.open(connection)));
        connection.showDialog(dialog);
    }

    private void openRepository(PlayerConnection connection, RepositoryDto dto, Dialog previous) throws IOException {
        MchRepository repository;
        Collection<TrackedWorld> worlds;
        boolean hasCommits;
        try {
            repository = MchRepository.of(Path.of(dto.storagePath()));
            repository.readConfiguration();
            worlds = repository.getConfiguration().getTrackedWorlds();
            hasCommits = repository.getHeadCommit() != null;
        } catch (IOException | RuntimeException e) {
            LOGGER.error("Failed to open the repository {}", dto.storagePath(), e);
            this.showMessage(connection, dto.name() + " could not be opened", previous);
            return;
        }
        if (worlds.isEmpty() || !hasCommits) {
            this.showMessage(connection, dto.name() + " has no commits to view", previous);
            return;
        }
        if (worlds.size() == 1) {
            new CommitMenu(repository, worlds.iterator().next()).open(connection);
            return;
        }
        // Commits are viewed one world at a time.
        List<Dialog.Button> buttons = new ArrayList<>();
        for (TrackedWorld world : worlds) {
            buttons.add(new Dialog.Button(world.getName(), null, () -> new CommitMenu(repository, world).open(connection)));
        }
        buttons.add(new Dialog.Button("Back", null, () -> connection.showDialog(previous)));
        connection.showDialog(new Dialog(TITLE, "Choose a world of " + dto.name(), buttons));
    }

    private void showMessage(PlayerConnection connection, String message, Dialog previous) throws IOException {
        connection.showDialog(new Dialog(
            TITLE, message, List.of(new Dialog.Button("Back", null, () -> connection.showDialog(previous)))
        ));
    }
}
