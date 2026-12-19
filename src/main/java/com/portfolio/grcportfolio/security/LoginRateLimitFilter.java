package com.portfolio.grcportfolio.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.MediaType;
import org.springframework.web.filter.OncePerRequestFilter;

public class LoginRateLimitFilter extends OncePerRequestFilter {

    private static final String LOGIN_PATH = "/admin/login";

    private final LoginAttemptService loginAttemptService;

    public LoginRateLimitFilter(LoginAttemptService loginAttemptService) {
        this.loginAttemptService = loginAttemptService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain
    ) throws ServletException, IOException {

        if ("POST".equalsIgnoreCase(request.getMethod()) && LOGIN_PATH.equals(request.getRequestURI())) {
            String ip = request.getRemoteAddr();
            String username = request.getParameter("username");

            if (loginAttemptService.isBlocked(ip, username)) {
                response.setStatus(429);
                response.setContentType(MediaType.TEXT_HTML_VALUE);
                response.setHeader("Retry-After", "900");
                response.getWriter().write(
                    "<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"UTF-8\">" +
                    "<title>Too Many Attempts</title>" +
                    "<link rel=\"stylesheet\" href=\"/css/style.css\">" +
                    "</head><body class=\"rate-limit-page\">" +
                    "<div class=\"rate-limit-card\">" +
                    "<p class=\"rate-limit-code\">ERROR // 429</p>" +
                    "<h1 class=\"rate-limit-title\">Too Many Login Attempts</h1>" +
                    "<p class=\"rate-limit-text\">Please wait about 15 minutes before trying again.</p>" +
                    "</div></body></html>"
                );
                return;
            }
        }

        chain.doFilter(request, response);
    }
}