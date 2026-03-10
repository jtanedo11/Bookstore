package com.example.bookstore.service;

import com.example.bookstore.dto.RegisterRequestDTO;
import com.example.bookstore.dto.RegisterResponseDTO;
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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private BCryptPasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private RegisterRequestDTO validRequest;
    private User savedUser;

    @BeforeEach
    void setUp() {
        validRequest = new RegisterRequestDTO();
        validRequest.setFirstName("John");
        validRequest.setLastName("Doe");
        validRequest.setUsername("johndoe");
        validRequest.setPassword("password123");

        savedUser = new User();
        savedUser.setId(1L);
        savedUser.setFirstName("John");
        savedUser.setLastName("Doe");
        savedUser.setUsername("johndoe");
        savedUser.setPassword("hashedPassword");
    }

    // ─── registerUser ─────────────────────────────────────────────────────────────

    @Test
    void registerUser_ValidRequest_ReturnsResponse() {
        when(userRepository.findByUsername("johndoe")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        RegisterResponseDTO response = userService.registerUser(validRequest);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals("johndoe", response.getUsername());
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void registerUser_ValidRequest_HashesPassword() {
        when(userRepository.findByUsername("johndoe")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        userService.registerUser(validRequest);

        verify(passwordEncoder, times(1)).encode("password123");
    }

    @Test
    void registerUser_NullUsername_ThrowsException() {
        validRequest.setUsername(null);

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                userService.registerUser(validRequest)
        );

        assertEquals("Username cannot be empty", ex.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerUser_EmptyUsername_ThrowsException() {
        validRequest.setUsername("   ");

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                userService.registerUser(validRequest)
        );

        assertEquals("Username cannot be empty", ex.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerUser_NullPassword_ThrowsException() {
        validRequest.setPassword(null);

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                userService.registerUser(validRequest)
        );

        assertEquals("Password must be at least 8 characters", ex.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerUser_ShortPassword_ThrowsException() {
        validRequest.setPassword("short");

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                userService.registerUser(validRequest)
        );

        assertEquals("Password must be at least 8 characters", ex.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerUser_DuplicateUsername_ThrowsException() {
        when(userRepository.findByUsername("johndoe")).thenReturn(Optional.of(savedUser));

        RuntimeException ex = assertThrows(RuntimeException.class, () ->
                userService.registerUser(validRequest)
        );

        assertEquals("Username already exists", ex.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void registerUser_ValidRequest_SetsCorrectFields() {
        when(userRepository.findByUsername("johndoe")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123")).thenReturn("hashedPassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(1L);
            return u;
        });

        RegisterResponseDTO response = userService.registerUser(validRequest);

        assertEquals("johndoe", response.getUsername());
        verify(passwordEncoder, times(1)).encode("password123");
    }
}