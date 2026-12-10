
package com.fridgeiq;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    private UserRepository repository;
    private PasswordEncoder encoder;
    private UserService userService;

    @BeforeEach
    void setUp() {

        repository = mock(UserRepository.class);

        encoder = new BCryptPasswordEncoder();

        userService = new UserService(
                repository, encoder);

        when(repository.save(any(User.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));
    }

    @Test
    void shouldRegisterValidUser() {

        User user = userService.registerUser(
                "Test User",
                "test@example.com",
                "SecureTest123!");

        assertEquals("Test User", user.getFullName());
        assertEquals("test@example.com", user.getEmail());

        verify(repository).save(any(User.class));
    }

    @Test
    void shouldHashPasswordBeforeSaving() {

        String password = "SecureTest123!";

        User user = userService.registerUser(
                "Test User",
                "test@example.com",
                password);

        assertNotEquals(password, user.getPassword());

        assertTrue(encoder.matches(
                password, user.getPassword()));
    }

    @Test
    void shouldRejectDuplicateEmail() {

        when(repository.existsByEmail(
                "test@example.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> userService.registerUser(
                        "Test User",
                        "test@example.com",
                        "SecureTest123!"));

        verify(repository, never())
                .save(any(User.class));
    }

    @Test
    void shouldRejectShortPassword() {

        assertThrows(IllegalArgumentException.class,
                () -> userService.registerUser(
                        "Test User",
                        "test@example.com",
                        "short"));

        verify(repository, never())
                .save(any(User.class));
    }

    @Test
    void shouldRejectPasswordOver72Bytes() {

        String password = "A".repeat(73);

        assertThrows(IllegalArgumentException.class,
                () -> userService.registerUser(
                        "Test User",
                        "test@example.com",
                        password));

        verify(repository, never())
                .save(any(User.class));
    }

    @Test
    void shouldNormalizeEmail() {

        User user = userService.registerUser(
                "Test User",
                " TEST@EXAMPLE.COM ",
                "SecureTest123!");

        assertEquals(
                "test@example.com", user.getEmail());
    }

    @Test
    void shouldTrimFullName() {

        User user = userService.registerUser(
                "  Test User  ",
                "test@example.com",
                "SecureTest123!");

        assertEquals(
                "Test User", user.getFullName());
    }
}
