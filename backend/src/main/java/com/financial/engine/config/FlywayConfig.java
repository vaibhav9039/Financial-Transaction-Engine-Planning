package com.financial.engine.config;

import org.springframework.boot.autoconfigure.flyway.FlywayMigrationStrategy;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FlywayConfig {

    @Bean
    public FlywayMigrationStrategy flywayMigrationStrategy() {
        return flyway -> {
            // Repair schema history table to resolve any migration checksum mismatches
            flyway.repair();
            // Execute database migrations
            flyway.migrate();
        };
    }
}
