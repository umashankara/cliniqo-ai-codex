package com.cliniqo.patient.dto;

import jakarta.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.util.UUID;

public final class PatientDtos {
    private PatientDtos() {}
    public record PatientRequest(@NotBlank String name, @NotBlank String phone, String email,
                                 LocalDate dateOfBirth, String gender, String preferredLanguage) {}
    public record PatientResponse(UUID id, UUID clinicId, String name, String phone, String email,
                                  LocalDate dateOfBirth, String gender, String preferredLanguage) {}
}
