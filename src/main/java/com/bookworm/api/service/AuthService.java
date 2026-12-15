package com.bookworm.api.service;

import com.bookworm.api.dto.AuthResponse;
import com.bookworm.api.dto.LoginRequest;
import com.bookworm.api.dto.RegisterRequest;
import com.bookworm.api.entity.RefreshToken;
import com.bookworm.api.entity.User;
import com.bookworm.api.exception.BadRequestException;
import com.bookworm.api.repository.RefreshTokenRepository;
import com.bookworm.api.repository.UserRepository;
import com.bookworm.api.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new BadRequestException("Email already registered");
        }
        User user = User.builder()
                .firstName(request.firstName())
                .lastName(request.lastName())
                .email(request.email())
                .passwordHash(passwordEncoder.encode(request.password()))
                .build();
        userRepository.save(user);
        return issueTokens(user);
    }

    public AuthResponse login(LoginRequest request) {
        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BadCredentialsException("Invalid credentials");
        }
        return issueTokens(user);
    }

    @Transactional
    public AuthResponse refresh(String rawRefreshToken) {
        RefreshToken stored = refreshTokenRepository.findByTokenAndRevokedFalse(rawRefreshToken)
                .orElseThrow(() -> new BadRequestException("Invalid or expired refresh token"));
        if (stored.getExpiresAt().isBefore(Instant.now())) {
            stored.setRevoked(true);
            refreshTokenRepository.save(stored);
            throw new BadRequestException("Refresh token has expired");
        }
        // Rotate: revoke old, issue new pair
        stored.setRevoked(true);
        refreshTokenRepository.save(stored);
        return issueTokens(stored.getUser());
    }

    private AuthResponse issueTokens(User user) {
        String accessToken = jwtService.generateAccessToken(user.getId());
        String rawRefreshToken = jwtService.generateRefreshToken(user.getId());

        RefreshToken rt = RefreshToken.builder()
                .token(rawRefreshToken).user(user).revoked(false)
                .expiresAt(Instant.now().plusSeconds(604800))
                .build();
        refreshTokenRepository.save(rt);

        return new AuthResponse(accessToken, rawRefreshToken, "Bearer",
                (int) jwtService.getAccessTokenExpirySeconds(), user.getId());
    }
}
