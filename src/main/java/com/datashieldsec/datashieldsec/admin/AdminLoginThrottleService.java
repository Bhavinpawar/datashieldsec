package com.datashieldsec.datashieldsec.admin;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

@Service
public class AdminLoginThrottleService {

    private static final int MAX_FAILURES = 5;
    private static final Duration LOCK_DURATION = Duration.ofMinutes(15);

    private final Map<String, AttemptState> attempts = new ConcurrentHashMap<>();

    public boolean isLocked(String key) {
        AttemptState state = attempts.get(key);
        if (state == null) {
            return false;
        }

        if (state.lockedUntil != null && state.lockedUntil.isAfter(Instant.now())) {
            return true;
        }

        if (state.lockedUntil != null && !state.lockedUntil.isAfter(Instant.now())) {
            attempts.remove(key);
        }

        return false;
    }

    public void recordFailure(String key) {
        attempts.compute(key, (ignored, state) -> {
            AttemptState current = state == null ? new AttemptState() : state;
            current.failures++;

            if (current.failures >= MAX_FAILURES) {
                current.lockedUntil = Instant.now().plus(LOCK_DURATION);
            }

            return current;
        });
    }

    public void reset(String key) {
        attempts.remove(key);
    }

    private static final class AttemptState {
        private int failures;
        private Instant lockedUntil;
    }
}
