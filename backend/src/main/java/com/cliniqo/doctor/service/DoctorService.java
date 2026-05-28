package com.cliniqo.doctor.service;

import com.cliniqo.common.dto.PaginatedResponse;
import com.cliniqo.doctor.dto.DoctorDtos.*;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;

public interface DoctorService {
    DoctorResponse create(DoctorRequest request);
    PaginatedResponse<DoctorResponse> list(Pageable pageable);
    DoctorResponse get(UUID id);
    DoctorResponse update(UUID id, DoctorRequest request);
    DoctorResponse updateStatus(UUID id, boolean active);
    List<ScheduleResponse> updateSchedules(UUID doctorId, List<ScheduleRequest> requests);
    List<ScheduleResponse> schedules(UUID doctorId);
    AvailabilityResponse availability(UUID doctorId, LocalDate date);
}
