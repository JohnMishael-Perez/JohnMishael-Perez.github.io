package com.portfolio.grcportfolio.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;

/**
 * Clears the failed-attempt counter for this (IP + username) on success
 * and redirects to the dashboard.
 */
public class SecurityAuthSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private static final Logger log = LoggerFactory.getLogger(SecurityAuthSuccessHandler.class);

    private final LoginAttemptService loginAttemptService;

    public SecurityAuthSuccessHandler(LoginAttemptService loginAttemptService) {
        super("/admin/dashboard");
        this.loginAttemptService = loginAttemptService;
    }

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws java.io.IOException, jakarta.servlet.ServletException {

        String ip = request.getRemoteAddr();
        String username = authentication.getName();
        loginAttemptService.recordSuccess(ip, username);
        log.info("Login succeeded. username={} ip={}", username, ip);
        super.onAuthenticationSuccess(request, response, authentication);
    }
}