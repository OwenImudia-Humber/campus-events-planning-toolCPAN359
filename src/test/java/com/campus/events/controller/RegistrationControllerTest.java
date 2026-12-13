package com.campus.events.controller;

import com.campus.events.model.Event;
import com.campus.events.model.Registration;
import com.campus.events.model.User;
import com.campus.events.repository.EventRepository;
import com.campus.events.repository.RegistrationRepository;
import com.campus.events.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import java.security.Principal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class RegistrationControllerTest {

    private RegistrationRepository registrationRepository;
    private EventRepository eventRepository;
    private UserRepository userRepository;
    private RegistrationController controller;
    private Principal studentPrincipal;
    private User student;

    @BeforeEach
    void setUp() {
        registrationRepository = mock(RegistrationRepository.class);
        eventRepository = mock(EventRepository.class);
        userRepository = mock(UserRepository.class);
        controller = new RegistrationController(
                registrationRepository, eventRepository, userRepository);
        studentPrincipal = () -> "student@example.test";

        student = mock(User.class);
        when(student.getId()).thenReturn(5L);
        when(userRepository.findByEmail(studentPrincipal.getName()))
                .thenReturn(Optional.of(student));
    }

    @Test
    void registerSavesARegistrationForTheStudent() {
        var event = new Event(
                "Campus Meetup",
                "Meet other students",
                LocalDate.now().plusDays(2),
                LocalTime.of(14, 0),
                "Campus Hall",
                "Community",
                false);
        when(eventRepository.findById(9L)).thenReturn(Optional.of(event));
        var redirectAttributes = new RedirectAttributesModelMap();

        assertEquals("redirect:/events",
                controller.register(9L, redirectAttributes, studentPrincipal));

        var savedRegistration = ArgumentCaptor.forClass(Registration.class);
        verify(registrationRepository).save(savedRegistration.capture());
        assertEquals(student, savedRegistration.getValue().getUser());
        assertEquals(event, savedRegistration.getValue().getEvent());
    }

    @Test
    void registerForACancelledEventShowsAnErrorWithoutSaving() {
        var event = new Event(
                "Campus Meetup",
                "Meet other students",
                LocalDate.now().plusDays(2),
                LocalTime.of(14, 0),
                "Campus Hall",
                "Community",
                true);
        when(eventRepository.findById(9L)).thenReturn(Optional.of(event));
        var redirectAttributes = new RedirectAttributesModelMap();

        controller.register(9L, redirectAttributes, studentPrincipal);

        assertEquals("This event has been cancelled.",
                redirectAttributes.getFlashAttributes().get("error"));
        verify(registrationRepository, never()).save(any(Registration.class));
    }

    @Test
    void registerForAPastEventShowsAnErrorWithoutSaving() {
        var event = new Event(
                "Campus Meetup",
                "Meet other students",
                LocalDate.now().minusDays(1),
                LocalTime.of(14, 0),
                "Campus Hall",
                "Community",
                false);
        when(eventRepository.findById(9L)).thenReturn(Optional.of(event));
        var redirectAttributes = new RedirectAttributesModelMap();

        controller.register(9L, redirectAttributes, studentPrincipal);

        assertEquals("This event has already happened.",
                redirectAttributes.getFlashAttributes().get("error"));
        verify(registrationRepository, never()).save(any(Registration.class));
    }

    @Test
    void registerTwiceShowsAnErrorWithoutSaving() {
        var event = new Event(
                "Campus Meetup",
                "Meet other students",
                LocalDate.now().plusDays(2),
                LocalTime.of(14, 0),
                "Campus Hall",
                "Community",
                false);
        when(eventRepository.findById(9L)).thenReturn(Optional.of(event));
        when(registrationRepository.existsByUserIdAndEventId(5L, event.getId()))
                .thenReturn(true);
        var redirectAttributes = new RedirectAttributesModelMap();

        controller.register(9L, redirectAttributes, studentPrincipal);

        assertEquals("You are already registered for this event.",
                redirectAttributes.getFlashAttributes().get("error"));
        verify(registrationRepository, never()).save(any(Registration.class));
    }

    @Test
    void registerForAMissingEventReturnsNotFound() {
        when(eventRepository.findById(9L)).thenReturn(Optional.empty());

        var exception = assertThrows(ResponseStatusException.class,
                () -> controller.register(9L, new RedirectAttributesModelMap(), studentPrincipal));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(registrationRepository, never()).save(any(Registration.class));
    }

    @Test
    void cancelDeletesOnlyTheStudentsOwnRegistration() {
        var registration = mock(Registration.class);
        when(registrationRepository.findByUserIdAndEventId(5L, 9L))
                .thenReturn(Optional.of(registration));

        assertEquals("redirect:/registrations", controller.cancelRegistration(
                9L, new RedirectAttributesModelMap(), studentPrincipal));

        verify(registrationRepository).delete(registration);
    }

    @Test
    void cancelWithoutARegistrationShowsAnErrorWithoutDeleting() {
        when(registrationRepository.findByUserIdAndEventId(5L, 9L))
                .thenReturn(Optional.empty());
        var redirectAttributes = new RedirectAttributesModelMap();

        controller.cancelRegistration(9L, redirectAttributes, studentPrincipal);

        assertEquals("You are not registered for this event.",
                redirectAttributes.getFlashAttributes().get("error"));
        verify(registrationRepository, never()).delete(any(Registration.class));
    }

    @Test
    void myRegistrationsShowsTheStudentsEvents() {
        var event = new Event(
                "Campus Meetup",
                "Meet other students",
                LocalDate.now().plusDays(2),
                LocalTime.of(14, 0),
                "Campus Hall",
                "Community",
                false);
        when(registrationRepository.findEventsByUserId(5L)).thenReturn(List.of(event));
        var model = new ExtendedModelMap();

        assertEquals("my-registrations",
                controller.myRegistrations(model, studentPrincipal));

        assertEquals(List.of(event), model.getAttribute("events"));
    }
}
