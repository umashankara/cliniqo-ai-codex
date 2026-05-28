package com.cliniqo.analytics.service;

import com.cliniqo.analytics.dto.DashboardResponse;
import com.cliniqo.appointment.enums.AppointmentStatus;
import com.cliniqo.appointment.repository.AppointmentRepository;
import com.cliniqo.common.security.CurrentUser;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class AnalyticsServiceImpl implements AnalyticsService {
    private final AppointmentRepository appointmentRepository;
    public AnalyticsServiceImpl(AppointmentRepository appointmentRepository) { this.appointmentRepository = appointmentRepository; }
    @Override public DashboardResponse dashboard() {
        UUID clinicId = CurrentUser.require().getClinicId();
        return new DashboardResponse(
                appointmentRepository.countByClinicIdAndAppointmentDateAndStatus(clinicId, LocalDate.now(), AppointmentStatus.SCHEDULED),
                appointmentRepository.countByClinicIdAndStatus(clinicId, AppointmentStatus.SCHEDULED),
                appointmentRepository.countByClinicIdAndStatus(clinicId, AppointmentStatus.COMPLETED),
                appointmentRepository.countByClinicIdAndStatus(clinicId, AppointmentStatus.CANCELLED),
                appointmentRepository.countByClinicIdAndStatus(clinicId, AppointmentStatus.NO_SHOW));
    }
}
