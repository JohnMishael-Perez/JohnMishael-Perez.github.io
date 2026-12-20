package com.portfolio.grcportfolio.service;

import com.portfolio.grcportfolio.config.AdminProperties;
import com.portfolio.grcportfolio.store.AdminCredentialStore;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Single admin account credentials for local hosting.
 *
 * Source of truth is the local file data/admin/credentials.json, created by
 * the first-run setup page (/admin/setup) and updated from the Change
 * Password page (/admin/account). Passwords are BCrypt-hashed.
 *
 * For backward compatibility a legacy BCrypt hash configured through
 * .env / ADMIN_PASSWORD_HASH is still accepted while no local credential
 * file exists.
 */
@Service
public class AdminCredentialService {

    public record Resolved(String username, String passwordHash, boolean fromFile) {}

    public static final int MIN_PASSWORD_LENGTH = 8;
    public static final int MAX_PASSWORD_LENGTH = 100;
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9._-]{3,40}$");

    private final AdminCredentialStore store;
    private final AdminProperties properties;
    private final PasswordEncoder passwordEncoder;

    public AdminCredentialService(AdminCredentialStore store, AdminProperties properties,
                                  PasswordEncoder passwordEncoder) {
        this.store = store;
        this.properties = properties;
        this.passwordEncoder = passwordEncoder;
    }

    /** Effective credentials: local file first, legacy .env hash second. */
    public Optional<Resolved> resolved() {
        Optional<AdminCredentialStore.Credential> stored = store.load();
        if (stored.isPresent()) {
            AdminCredentialStore.Credential c = stored.get();
            return Optional.of(new Resolved(c.username(), c.passwordHash(), true));
        }
        String username = properties.getUsername();
        String hash = properties.getPasswordHash();
        if (username != null && !username.isBlank() && hash != null && !hash.isBlank()) {
            return Optional.of(new Resolved(username.trim(), hash.trim(), false));
        }
        return Optional.empty();
    }

    public boolean isConfigured() {
        return resolved().isPresent();
    }

    /** First-run setup is possible until a local credential file exists. */
    public boolean isSetupAvailable() {
        return store.load().isEmpty();
    }

    /** Suggested username for the setup form (legacy value or "admin"). */
    public String suggestedUsername() {
        return resolved().map(Resolved::username).orElse("admin");
    }

    /** First-run account creation. Returns validation errors (empty = saved). */
    public List<String> setup(String username, String password, String confirm) {
        if (!isSetupAvailable()) {
            return List.of("Admin account is already set up. Sign in and use Change Password instead.");
        }
        List<String> errors = new ArrayList<>();
        String name = username == null ? "" : username.trim();
        if (!USERNAME.matcher(name).matches()) {
            errors.add("Username must be 3-40 characters: letters, digits, dots, dashes or underscores.");
        }
        errors.addAll(validateNewPassword(password, confirm));
        if (!errors.isEmpty()) return errors;
        store.save(name, passwordEncoder.encode(password));
        return List.of();
    }

    /** Changes the password after verifying the current one. */
    public List<String> changePassword(String currentPassword, String newPassword, String confirm) {
        Optional<Resolved> current = resolved();
        if (current.isEmpty()) {
            return List.of("No admin account is configured yet.");
        }
        List<String> errors = new ArrayList<>();
        if (currentPassword == null
                || !passwordEncoder.matches(currentPassword, current.get().passwordHash())) {
            errors.add("Current password is incorrect.");
        }
        errors.addAll(validateNewPassword(newPassword, confirm));
        if (!errors.isEmpty()) return errors;
        store.save(current.get().username(), passwordEncoder.encode(newPassword));
        return List.of();
    }

    private List<String> validateNewPassword(String password, String confirm) {
        List<String> errors = new ArrayList<>();
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            errors.add("Password must be at least " + MIN_PASSWORD_LENGTH + " characters.");
        } else if (password.length() > MAX_PASSWORD_LENGTH) {
            errors.add("Password is too long (maximum " + MAX_PASSWORD_LENGTH + " characters).");
        }
        if (password != null && !password.equals(confirm)) {
            errors.add("Passwords do not match.");
        }
        return errors;
    }
}
