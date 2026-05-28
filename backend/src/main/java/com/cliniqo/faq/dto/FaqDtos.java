package com.cliniqo.faq.dto;

import com.cliniqo.faq.enums.FaqCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public final class FaqDtos {
    private FaqDtos() {}
    public record FaqRequest(@NotNull FaqCategory category, @NotBlank String question, @NotBlank String answer, Boolean active) {}
    public record FaqResponse(UUID id, UUID clinicId, FaqCategory category, String question, String answer, Boolean active) {}
}
