package com.portfolio.grcportfolio.store;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/**
 * Local file storage for the single admin account's credentials
 * (data/admin/credentials.json). The password is stored ONLY as a BCrypt
 * hash — never in plain text. Mirrors the other stores: synchronized access,
 * atomic temp-file writes.
 */
@Component
public class AdminCredentialStore {

    private static final String FILE = "credentials.json";

    public record Credential(String username, String passwordHash, String updatedAt) {}

    private final Path dataDir;
    private final ObjectMapper objectMapper;
    private final Object lock = new Object();

    public AdminCredentialStore(@Value("${app.admin.data-dir:./data/admin}") String dataDir) {
        this.dataDir = Path.of(dataDir).toAbsolutePath().normalize();
        this.objectMapper = JsonMapper.builder().build();
    }

    public Optional<Credential> load() {
        synchronized (lock) {
            Path file = dataDir.resolve(FILE);
            if (!Files.exists(file)) return Optional.empty();
            try {
                Credential c = objectMapper.readValue(Files.readString(file), Credential.class);
                if (c == null || c.username() == null || c.username().isBlank()
                        || c.passwordHash() == null || c.passwordHash().isBlank()) {
                    return Optional.empty();
                }
                return Optional.of(c);
            } catch (Exception e) {
                throw new IllegalStateException("Admin credentials file is unreadable: " + file, e);
            }
        }
    }

    public Credential save(String username, String passwordHash) {
        synchronized (lock) {
            Credential c = new Credential(username, passwordHash, LocalDateTime.now().toString());
            Path target = dataDir.resolve(FILE);
            try {
                Files.createDirectories(dataDir);
                String json = objectMapper.writeValueAsString(c);
                Path tmp = Files.createTempFile(dataDir, "credentials-", ".tmp");
                Files.writeString(tmp, json);
                try {
                    Files.move(tmp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
                }
            } catch (IOException e) {
                throw new IllegalStateException("Cannot save admin credentials to " + target, e);
            }
            return c;
        }
    }

    public Path directory() {
        return dataDir;
    }
}
