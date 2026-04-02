package com.datashieldsec.datashieldsec.admin;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CsrfTokenServiceTest {

    private final CsrfTokenService csrfTokenService = new CsrfTokenService();

    @Test
    void ensureTokenReturnsStableValueForSameSession() {
        MockHttpSession session = new MockHttpSession();

        String firstToken = csrfTokenService.ensureToken(session);
        String secondToken = csrfTokenService.ensureToken(session);

        assertEquals(firstToken, secondToken);
        assertTrue(csrfTokenService.isValid(session, firstToken));
    }

    @Test
    void invalidTokenIsRejected() {
        MockHttpSession session = new MockHttpSession();
        csrfTokenService.ensureToken(session);

        assertFalse(csrfTokenService.isValid(session, "wrong-token"));
    }
}
