package com.cliniqo.appointment.dto;

import com.cliniqo.appointment.enums.AppointmentStatus;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public final class AppointmentDtos {
    private AppointmentDtos() {}
    public record AppointmentRequest(@NotNull UUID doctorId, @NotNull UUID patientId, @NotNull LocalDate appointmentDate,
                                     @NotNull LocalTime startTime, String reason) {}
    public record RescheduleRequest(@NotNull LocalDate appointmentDate, @NotNull LocalTime startTime) {}
    public record CancelRequest(String reason) {}
    public record StatusRequest(@NotNull AppointmentStatus status) {}
    public record AppointmentResponse(UUID id, UUID clinicId, UUID doctorId, UUID patientId, LocalDate appointmentDate,
                                      LocalTime startTime, LocalTime endTime, AppointmentStatus status, String reason, String cancellationReason) {}
}
