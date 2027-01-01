package com.mch.hub.viewer;

import ca.bkaw.mch.viewer.standalone.Server;
import ca.bkaw.mch.viewer.standalone.data.MinecraftData;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.io.IOException;

/**
 * Runs the Minecraft server that lets players view repositories in-game.
 */
@Service
public class MchViewerService {
    private static final Logger LOGGER = LoggerFactory.getLogger(MchViewerService.class);

    private final MchViewerSettings initialSettings;
    private final RepositoryMenu menu;
    // Held while running, since the port and the data directory can only be used by one
    // server at a time. A new server waits here until the previous one has stopped.
    private final Object runLock = new Object();
    private Thread thread;
    private Server server;

    public MchViewerService(MchViewerSettings initialSettings, RepositoryMenu menu) {
        this.initialSettings = initialSettings;
        this.menu = menu;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void startInitial() {
        this.applySettings(this.initialSettings);
    }

    /**
     * Restart the server with new settings, or only stop it if the settings disable it.
     */
    public synchronized void applySettings(MchViewerSettings settings) {
        this.stop();
        if (!settings.enabled()) {
            LOGGER.info("The mch viewer is disabled");
            return;
        }
        this.thread = Thread.ofPlatform().daemon().name("mch-viewer").start(() -> {
            synchronized (this.runLock) {
                this.run(settings);
            }
        });
    }

    /**
     * Stop the server and disconnect all players. Does nothing if it is not running.
     */
    @PreDestroy
    public synchronized void stop() {
        if (this.thread != null) {
            this.thread.interrupt();
            this.thread = null;
        }
        if (this.server != null) {
            try {
                this.server.close();
            } catch (IOException e) {
                LOGGER.warn("Failed to close mch viewer", e);
            }
            this.server = null;
        }
    }

    private void run(MchViewerSettings settings) {
        if (Thread.currentThread().isInterrupted()) {
            return; // Stopped before it started.
        }
        try {
            LOGGER.info("Starting mch viewer for Minecraft {}", settings.minecraftVersion());
            MinecraftData data = MinecraftData.load(settings.minecraftVersion(), settings.dataPath());
            Server newServer;
            synchronized (this) {
                if (Thread.currentThread().isInterrupted()) {
                    return; // Stopped while loading.
                }
                newServer = new Server(settings.port(), data, this.menu);
                this.server = newServer;
            }
            newServer.start();
        } catch (IOException | RuntimeException e) {
            if (!Thread.currentThread().isInterrupted()) {
                LOGGER.error("Failed to start mch viewer", e);
            }
        }
    }
}
