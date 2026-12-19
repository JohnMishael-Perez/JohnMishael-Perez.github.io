package com.portfolio.grcportfolio.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;

/**
 * Records a failed login attempt and redirects to /admin/login?error.
 * NEVER logs the submitted password, CSRF token, or session ID.
 */
public class SecurityAuthFailureHandler extends SimpleUrlAuthenticationFailureHandler {

    private static final Logger log = LoggerFactory.getLogger(SecurityAuthFailureHandler.class);

    private final LoginAttemptService loginAttemptService;

    public SecurityAuthFailureHandler(LoginAttemptService loginAttemptService) {
        super("/admin/login?error");
        this.loginAttemptService = loginAttemptService;
    }

    @Override
    public void onAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception
    ) throws java.io.IOException, jakarta.servlet.ServletException {

        String ip = request.getRemoteAddr();
        String username = request.getParameter("username");
        String safeUsername = (username == null || username.isBlank())
                ? "<empty>"
                : (username.length() > 80 ? username.substring(0, 80) + "..." : username);

        if (username != null && !username.isBlank()) {
            loginAttemptService.recordFailure(ip, username);
        }

        log.warn("Login failed. username={} ip={} reason={}",
                safeUsername, ip, exception.getClass().getSimpleName());

        super.onAuthenticationFailure(request, response, exception);
    }
}