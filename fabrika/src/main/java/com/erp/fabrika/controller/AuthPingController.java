package com.erp.fabrika.controller;

import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * AuthService / JWT bagimliligi olmadan /api/auth altinda canlilik kontrolu.
 * AuthController yuklenmese bile bu uc aciksa en azindan DispatcherServlet calisiyordur.
 */
@RestController
public class AuthPingController {

    @GetMapping("/api/auth/ping")
    public Map<String, String> ping() {
        return Map.of("ping", "ok", "module", "auth-ping");
    }
}
