package com.cliniqo.auth.service;

import com.cliniqo.auth.dto.AuthDtos.AuthResponse;
import com.cliniqo.auth.dto.AuthDtos.ChangePasswordRequest;
import com.cliniqo.auth.dto.AuthDtos.LoginRequest;
import com.cliniqo.auth.dto.AuthDtos.RefreshRequest;
import com.cliniqo.auth.dto.AuthDtos.RegisterRequest;
import com.cliniqo.auth.dto.AuthDtos.UserResponse;

public interface AuthService {
    AuthResponse login(LoginRequest request);
    AuthResponse register(RegisterRequest request);
    AuthResponse refresh(RefreshRequest request);
    void logout(RefreshRequest request);
    UserResponse me();
    void changePassword(ChangePasswordRequest request);
}
