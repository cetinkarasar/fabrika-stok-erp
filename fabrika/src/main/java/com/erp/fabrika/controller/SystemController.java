package com.erp.fabrika.controller;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/system")
public class SystemController {

    // HTTP GET /health: servisin ayakta olduğunu ve zaman damgasını basit bir JSON ile döner.
    @GetMapping("/health")
    public Map<String, Object> health() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("status", "UP");
        response.put("service", "fabrika");
        response.put("timestamp", Instant.now().toString());
        return response;
    }

    /** Auth modulu tani: /api/auth/health 404 ise once bunu deneyin (ayni uygulama). */
    @GetMapping("/auth-health")
    public Map<String, Object> authHealth() {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("auth", "ok");
        response.put("login", "POST /api/auth/login");
        response.put("ping", "GET /api/auth/ping");
        response.put("timestamp", Instant.now().toString());
        return response;
    }
}
