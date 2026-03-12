package com.example.bookstore.service;

import com.example.bookstore.entity.User;
import com.example.bookstore.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService customUserDetailsService;

    private User activeUser;
    private User inactiveUser;
    private User adminUser;

    @BeforeEach
    void setUp() {
        activeUser = new User();
        activeUser.setId(1L);
        activeUser.setUsername("testuser");
        activeUser.setPassword("hashedpassword");
        activeUser.setRole("user");
        activeUser.setActive(true);

        inactiveUser = new User();
        inactiveUser.setId(2L);
        inactiveUser.setUsername("inactiveuser");
        inactiveUser.setPassword("hashedpassword");
        inactiveUser.setRole("user");
        inactiveUser.setActive(false);

        adminUser = new User();
        adminUser.setId(3L);
        adminUser.setUsername("adminuser");
        adminUser.setPassword("hashedpassword");
        adminUser.setRole("admin");
        adminUser.setActive(true);
    }

    // ─── User Not Found ───────────────────────────────────────────────────────

    @Test
    @DisplayName("Should throw UsernameNotFoundException when user does not exist")
    void loadUserByUsername_userNotFound_throwsException() {
        when(userRepository.findByUsername("unknownuser")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customUserDetailsService.loadUserByUsername("unknownuser"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("User not found");
    }

    // ─── Inactive User ────────────────────────────────────────────────────────

    @Test
    @DisplayName("Should throw UsernameNotFoundException when account is deactivated")
    void loadUserByUsername_inactiveUser_throwsException() {
        when(userRepository.findByUsername("inactiveuser")).thenReturn(Optional.of(inactiveUser));

        assertThatThrownBy(() -> customUserDetailsService.loadUserByUsername("inactiveuser"))
                .isInstanceOf(UsernameNotFoundException.class)
                .hasMessage("Account is deactivated");
    }

    // ─── Successful Load ──────────────────────────────────────────────────────

    @Test
    @DisplayName("Should return UserDetails for active user")
    void loadUserByUsername_activeUser_returnsUserDetails() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(activeUser));

        UserDetails result = customUserDetailsService.loadUserByUsername("testuser");

        assertThat(result).isNotNull();
        assertThat(result.getUsername()).isEqualTo("testuser");
        assertThat(result.getPassword()).isEqualTo("hashedpassword");
    }

    @Test
    @DisplayName("Should return UserDetails with correct user role authority")
    void loadUserByUsername_activeUser_hasCorrectAuthority() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(activeUser));

        UserDetails result = customUserDetailsService.loadUserByUsername("testuser");

        assertThat(result.getAuthorities())
                .hasSize(1)
                .extracting("authority")
                .containsExactly("user");
    }

    @Test
    @DisplayName("Should return UserDetails with correct admin role authority")
    void loadUserByUsername_adminUser_hasAdminAuthority() {
        when(userRepository.findByUsername("adminuser")).thenReturn(Optional.of(adminUser));

        UserDetails result = customUserDetailsService.loadUserByUsername("adminuser");

        assertThat(result.getAuthorities())
                .hasSize(1)
                .extracting("authority")
                .containsExactly("admin");
    }

    @Test
    @DisplayName("Should call userRepository once with correct username")
    void loadUserByUsername_callsRepositoryOnce() {
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(activeUser));

        customUserDetailsService.loadUserByUsername("testuser");

        verify(userRepository, times(1)).findByUsername("testuser");
    }

    @Test
    @DisplayName("Should not return UserDetails for inactive user")
    void loadUserByUsername_inactiveUser_doesNotReturnUserDetails() {
        when(userRepository.findByUsername("inactiveuser")).thenReturn(Optional.of(inactiveUser));

        assertThatThrownBy(() -> customUserDetailsService.loadUserByUsername("inactiveuser"))
                .isInstanceOf(UsernameNotFoundException.class);
    }
}