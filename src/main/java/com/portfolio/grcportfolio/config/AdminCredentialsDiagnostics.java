package com.portfolio.grcportfolio.config;

import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.Environment;
import org.springframework.core.env.PropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.env.SystemEnvironmentPropertySource;
import org.springframework.stereotype.Component;

/**
 * Startup diagnostics that tell the owner whether the admin credentials are
 * coming from the local .env file or are being overridden by OS environment
 * variables. OS environment variables take precedence over .env in Spring
 * Boot, so a stale ADMIN_USERNAME / ADMIN_PASSWORD_HASH left in an old
 * terminal session silently overrides .env and causes confusing
 * "Invalid credentials" failures.
 *
 * NEVER logs credential values — only which keys are supplied by OS env vars.
 */
@Component
public class AdminCredentialsDiagnostics implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminCredentialsDiagnostics.class);

    static final String USERNAME_KEY = "ADMIN_USERNAME";
    static final String HASH_KEY = "ADMIN_PASSWORD_HASH";

    private final Environment environment;

    public AdminCredentialsDiagnostics(Environment environment) {
        this.environment = environment;
    }

    @Override
    public void run(ApplicationArguments args) {
        List<String> overridden = new ArrayList<>();
        if (isProvidedByOsEnvironment(USERNAME_KEY)) {
            overridden.add(USERNAME_KEY);
        }
        if (isProvidedByOsEnvironment(HASH_KEY)) {
            overridden.add(HASH_KEY);
        }

        if (overridden.isEmpty()) {
            log.info("Admin credentials loaded from .env / configuration (no OS environment variable overrides detected).");
        } else {
            log.warn("Admin credentials are being supplied by OS environment variables ({}) which override .env. "
                    + "If this is unintended, close stale terminals or run: "
                    + "Remove-Item Env:ADMIN_USERNAME, Env:ADMIN_PASSWORD_HASH -ErrorAction SilentlyContinue",
                    String.join(", ", overridden));
        }
    }

    public boolean isProvidedByOsEnvironment(String key) {
        if (!(environment instanceof ConfigurableEnvironment configurable)) {
            return false;
        }
        for (PropertySource<?> source : configurable.getPropertySources()) {
            boolean isOsEnvironment =
                    StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME.equals(source.getName())
                    || source instanceof SystemEnvironmentPropertySource;
            if (isOsEnvironment && source.containsProperty(key)) {
                return true;
            }
        }
        return false;
    }
}
