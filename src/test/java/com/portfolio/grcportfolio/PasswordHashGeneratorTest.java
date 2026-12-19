package com.portfolio.grcportfolio;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

class PasswordHashGeneratorTest {

    @Test
    void generate() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder(12);
        String password = System.getenv("GEN_PASSWORD");
        if (password == null || password.isBlank()) {
            System.out.println("NO_PASSWORD_SET (set $env:GEN_PASSWORD before running)");
            return;
        }
        String hash = System.getenv("GEN_HASH");
        if (hash != null && !hash.isBlank()) {
            System.out.println("MATCH=" + encoder.matches(password, hash.trim()));
            return;
        }
        System.out.println("BCRYPT_HASH=" + encoder.encode(password));
    }
}