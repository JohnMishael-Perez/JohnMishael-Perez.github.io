package com.portfolio.grcportfolio.security;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Service;

/**
 * In-memory, per-(IP + username) counter for failed login attempts.
 *
 * SCOPE: application-level, per JVM. This is a rate-limiting / abuse
 * mitigation for a single-owner portfolio, NOT a DoS defense. Real DDoS or
 * distributed credential-stuffing protection requires infrastructure-level
 * controls (Cloudflare, WAF, reverse-proxy rate limits).
 *
 * Design:
 *   - Window: 15 minutes from the first failure in the window.
 *   - Threshold: 5 failures within the window => blocked until window expires.
 *   - Blocked requests do NOT extend the window (prevents indefinite lockout).
 *   - No persistent account lockout.
 */
@Service
public class LoginAttemptService {

    private static final int MAX_ATTEMPTS = 5;
    private static final Duration WINDOW = Duration.ofMinutes(15);

    private record AttemptState(int count, Instant firstAttemptAt) {
        boolean windowExpired() {
            return firstAttemptAt.plus(WINDOW).isBefore(Instant.now());
        }
        boolean isBlocked() {
            return !windowExpired() && count >= MAX_ATTEMPTS;
        }
        AttemptState increment() {
            return new AttemptState(count + 1, firstAttemptAt);
        }
    }

    private final Map<String, AttemptState> states = new ConcurrentHashMap<>();

    public boolean isBlocked(String ip, String username) {
        AttemptState state = states.get(key(ip, username));
        return state != null && state.isBlocked();
    }

    public void recordFailure(String ip, String username) {
        states.compute(key(ip, username), (k, current) -> {
            if (current == null || current.windowExpired()) {
                return new AttemptState(1, Instant.now());
            }
            return current.increment();
        });
    }

    public void recordSuccess(String ip, String username) {
        states.remove(key(ip, username));
    }

    private String key(String ip, String username) {
        return (ip == null ? "?" : ip) + "|" + (username == null ? "" : username);
    }
}