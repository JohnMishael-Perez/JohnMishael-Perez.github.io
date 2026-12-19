package com.portfolio.grcportfolio;

import com.portfolio.grcportfolio.config.AdminCredentialsDiagnostics;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.StandardEnvironment;
import org.springframework.core.env.SystemEnvironmentPropertySource;

import static org.assertj.core.api.Assertions.assertThat;

class AdminCredentialsDiagnosticsTest {

    private static StandardEnvironment environmentWithOsVars(Map<String, Object> vars) {
        StandardEnvironment environment = new StandardEnvironment();
        environment.getPropertySources().remove(StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME);
        environment.getPropertySources().addFirst(new SystemEnvironmentPropertySource(
                StandardEnvironment.SYSTEM_ENVIRONMENT_PROPERTY_SOURCE_NAME, vars));
        return environment;
    }

    @Test
    void detectsOverridesFromOsEnvironment() {
        AdminCredentialsDiagnostics diagnostics = new AdminCredentialsDiagnostics(
                environmentWithOsVars(Map.of(
                        "ADMIN_USERNAME", "someone",
                        "ADMIN_PASSWORD_HASH", "not-a-real-hash")));

        assertThat(diagnostics.isProvidedByOsEnvironment("ADMIN_USERNAME")).isTrue();
        assertThat(diagnostics.isProvidedByOsEnvironment("ADMIN_PASSWORD_HASH")).isTrue();
    }

    @Test
    void reportsNoOverrideWhenOsEnvironmentIsEmpty() {
        AdminCredentialsDiagnostics diagnostics = new AdminCredentialsDiagnostics(
                environmentWithOsVars(Map.of()));

        assertThat(diagnostics.isProvidedByOsEnvironment("ADMIN_USERNAME")).isFalse();
        assertThat(diagnostics.isProvidedByOsEnvironment("ADMIN_PASSWORD_HASH")).isFalse();
    }

    @Test
    void dotEnvValuesAreNotTreatedAsOsOverrides() {
        StandardEnvironment environment = environmentWithOsVars(Map.of());
        environment.getPropertySources().addLast(new MapPropertySource(
                "Config resource 'file [.env]'", Map.of("ADMIN_PASSWORD_HASH", "from-env-file")));

        AdminCredentialsDiagnostics diagnostics = new AdminCredentialsDiagnostics(environment);

        assertThat(diagnostics.isProvidedByOsEnvironment("ADMIN_PASSWORD_HASH")).isFalse();
        assertThat(diagnostics.isProvidedByOsEnvironment("ADMIN_USERNAME")).isFalse();
    }
}
