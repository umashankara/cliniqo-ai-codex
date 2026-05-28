package com.cliniqo.appointment.service;

import com.cliniqo.appointment.dto.AppointmentDtos.*;
import com.cliniqo.common.dto.PaginatedResponse;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;

public interface AppointmentService {
    AppointmentResponse create(AppointmentRequest request);
    PaginatedResponse<AppointmentResponse> list(Pageable pageable);
    List<AppointmentResponse> today();
    AppointmentResponse get(UUID id);
    AppointmentResponse reschedule(UUID id, RescheduleRequest request);
    AppointmentResponse cancel(UUID id, CancelRequest request);
    AppointmentResponse updateStatus(UUID id, StatusRequest request);
    List<AppointmentResponse> byPatient(UUID patientId);
}
