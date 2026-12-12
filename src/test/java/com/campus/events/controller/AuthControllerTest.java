package com.campus.events.controller;

import com.campus.events.model.Role;
import com.campus.events.model.User;
import com.campus.events.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.ui.ExtendedModelMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthControllerTest {

    private UserRepository users;
    private PasswordEncoder passwordEncoder;
    private AuthController controller;

    @BeforeEach
    void setUp() {
        users = mock(UserRepository.class);
        passwordEncoder = mock(PasswordEncoder.class);
        controller = new AuthController(users, passwordEncoder);
    }

    @Test
    void registrationNormalizesEmailHashesPasswordAndAssignsStudentRole() {
        when(passwordEncoder.encode("long-enough-password")).thenReturn("encoded-password");

        assertEquals("redirect:/login?registered", controller.register(
                " Student@Example.test ",
                "long-enough-password",
                new ExtendedModelMap()));

        var savedUser = ArgumentCaptor.forClass(User.class);
        verify(users).save(savedUser.capture());
        assertEquals("student@example.test", savedUser.getValue().getEmail());
        assertEquals("encoded-password", savedUser.getValue().getPasswordHash());
        assertEquals(Role.STUDENT, savedUser.getValue().getRole());
    }

    @Test
    void registrationRejectsShortPasswordsWithoutSavingAnAccount() {
        var model = new ExtendedModelMap();

        assertEquals("register", controller.register(
                "student@example.test", "short", model));

        assertEquals("Use at least 8 characters and at most 72 UTF-8 bytes.",
                model.getAttribute("error"));
        verify(users, never()).save(any(User.class));
    }
}
