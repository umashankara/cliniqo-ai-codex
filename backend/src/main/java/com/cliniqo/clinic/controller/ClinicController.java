package com.cliniqo.clinic.controller;

import com.cliniqo.clinic.dto.ClinicDtos.ClinicRequest;
import com.cliniqo.clinic.dto.ClinicDtos.ClinicResponse;
import com.cliniqo.clinic.dto.ClinicDtos.ClinicSettingsRequest;
import com.cliniqo.clinic.service.ClinicService;
import com.cliniqo.common.dto.ApiResponse;
import com.cliniqo.common.dto.PaginatedResponse;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/clinics")
public class ClinicController {
    private final ClinicService clinicService;

    public ClinicController(ClinicService clinicService) {
        this.clinicService = clinicService;
    }

    @Operation(summary = "Create clinic")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @PostMapping
    public ApiResponse<ClinicResponse> create(@Valid @RequestBody ClinicRequest request) {
        return ApiResponse.success(clinicService.create(request), "Clinic created");
    }

    @Operation(summary = "List clinics")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @GetMapping
    public ApiResponse<PaginatedResponse<ClinicResponse>> list(Pageable pageable) {
        return ApiResponse.success(clinicService.list(pageable));
    }

    @Operation(summary = "Get clinic")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','CLINIC_ADMIN')")
    @GetMapping("/{id}")
    public ApiResponse<ClinicResponse> get(@PathVariable UUID id) {
        return ApiResponse.success(clinicService.get(id));
    }

    @Operation(summary = "Update clinic")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','CLINIC_ADMIN')")
    @PutMapping("/{id}")
    public ApiResponse<ClinicResponse> update(@PathVariable UUID id, @Valid @RequestBody ClinicRequest request) {
        return ApiResponse.success(clinicService.update(id, request), "Clinic updated");
    }

    @Operation(summary = "Update clinic settings")
    @PreAuthorize("hasRole('CLINIC_ADMIN')")
    @PutMapping("/{id}/settings")
    public ApiResponse<ClinicResponse> updateSettings(@PathVariable UUID id, @Valid @RequestBody ClinicSettingsRequest request) {
        return ApiResponse.success(clinicService.updateSettings(id, request), "Settings updated");
    }

    @Operation(summary = "Update clinic status")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @PatchMapping("/{id}/status")
    public ApiResponse<ClinicResponse> updateStatus(@PathVariable UUID id, @RequestBody Map<String, Boolean> request) {
        return ApiResponse.success(clinicService.updateStatus(id, Boolean.TRUE.equals(request.get("active"))), "Status updated");
    }
}
