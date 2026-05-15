package com.booknest.auth.service;

import com.booknest.auth.config.JwtUtil;
import com.booknest.auth.dto.AuthDto.AuthResponse;
import com.booknest.auth.dto.AuthDto.LoginRequest;
import com.booknest.auth.dto.AuthDto.RegisterRequest;
import com.booknest.auth.entity.User;
import com.booknest.auth.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void registerHashesPasswordAndReturnsToken() {
        RegisterRequest request = new RegisterRequest();
        request.setFullName("Kapil Gupta");
        request.setEmail("kapil@example.com");
        request.setPassword("secret123");
        request.setMobile(9999999999L);

        when(userRepository.existsByEmail("kapil@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("hashed");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setUserId(1L);
            return user;
        });
        when(jwtUtil.generateToken("kapil@example.com", 1L, "CUSTOMER")).thenReturn("jwt-token");

        AuthResponse response = authService.register(request);

        assertEquals("jwt-token", response.getToken());
        assertEquals("CUSTOMER", response.getRole());
        verify(passwordEncoder).encode("secret123");
    }

    @Test
    void loginRejectsSuspendedUser() {
        LoginRequest request = new LoginRequest();
        request.setEmail("kapil@example.com");
        request.setPassword("secret123");

        User user = new User();
        user.setEmail("kapil@example.com");
        user.setPasswordHash("hashed");
        user.setActive(false);

        when(userRepository.findByEmail("kapil@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret123", "hashed")).thenReturn(true);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> authService.login(request));

        assertTrue(ex.getMessage().contains("suspended"));
        verify(jwtUtil, never()).generateToken(anyString(), anyLong(), anyString());
    }
}
