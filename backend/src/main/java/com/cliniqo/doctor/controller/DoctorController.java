package com.cliniqo.doctor.controller;

import com.cliniqo.common.dto.ApiResponse;
import com.cliniqo.common.dto.PaginatedResponse;
import com.cliniqo.doctor.dto.DoctorDtos.*;
import com.cliniqo.doctor.service.DoctorService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/doctors")
@PreAuthorize("hasAnyRole('SUPER_ADMIN','CLINIC_ADMIN','RECEPTIONIST','DOCTOR')")
public class DoctorController {
    private final DoctorService doctorService;
    public DoctorController(DoctorService doctorService) { this.doctorService = doctorService; }
    @Operation(summary = "Create doctor") @PreAuthorize("hasAnyRole('SUPER_ADMIN','CLINIC_ADMIN')")
    @PostMapping public ApiResponse<DoctorResponse> create(@Valid @RequestBody DoctorRequest request) { return ApiResponse.success(doctorService.create(request), "Doctor created"); }
    @Operation(summary = "List doctors") @GetMapping public ApiResponse<PaginatedResponse<DoctorResponse>> list(Pageable pageable) { return ApiResponse.success(doctorService.list(pageable)); }
    @Operation(summary = "Get doctor") @GetMapping("/{id}") public ApiResponse<DoctorResponse> get(@PathVariable UUID id) { return ApiResponse.success(doctorService.get(id)); }
    @Operation(summary = "Update doctor") @PreAuthorize("hasAnyRole('SUPER_ADMIN','CLINIC_ADMIN')")
    @PutMapping("/{id}") public ApiResponse<DoctorResponse> update(@PathVariable UUID id, @Valid @RequestBody DoctorRequest request) { return ApiResponse.success(doctorService.update(id, request), "Doctor updated"); }
    @Operation(summary = "Update doctor status") @PreAuthorize("hasAnyRole('SUPER_ADMIN','CLINIC_ADMIN')")
    @PatchMapping("/{id}/status") public ApiResponse<DoctorResponse> status(@PathVariable UUID id, @RequestBody Map<String, Boolean> request) { return ApiResponse.success(doctorService.updateStatus(id, Boolean.TRUE.equals(request.get("active"))), "Doctor status updated"); }
    @Operation(summary = "Get doctor schedules") @GetMapping("/{id}/schedules") public ApiResponse<List<ScheduleResponse>> schedules(@PathVariable UUID id) { return ApiResponse.success(doctorService.schedules(id)); }
    @Operation(summary = "Update doctor schedules") @PreAuthorize("hasAnyRole('SUPER_ADMIN','CLINIC_ADMIN')")
    @PutMapping("/{id}/schedules") public ApiResponse<List<ScheduleResponse>> updateSchedules(@PathVariable UUID id, @Valid @RequestBody List<ScheduleRequest> request) { return ApiResponse.success(doctorService.updateSchedules(id, request), "Schedules updated"); }
    @Operation(summary = "Check doctor availability") @GetMapping("/{id}/availability") public ApiResponse<AvailabilityResponse> availability(@PathVariable UUID id, @RequestParam LocalDate date) { return ApiResponse.success(doctorService.availability(id, date)); }
}
