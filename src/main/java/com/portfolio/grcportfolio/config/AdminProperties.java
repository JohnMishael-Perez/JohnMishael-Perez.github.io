package com.portfolio.grcportfolio.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Legacy admin credential binding (ADMIN_USERNAME / ADMIN_PASSWORD_HASH from
 * .env or the environment). These values are OPTIONAL: the admin password is
 * normally created in the browser via the first-run setup page (/admin/setup)
 * and stored BCrypt-hashed in data/admin/credentials.json. When present and no
 * local credential file exists yet, these values still work as a fallback.
 *
 * The app starts even when nothing is configured; the login page then sends
 * the owner to /admin/setup.
 */
@ConfigurationProperties(prefix = "app.admin")
public class AdminProperties {

    private String username;

    private String passwordHash;

    public String getUsername() { return username; }

    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }

    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
}
