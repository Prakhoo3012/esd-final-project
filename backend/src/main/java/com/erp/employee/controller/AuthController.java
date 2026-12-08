package com.erp.employee.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class AuthController {
    /** Tells the React app who is logged in and with which role. */
    @GetMapping("/api/me")
    public Map<String, String> me(@AuthenticationPrincipal OidcUser user) {
        boolean admin = user.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        return Map.of(
            "name", String.valueOf(user.getFullName()),
            "email", user.getEmail(),
            "picture", user.getPicture() == null ? "" : user.getPicture(),
            "role", admin ? "ADMIN" : "USER");
    }
}
