package com.portfolio.grcportfolio.config;

import com.portfolio.grcportfolio.security.LoginAttemptService;
import com.portfolio.grcportfolio.security.LoginRateLimitFilter;
import com.portfolio.grcportfolio.security.SecurityAuthFailureHandler;
import com.portfolio.grcportfolio.security.SecurityAuthSuccessHandler;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.header.HeaderWriter;
import org.springframework.security.web.header.writers.ContentSecurityPolicyHeaderWriter;
import org.springframework.security.web.header.writers.DelegatingRequestMatcherHeaderWriter;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.security.web.header.writers.frameoptions.XFrameOptionsHeaderWriter;
import org.springframework.security.web.util.matcher.RequestMatcher;

@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(AdminProperties.class)
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public SecurityFilterChain filterChain(
            HttpSecurity http,
            LoginAttemptService loginAttemptService
    ) throws Exception {

        String csp = String.join("; ",
            "default-src 'self'",
            "script-src 'self'",
            "style-src 'self' https://fonts.googleapis.com",
            "font-src 'self' https://fonts.gstatic.com",
            "img-src 'self' data: https:",
            "connect-src 'self'",
            "frame-ancestors 'none'",
            "base-uri 'self'",
            "form-action 'self'"
        );

        String previewCsp = String.join("; ",
            "default-src 'self'",
            "script-src 'self'",
            "style-src 'self' https://fonts.googleapis.com",
            "font-src 'self' https://fonts.gstatic.com",
            "img-src 'self' data: https:",
            "connect-src 'self'",
            "frame-ancestors 'self'",
            "base-uri 'self'",
            "form-action 'self'"
        );

        // The Website Builder embeds the authenticated draft preview in a
        // same-origin iframe, so /admin/preview/** allows same-origin framing
        // only. Every other route keeps frame-ancestors 'none' + DENY.
        RequestMatcher previewMatcher = request -> {
            String uri = request.getRequestURI();
            return uri != null && uri.startsWith("/admin/preview");
        };
        RequestMatcher nonPreview = request -> !previewMatcher.matches(request);
        HeaderWriter defaultCspWriter = new ContentSecurityPolicyHeaderWriter(csp);
        HeaderWriter previewCspWriter = new ContentSecurityPolicyHeaderWriter(previewCsp);
        HeaderWriter denyFrameOptions =
                new XFrameOptionsHeaderWriter(XFrameOptionsHeaderWriter.XFrameOptionsMode.DENY);
        HeaderWriter sameOriginFrameOptions =
                new XFrameOptionsHeaderWriter(XFrameOptionsHeaderWriter.XFrameOptionsMode.SAMEORIGIN);

        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    "/", "/home",
                    "/projects/**",
                    "/css/**", "/js/**", "/images/**", "/fonts/**",
                    "/favicon.ico", "/error"
                ).permitAll()
                .requestMatchers("/admin/login", "/admin/setup").permitAll()
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/admin/login")
                .loginProcessingUrl("/admin/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .successHandler(new SecurityAuthSuccessHandler(loginAttemptService))
                .failureHandler(new SecurityAuthFailureHandler(loginAttemptService))
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/admin/logout")
                .logoutSuccessUrl("/admin/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            )
            .sessionManagement(session -> session
                .sessionFixation(sessionFixation -> sessionFixation.changeSessionId())
                .maximumSessions(1)
                .maxSessionsPreventsLogin(false)
            )
            .headers(headers -> headers
                .addHeaderWriter(new DelegatingRequestMatcherHeaderWriter(nonPreview, defaultCspWriter))
                .addHeaderWriter(new DelegatingRequestMatcherHeaderWriter(previewMatcher, previewCspWriter))
                .referrerPolicy(rp -> rp.policy(
                    ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                .frameOptions(frame -> frame.disable())
                .addHeaderWriter(new DelegatingRequestMatcherHeaderWriter(nonPreview, denyFrameOptions))
                .addHeaderWriter(new DelegatingRequestMatcherHeaderWriter(previewMatcher, sameOriginFrameOptions))
                .httpStrictTransportSecurity(hsts -> hsts
                    .includeSubDomains(true)
                    .maxAgeInSeconds(31_536_000))
                .permissionsPolicy(pp -> pp.policy(
                    "camera=(), microphone=(), geolocation=(), payment=()"))
            )
            .addFilterBefore(
                new LoginRateLimitFilter(loginAttemptService),
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}