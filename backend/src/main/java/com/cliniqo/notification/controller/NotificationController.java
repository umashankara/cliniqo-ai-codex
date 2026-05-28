package com.cliniqo.notification.controller;

import com.cliniqo.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/notifications")
@PreAuthorize("hasRole('CLINIC_ADMIN')")
public class NotificationController {
    @Operation(summary = "List notifications")
    @GetMapping public ApiResponse<List<Map<String, String>>> list() { return ApiResponse.success(List.of()); }
    @Operation(summary = "Retry notification")
    @PostMapping("/{id}/retry") public ApiResponse<Void> retry() { return ApiResponse.success(null, "Retry queued"); }
}
