package com.portfolio.grcportfolio.service;

import com.portfolio.grcportfolio.config.AdminProperties;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * In-memory UserDetailsService for the single admin account defined in
 * AdminProperties (from environment variables).
 *
 * Uses constant-time comparison implicitly via Spring Security's password
 * verification. Also guards against trivial user-enumeration oracle by
 * always throwing UsernameNotFoundException for unknown usernames.
 */
@Service
public class AdminUserDetailsService implements UserDetailsService {

    private final AdminProperties adminProperties;

    public AdminUserDetailsService(AdminProperties adminProperties) {
        this.adminProperties = adminProperties;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if (username == null || !adminProperties.getUsername().equals(username)) {
            throw new UsernameNotFoundException("User not found");
        }
        return User.withUsername(adminProperties.getUsername())
                .password(adminProperties.getPasswordHash())
                .roles("ADMIN")
                .build();
    }
}