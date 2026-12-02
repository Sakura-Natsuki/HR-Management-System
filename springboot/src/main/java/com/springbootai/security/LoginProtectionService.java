package com.springbootai.security;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 单例登录保护器，分别记录登录和注册的连续失败次数。
 */
@Service
public class LoginProtectionService {
    private static final int MAX_FAILURES = 10;
    private static final Duration LOCK_DURATION = Duration.ofSeconds(30);

    private final Map<String, AttemptState> loginAttempts = new ConcurrentHashMap<>();
    private final Map<String, AttemptState> registerAttempts = new ConcurrentHashMap<>();

    public AttemptCheck check(String scope, String account) {
        AttemptState state = attempts(scope).computeIfAbsent(
                normalize(account),
                ignored -> new AttemptState()
        );
        synchronized (state) {
            Instant now = Instant.now();
            if (state.lockedUntil != null && now.isBefore(state.lockedUntil)) {
                long seconds = Math.max(1, Duration.between(now, state.lockedUntil).toSeconds() + 1);
                return new AttemptCheck(false, (int) seconds);
            }
            if (state.lockedUntil != null) {
                state.failures = 0;
                state.lockedUntil = null;
            }
            return new AttemptCheck(true, 0);
        }
    }

    public FailureResult recordFailure(String scope, String account) {
        AttemptState state = attempts(scope).computeIfAbsent(
                normalize(account),
                ignored -> new AttemptState()
        );
        synchronized (state) {
            state.failures++;
            if (state.failures >= MAX_FAILURES) {
                state.failures = 0;
                state.lockedUntil = Instant.now().plus(LOCK_DURATION);
                return new FailureResult(true, (int) LOCK_DURATION.toSeconds());
            }
            return new FailureResult(false, 0);
        }
    }

    public void clear(String scope, String account) {
        attempts(scope).remove(normalize(account));
    }

    private Map<String, AttemptState> attempts(String scope) {
        return "register".equals(scope) ? registerAttempts : loginAttempts;
    }

    private String normalize(String account) {
        return account == null ? "" : account.trim().toLowerCase(Locale.ROOT);
    }

    public record AttemptCheck(boolean allowed, int remainingSeconds) {
    }

    public record FailureResult(boolean locked, int remainingSeconds) {
    }

    private static final class AttemptState {
        private int failures;
        private Instant lockedUntil;
    }
}
