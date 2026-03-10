package com.example.bookstore.service;

import com.example.bookstore.config.JwtTokenUtil;
import com.example.bookstore.dto.LoginRequestDTO;
import com.example.bookstore.dto.LoginResponseDTO;
import com.example.bookstore.entity.User;
import com.example.bookstore.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private BCryptPasswordEncoder passwordEncoder;
    @Mock private JwtTokenUtil jwtTokenUtil;

    @InjectMocks
    private AuthService authService;

    private User user;
    private LoginRequestDTO validRequest;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setUsername("testUser");
        user.setPassword("hashedPassword");

        validRequest = new LoginRequestDTO();
        validRequest.setUsername("testUser");
        validRequest.setPassword("password123");
    }

    // ─── loginUser ────────────────────────────────────────────────────────────────

    @Test
    void loginUser_ValidCredentials_ReturnsToken() {
        when(userRepository.findByUsername("testUser")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "hashedPassword")).thenReturn(true);
        when(jwtTokenUtil.generateToken("testUser")).thenReturn("mocked-jwt-token");

        LoginResponseDTO response = authService.loginUser(validRequest);

        assertNotNull(response);
        assertEquals("mocked-jwt-token", response.getToken());
        verify(jwtTokenUtil, times(1)).generateToken("testUser");
    }

    @Test
    void loginUser_UserNotFound_ThrowsException() {
        when(userRepository.findByUsername("testUser")).thenReturn(Optional.empty());

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                authService.loginUser(validRequest)
        );

        assertEquals("User not found", ex.getMessage());
        verify(jwtTokenUtil, never()).generateToken(any());
    }

    @Test
    void loginUser_WrongPassword_ThrowsException() {
        when(userRepository.findByUsername("testUser")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "hashedPassword")).thenReturn(false);

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                authService.loginUser(validRequest)
        );

        assertEquals("Invalid password", ex.getMessage());
        verify(jwtTokenUtil, never()).generateToken(any());
    }

    @Test
    void loginUser_NullUsername_ThrowsException() {
        LoginRequestDTO request = new LoginRequestDTO();
        request.setUsername(null);
        request.setPassword("password123");

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                authService.loginUser(request)
        );

        assertEquals("Username cannot be empty", ex.getMessage());
        verify(userRepository, never()).findByUsername(any());
    }

    @Test
    void loginUser_EmptyUsername_ThrowsException() {
        LoginRequestDTO request = new LoginRequestDTO();
        request.setUsername("   ");
        request.setPassword("password123");

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                authService.loginUser(request)
        );

        assertEquals("Username cannot be empty", ex.getMessage());
        verify(userRepository, never()).findByUsername(any());
    }

    @Test
    void loginUser_NullPassword_ThrowsException() {
        LoginRequestDTO request = new LoginRequestDTO();
        request.setUsername("testUser");
        request.setPassword(null);

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                authService.loginUser(request)
        );

        assertEquals("Password cannot be empty", ex.getMessage());
        verify(userRepository, never()).findByUsername(any());
    }

    @Test
    void loginUser_ShortPassword_ThrowsException() {
        LoginRequestDTO request = new LoginRequestDTO();
        request.setUsername("testUser");
        request.setPassword("short");

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                authService.loginUser(request)
        );

        assertEquals("Password cannot be empty", ex.getMessage());
        verify(userRepository, never()).findByUsername(any());
    }
}