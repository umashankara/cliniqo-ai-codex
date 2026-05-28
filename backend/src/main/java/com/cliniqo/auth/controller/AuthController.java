package com.cliniqo.auth.controller;

import com.cliniqo.auth.dto.AuthDtos.AuthResponse;
import com.cliniqo.auth.dto.AuthDtos.ChangePasswordRequest;
import com.cliniqo.auth.dto.AuthDtos.LoginRequest;
import com.cliniqo.auth.dto.AuthDtos.RefreshRequest;
import com.cliniqo.auth.dto.AuthDtos.RegisterRequest;
import com.cliniqo.auth.dto.AuthDtos.UserResponse;
import com.cliniqo.auth.service.AuthService;
import com.cliniqo.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "User login", description = "Authenticates a dashboard user and returns JWT access and refresh tokens.")
    @PostMapping("/login")
    public ApiResponse<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.success(authService.login(request), "Login successful");
    }

    @Operation(summary = "Register user", description = "Creates a new platform or clinic user.")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','CLINIC_ADMIN')")
    @PostMapping("/register")
    public ApiResponse<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ApiResponse.success(authService.register(request), "User registered");
    }

    @Operation(summary = "Refresh token", description = "Rotates a refresh token and issues a fresh access token.")
    @PostMapping("/refresh")
    public ApiResponse<AuthResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        return ApiResponse.success(authService.refresh(request), "Token refreshed");
    }

    @Operation(summary = "Logout", description = "Revokes the supplied refresh token.")
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@Valid @RequestBody RefreshRequest request) {
        authService.logout(request);
        return ResponseEntity.ok(ApiResponse.success(null, "Logged out"));
    }

    @Operation(summary = "Current user", description = "Returns the authenticated user profile.")
    @GetMapping("/me")
    public ApiResponse<UserResponse> me() {
        return ApiResponse.success(authService.me());
    }

    @Operation(summary = "Change password", description = "Changes the authenticated user's password and revokes refresh tokens.")
    @PutMapping("/me/password")
    public ResponseEntity<ApiResponse<Void>> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(request);
        return ResponseEntity.ok(ApiResponse.success(null, "Password changed"));
    }
}
