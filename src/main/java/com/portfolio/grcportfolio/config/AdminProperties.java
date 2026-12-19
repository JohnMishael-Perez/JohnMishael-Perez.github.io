package com.portfolio.grcportfolio.config;

import jakarta.annotation.PostConstruct;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Binds the single initial administrator credential from environment variables
 * (ADMIN_USERNAME and ADMIN_PASSWORD_HASH). Startup fails hard if either is
 * missing or malformed.
 *
 * Phase 3 limitation: a single in-memory admin account. No database, no
 * self-service password reset, no user enumeration protection beyond Spring
 * Security defaults. A persistent user table is deferred.
 */
@ConfigurationProperties(prefix = "app.admin")
public class AdminProperties {

    private String username;

    private String passwordHash;

    public String getUsername() { return username; }

    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }

    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    @PostConstruct
    void validate() {
        if (username == null || username.isBlank()) {
            throw new IllegalStateException(
                "ADMIN_USERNAME environment variable is required. " +
                "See .env.example for setup instructions."
            );
        }
        if (passwordHash == null || passwordHash.isBlank()) {
            throw new IllegalStateException(
                "ADMIN_PASSWORD_HASH environment variable is required. " +
                "It must be a BCrypt hash beginning with $2a/, $2b/, or $2y/."
            );
        }
        if (!passwordHash.startsWith("$2")) {
            throw new IllegalStateException(
                "ADMIN_PASSWORD_HASH must be a BCrypt hash. " +
                "Plaintext passwords are not accepted."
            );
        }
    }
}