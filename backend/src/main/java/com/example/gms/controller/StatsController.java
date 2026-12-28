package com.example.gms.controller;

import com.example.gms.common.ApiResponse;
import com.example.gms.dto.DashboardView;
import com.example.gms.dto.OfferingStats;
import com.example.gms.security.RequireRole;
import com.example.gms.service.StatsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stats")
public class StatsController {

    private final StatsService statsService;

    public StatsController(StatsService statsService) {
        this.statsService = statsService;
    }

    @GetMapping("/dashboard")
    public ApiResponse<DashboardView> dashboard() {
        return ApiResponse.ok(statsService.dashboard());
    }

    @GetMapping("/offering/{offeringId}")
    @RequireRole({"ADMIN", "TEACHER"})
    public ApiResponse<OfferingStats> offering(@PathVariable Long offeringId) {
        return ApiResponse.ok(statsService.offeringStats(offeringId));
    }
}
