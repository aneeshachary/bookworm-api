package com.bookworm.api.service;

import com.bookworm.api.entity.User;
import com.bookworm.api.exception.BadRequestException;
import com.bookworm.api.repository.RefreshTokenRepository;
import com.bookworm.api.repository.UserRepository;
import com.bookworm.api.security.JwtService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @Mock RefreshTokenRepository refreshTokenRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtService jwtService;

    @InjectMocks AuthService authService;

    @Test
    void register_throwsWhenEmailAlreadyExists() {
        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(
                new com.bookworm.api.dto.RegisterRequest(
                        "John", "Doe", "test@example.com", "password123")))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Email already registered");
    }
}
