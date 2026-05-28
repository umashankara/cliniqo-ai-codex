package com.cliniqo.auth.dto;

import com.cliniqo.auth.enums.UserRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public final class AuthDtos {
    private AuthDtos() {}

    public record LoginRequest(@Email @NotBlank String email, @NotBlank @Size(min = 8) String password) {}
    public record RefreshRequest(@NotBlank String refreshToken) {}
    public record RegisterRequest(@Email @NotBlank String email, @NotBlank @Size(min = 8) String password,
                                  @NotBlank String fullName, @NotNull UserRole role, UUID clinicId) {}
    public record ChangePasswordRequest(@NotBlank String currentPassword, @NotBlank @Size(min = 8) String newPassword) {}
    public record UserResponse(UUID id, String email, String fullName, UserRole role, UUID clinicId) {}
    public record AuthResponse(String accessToken, String refreshToken, String tokenType, long expiresIn, UserResponse user) {}
}
