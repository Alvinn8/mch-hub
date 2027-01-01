package com.mch.hub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class MchHubApplication {
    public static void main(String[] args) {
        SpringApplication.run(MchHubApplication.class, args);
    }
}
