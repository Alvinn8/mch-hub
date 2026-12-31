package com.mch.hub.controller;

import com.mch.hub.dto.VersionDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/version")
public class VersionController {
    private static final Logger LOGGER = LoggerFactory.getLogger(VersionController.class);

    private final VersionDto version;

    // mchVersion comes from gradle.properties
    public VersionController(
        @Value("${mchHubVersion}") String mchHubVersion,
        @Value("${mchVersion}") String mchVersion
    ) {
        this.version = new VersionDto(mchHubVersion, mchVersion);
        LOGGER.info("Mch Hub version {}, mch version {}", mchHubVersion, mchVersion);
    }

    @GetMapping
    public VersionDto getVersion() {
        return version;
    }
}
