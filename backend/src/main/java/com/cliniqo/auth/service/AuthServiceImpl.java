package com.cliniqo.auth.service;

import com.cliniqo.auth.dto.AuthDtos.AuthResponse;
import com.cliniqo.auth.dto.AuthDtos.ChangePasswordRequest;
import com.cliniqo.auth.dto.AuthDtos.LoginRequest;
import com.cliniqo.auth.dto.AuthDtos.RefreshRequest;
import com.cliniqo.auth.dto.AuthDtos.RegisterRequest;
import com.cliniqo.auth.dto.AuthDtos.UserResponse;
import com.cliniqo.auth.entity.RefreshToken;
import com.cliniqo.auth.entity.User;
import com.cliniqo.auth.repository.RefreshTokenRepository;
import com.cliniqo.auth.repository.UserRepository;
import com.cliniqo.common.exception.ConflictException;
import com.cliniqo.common.security.CurrentUser;
import com.cliniqo.common.security.JwtTokenProvider;
import com.cliniqo.common.security.UserPrincipal;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthServiceImpl implements AuthService {
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final long refreshExpirationMs;
    private final long accessExpirationMs;

    public AuthServiceImpl(AuthenticationManager authenticationManager, UserRepository userRepository,
                           RefreshTokenRepository refreshTokenRepository, PasswordEncoder passwordEncoder,
                           JwtTokenProvider jwtTokenProvider,
                           @Value("${app.jwt.refresh-expiration-ms}") long refreshExpirationMs,
                           @Value("${app.jwt.access-expiration-ms}") long accessExpirationMs) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenProvider = jwtTokenProvider;
        this.refreshExpirationMs = refreshExpirationMs;
        this.accessExpirationMs = accessExpirationMs / 1000;
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password()));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        return issueTokens((UserPrincipal) authentication.getPrincipal());
    }

    @Override
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmailIgnoreCase(request.email())) {
            throw new ConflictException("Email already exists");
        }
        User user = new User();
        user.setEmail(request.email().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName());
        user.setRole(request.role());
        user.setClinicId(request.clinicId());
        userRepository.save(user);
        return issueTokens(new UserPrincipal(user));
    }

    @Override
    public AuthResponse refresh(RefreshRequest request) {
        RefreshToken oldToken = refreshTokenRepository.findByTokenAndRevokedFalse(request.refreshToken())
                .filter(token -> token.getExpiresAt().isAfter(Instant.now()))
                .orElseThrow(() -> new org.springframework.security.access.AccessDeniedException("Invalid refresh token"));
        User user = userRepository.findById(oldToken.getUserId())
                .orElseThrow(() -> new org.springframework.security.access.AccessDeniedException("Invalid refresh token"));
        oldToken.setRevoked(true);
        return issueTokens(new UserPrincipal(user));
    }

    @Override
    public void logout(RefreshRequest request) {
        refreshTokenRepository.findByTokenAndRevokedFalse(request.refreshToken()).ifPresent(token -> token.setRevoked(true));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse me() {
        return toUserResponse(CurrentUser.require());
    }

    @Override
    public void changePassword(ChangePasswordRequest request) {
        UserPrincipal principal = CurrentUser.require();
        User user = userRepository.findById(principal.getId()).orElseThrow();
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new org.springframework.security.authentication.BadCredentialsException("Invalid password");
        }
        user.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        refreshTokenRepository.deleteByUserId(user.getId());
    }

    private AuthResponse issueTokens(UserPrincipal principal) {
        String refreshToken = randomToken();
        RefreshToken token = new RefreshToken();
        token.setUserId(principal.getId());
        token.setToken(refreshToken);
        token.setExpiresAt(Instant.now().plusMillis(refreshExpirationMs));
        refreshTokenRepository.save(token);
        return new AuthResponse(jwtTokenProvider.generateAccessToken(principal), refreshToken, "Bearer", accessExpirationMs, toUserResponse(principal));
    }

    private UserResponse toUserResponse(UserPrincipal principal) {
        return new UserResponse(principal.getId(), principal.getUsername(), principal.getFullName(), principal.getRole(), principal.getClinicId());
    }

    private String randomToken() {
        byte[] bytes = new byte[48];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
