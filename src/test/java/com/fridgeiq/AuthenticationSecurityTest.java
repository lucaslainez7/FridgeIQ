
package com.fridgeiq;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthenticationSecurityTest {

    private UserRepository repository;
    private PasswordEncoder encoder;
    private UserDetailsService userDetailsService;

    @BeforeEach
    void setUp() {

        repository = mock(UserRepository.class);

        SecurityConfig config = new SecurityConfig();

        encoder = config.passwordEncoder();

        userDetailsService =
                config.userDetailsService(repository);

        User user = new User(
                "Test User",
                "test@example.com",
                encoder.encode("SecureTest123!")
        );

        when(repository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));
    }

    @Test
    void shouldLoadRegisteredUser() {

        UserDetails user =
                userDetailsService.loadUserByUsername(
                        "test@example.com");

        assertEquals(
                "test@example.com", user.getUsername());
    }

    @Test
    void shouldRejectUnknownUser() {

        assertThrows(
                UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername(
                        "unknown@example.com"));
    }

    @Test
    void shouldVerifyCorrectPassword() {

        UserDetails user =
                userDetailsService.loadUserByUsername(
                        "test@example.com");

        assertTrue(encoder.matches(
                "SecureTest123!", user.getPassword()));
    }

    @Test
    void shouldRejectIncorrectPassword() {

        UserDetails user =
                userDetailsService.loadUserByUsername(
                        "test@example.com");

        assertFalse(encoder.matches(
                "WrongPassword123!", user.getPassword()));
    }

    @Test
    void shouldNormalizeLoginEmail() {

        UserDetails user =
                userDetailsService.loadUserByUsername(
                        " TEST@EXAMPLE.COM ");

        assertEquals(
                "test@example.com", user.getUsername());
    }

    @Test
    void shouldAssignStandardUserRole() {

        UserDetails user =
                userDetailsService.loadUserByUsername(
                        "test@example.com");

        assertTrue(user.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority()
                                .equals("ROLE_USER")));
    }

    @Test
    void shouldNotAssignAdminPrivileges() {

        UserDetails user =
                userDetailsService.loadUserByUsername(
                        "test@example.com");

        assertFalse(user.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority()
                                .equals("ROLE_ADMIN")));
    }
}
