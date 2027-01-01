package com.mch.hub.viewer;

import ca.bkaw.mch.viewer.standalone.MchViewerStandalone;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.nio.file.Path;

/**
 * Settings for the mch viewer.
 *
 * @param enabled Whether to run the server.
 * @param port The port to listen on.
 * @param minecraftVersion The Minecraft version that players connect with.
 * @param dataPath The directory to store generated Minecraft data in.
 */
@ConfigurationProperties("mch-viewer")
public record MchViewerSettings(
    @DefaultValue("true") boolean enabled,
    @DefaultValue("" + MchViewerStandalone.DEFAULT_PORT) int port,
    @DefaultValue(MchViewerStandalone.DEFAULT_MINECRAFT_VERSION) String minecraftVersion,
    Path dataPath
) {}
