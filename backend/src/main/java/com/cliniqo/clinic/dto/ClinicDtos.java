package com.cliniqo.clinic.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.UUID;

public final class ClinicDtos {
    private ClinicDtos() {}

    public record ClinicRequest(@NotBlank String name, @NotBlank String slug, String phone, String email,
                                String address, String city, String state, String pincode,
                                String whatsappBusinessNumber) {}
    public record ClinicSettingsRequest(@NotBlank String defaultLanguage, @NotNull @Positive Integer slotDurationMinutes,
                                        @NotNull @Positive Integer maxAdvanceBookingDays,
                                        @NotNull @Positive Integer minBookingNoticeHours,
                                        @NotNull @Positive Integer cancellationCutoffHours) {}
    public record ClinicResponse(UUID id, String name, String slug, String phone, String email, String address,
                                 String city, String state, String pincode, String whatsappBusinessNumber,
                                 String defaultLanguage, Integer slotDurationMinutes, Integer maxAdvanceBookingDays,
                                 Integer minBookingNoticeHours, Integer cancellationCutoffHours, Boolean active) {}
}
