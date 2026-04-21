package com.erp.fabrika.controller;

import com.erp.fabrika.dto.AdminDashboardDTO;
import com.erp.fabrika.dto.DepoDashboardDTO;
import com.erp.fabrika.dto.StockTrendDto;
import com.erp.fabrika.service.DashboardService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private static final String ROLE_ADMIN = "ROLE_ADMIN";
    private static final String ROLE_DEPO = "ROLE_DEPO_SORUMLUSU";

    private final DashboardService dashboardService;

    @GetMapping("/summary")
    public ResponseEntity<?> summary() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Kimlik dogrulama gerekli.");
        }
        List<String> authorities =
                auth.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
        if (authorities.contains(ROLE_ADMIN)) {
            AdminDashboardDTO body = dashboardService.getAdminSummary();
            return ResponseEntity.ok(body);
        }
        if (authorities.contains(ROLE_DEPO)) {
            DepoDashboardDTO body = dashboardService.getDepoSorumlusuSummary(auth.getName());
            return ResponseEntity.ok(body);
        }
        throw new ResponseStatusException(
                HttpStatus.FORBIDDEN, "Dashboard yalnizca ADMIN veya DEPO_SORUMLUSU rolleri icindir.");
    }

    @GetMapping("/stock-trends")
    public List<StockTrendDto> stockTrends() {
        return dashboardService.getStockTrendsLast7Days();
    }
}
