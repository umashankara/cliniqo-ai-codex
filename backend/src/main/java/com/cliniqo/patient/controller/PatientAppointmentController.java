package com.cliniqo.patient.controller;

import com.cliniqo.appointment.dto.AppointmentDtos.AppointmentResponse;
import com.cliniqo.appointment.service.AppointmentService;
import com.cliniqo.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import java.util.List;
import java.util.UUID;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/patients/{id}/appointments")
@PreAuthorize("hasAnyRole('CLINIC_ADMIN','RECEPTIONIST','DOCTOR')")
public class PatientAppointmentController {
    private final AppointmentService appointmentService;
    public PatientAppointmentController(AppointmentService appointmentService) { this.appointmentService = appointmentService; }
    @Operation(summary = "Patient appointment history")
    @GetMapping public ApiResponse<List<AppointmentResponse>> list(@PathVariable UUID id) { return ApiResponse.success(appointmentService.byPatient(id)); }
}
