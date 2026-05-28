package com.cliniqo.patient.controller;

import com.cliniqo.common.dto.ApiResponse;
import com.cliniqo.common.dto.PaginatedResponse;
import com.cliniqo.patient.dto.PatientDtos.PatientRequest;
import com.cliniqo.patient.dto.PatientDtos.PatientResponse;
import com.cliniqo.patient.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/patients")
@PreAuthorize("hasAnyRole('CLINIC_ADMIN','RECEPTIONIST','DOCTOR')")
public class PatientController {
    private final PatientService patientService;
    public PatientController(PatientService patientService) { this.patientService = patientService; }
    @Operation(summary = "Create patient")
    @PreAuthorize("hasAnyRole('CLINIC_ADMIN','RECEPTIONIST')")
    @PostMapping public ApiResponse<PatientResponse> create(@Valid @RequestBody PatientRequest request) { return ApiResponse.success(patientService.create(request), "Patient created"); }
    @Operation(summary = "List patients")
    @GetMapping public ApiResponse<PaginatedResponse<PatientResponse>> list(@RequestParam(required = false) String search, Pageable pageable) { return ApiResponse.success(patientService.list(search, pageable)); }
    @Operation(summary = "Get patient")
    @GetMapping("/{id}") public ApiResponse<PatientResponse> get(@PathVariable UUID id) { return ApiResponse.success(patientService.get(id)); }
    @Operation(summary = "Update patient")
    @PreAuthorize("hasAnyRole('CLINIC_ADMIN','RECEPTIONIST')")
    @PutMapping("/{id}") public ApiResponse<PatientResponse> update(@PathVariable UUID id, @Valid @RequestBody PatientRequest request) { return ApiResponse.success(patientService.update(id, request), "Patient updated"); }
}
