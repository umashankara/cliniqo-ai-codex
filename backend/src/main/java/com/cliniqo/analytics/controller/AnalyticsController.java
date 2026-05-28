package com.cliniqo.analytics.controller;

import com.cliniqo.analytics.dto.DashboardResponse;
import com.cliniqo.analytics.service.AnalyticsService;
import com.cliniqo.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/analytics")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','CLINIC_ADMIN')")
public class AnalyticsController {
    private final AnalyticsService analyticsService;
    public AnalyticsController(AnalyticsService analyticsService) { this.analyticsService = analyticsService; }
    @Operation(summary = "Dashboard metrics") @GetMapping("/dashboard") public ApiResponse<DashboardResponse> dashboard() { return ApiResponse.success(analyticsService.dashboard()); }
    @Operation(summary = "Appointment analytics") @GetMapping("/appointments") public ApiResponse<DashboardResponse> appointments() { return ApiResponse.success(analyticsService.dashboard()); }
}
