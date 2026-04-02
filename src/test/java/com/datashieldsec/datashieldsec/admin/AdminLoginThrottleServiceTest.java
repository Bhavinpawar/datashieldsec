package com.datashieldsec.datashieldsec.admin;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AdminLoginThrottleServiceTest {

    @Test
    void keyLocksAfterFiveFailures() {
        AdminLoginThrottleService service = new AdminLoginThrottleService();
        String key = "login|127.0.0.1|admin";

        for (int i = 0; i < 4; i++) {
            service.recordFailure(key);
            assertFalse(service.isLocked(key));
        }

        service.recordFailure(key);

        assertTrue(service.isLocked(key));
    }

    @Test
    void resetClearsLockState() {
        AdminLoginThrottleService service = new AdminLoginThrottleService();
        String key = "mfa|127.0.0.1";

        for (int i = 0; i < 5; i++) {
            service.recordFailure(key);
        }

        assertTrue(service.isLocked(key));

        service.reset(key);

        assertFalse(service.isLocked(key));
    }
}
