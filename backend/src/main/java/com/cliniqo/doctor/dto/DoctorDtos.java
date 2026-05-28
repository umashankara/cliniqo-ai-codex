package com.cliniqo.doctor.dto;

import com.cliniqo.doctor.enums.DayOfWeek;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public final class DoctorDtos {
    private DoctorDtos() {}
    public record DoctorRequest(@NotBlank String name, @NotBlank String specialization, String phone, String email, Integer consultationFee) {}
    public record DoctorResponse(UUID id, UUID clinicId, String name, String specialization, String phone, String email, Integer consultationFee, Boolean active) {}
    public record ScheduleRequest(@NotNull DayOfWeek dayOfWeek, @NotNull LocalTime startTime, @NotNull LocalTime endTime, Boolean active) {}
    public record ScheduleResponse(UUID id, DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime, Boolean active) {}
    public record AvailabilityResponse(UUID doctorId, LocalDate date, List<LocalTime> slots) {}
}
