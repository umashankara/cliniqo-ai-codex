package com.cliniqo.appointment.controller;

import com.cliniqo.appointment.dto.AppointmentDtos.*;
import com.cliniqo.appointment.service.AppointmentService;
import com.cliniqo.common.dto.ApiResponse;
import com.cliniqo.common.dto.PaginatedResponse;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/appointments")
@PreAuthorize("hasAnyRole('CLINIC_ADMIN','RECEPTIONIST','DOCTOR')")
public class AppointmentController {
    private final AppointmentService appointmentService;
    public AppointmentController(AppointmentService appointmentService) { this.appointmentService = appointmentService; }
    @Operation(summary = "Create appointment") @PreAuthorize("hasAnyRole('CLINIC_ADMIN','RECEPTIONIST')")
    @PostMapping public ApiResponse<AppointmentResponse> create(@Valid @RequestBody AppointmentRequest request) { return ApiResponse.success(appointmentService.create(request), "Appointment created"); }
    @Operation(summary = "List appointments") @GetMapping public ApiResponse<PaginatedResponse<AppointmentResponse>> list(Pageable pageable) { return ApiResponse.success(appointmentService.list(pageable)); }
    @Operation(summary = "Today's appointments") @GetMapping("/today") public ApiResponse<List<AppointmentResponse>> today() { return ApiResponse.success(appointmentService.today()); }
    @Operation(summary = "Get appointment") @GetMapping("/{id}") public ApiResponse<AppointmentResponse> get(@PathVariable UUID id) { return ApiResponse.success(appointmentService.get(id)); }
    @Operation(summary = "Reschedule appointment") @PreAuthorize("hasAnyRole('CLINIC_ADMIN','RECEPTIONIST')")
    @PutMapping("/{id}/reschedule") public ApiResponse<AppointmentResponse> reschedule(@PathVariable UUID id, @Valid @RequestBody RescheduleRequest request) { return ApiResponse.success(appointmentService.reschedule(id, request), "Appointment rescheduled"); }
    @Operation(summary = "Cancel appointment") @PreAuthorize("hasAnyRole('CLINIC_ADMIN','RECEPTIONIST')")
    @PutMapping("/{id}/cancel") public ApiResponse<AppointmentResponse> cancel(@PathVariable UUID id, @RequestBody CancelRequest request) { return ApiResponse.success(appointmentService.cancel(id, request), "Appointment cancelled"); }
    @Operation(summary = "Update appointment status") @PreAuthorize("hasAnyRole('CLINIC_ADMIN','RECEPTIONIST')")
    @PatchMapping("/{id}/status") public ApiResponse<AppointmentResponse> status(@PathVariable UUID id, @Valid @RequestBody StatusRequest request) { return ApiResponse.success(appointmentService.updateStatus(id, request), "Status updated"); }
}
