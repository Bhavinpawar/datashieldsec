package com.datashieldsec.datashieldsec.admin;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class SecurityModelAttributes {

    private final CsrfTokenService csrfTokenService;

    public SecurityModelAttributes(CsrfTokenService csrfTokenService) {
        this.csrfTokenService = csrfTokenService;
    }

    @ModelAttribute("csrfToken")
    public String csrfToken(HttpSession session) {
        return csrfTokenService.ensureToken(session);
    }
}
