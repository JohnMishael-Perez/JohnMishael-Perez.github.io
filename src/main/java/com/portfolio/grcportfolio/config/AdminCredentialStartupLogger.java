package com.portfolio.grcportfolio.config;

import com.portfolio.grcportfolio.service.AdminCredentialService;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * Logs (without ever printing credential values) which credential source is
 * active at startup, so the owner knows where to manage the admin password.
 */
@Component
public class AdminCredentialStartupLogger {

    private static final Logger log = LoggerFactory.getLogger(AdminCredentialStartupLogger.class);

    private final AdminCredentialService credentials;

    public AdminCredentialStartupLogger(AdminCredentialService credentials) {
        this.credentials = credentials;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void logCredentialSource() {
        Optional<AdminCredentialService.Resolved> current = credentials.resolved();
        if (current.isEmpty()) {
            log.info("Admin account is not configured yet. Open http://localhost:8080/admin/setup to create your admin username and password.");
        } else if (current.get().fromFile()) {
            log.info("Admin account loaded from the local credential file (data/admin/credentials.json).");
        } else {
            log.info("Admin account is using legacy .env credentials. Open /admin/setup on the running app to create a local password file.");
        }
    }
}
