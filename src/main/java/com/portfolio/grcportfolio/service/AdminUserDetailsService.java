package com.portfolio.grcportfolio.service;

import java.util.Optional;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * UserDetailsService for the single admin account. Credentials come from
 * AdminCredentialService (local credential file, with legacy .env hash as
 * fallback).
 *
 * Uses constant-time comparison implicitly via Spring Security's password
 * verification. Also guards against trivial user-enumeration oracle by
 * always throwing UsernameNotFoundException for unknown usernames.
 */
@Service
public class AdminUserDetailsService implements UserDetailsService {

    private final AdminCredentialService credentials;

    public AdminUserDetailsService(AdminCredentialService credentials) {
        this.credentials = credentials;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<AdminCredentialService.Resolved> current = credentials.resolved();
        if (current.isEmpty() || username == null || !current.get().username().equals(username)) {
            throw new UsernameNotFoundException("User not found");
        }
        return User.withUsername(current.get().username())
                .password(current.get().passwordHash())
                .roles("ADMIN")
                .build();
    }
}