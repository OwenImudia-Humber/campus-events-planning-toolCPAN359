package com.campus.events.controller;

import com.campus.events.model.Event;
import com.campus.events.model.User;
import com.campus.events.repository.EventRepository;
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
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EventManagementControllerTest {

    private EventRepository eventRepository;
    private UserRepository userRepository;
    private EventManagementController controller;
    private Principal organizerPrincipal;

    @BeforeEach
    void setUp() {
        eventRepository = mock(EventRepository.class);
        userRepository = mock(UserRepository.class);
        controller = new EventManagementController(eventRepository, userRepository);
        organizerPrincipal = () -> "organizer@example.test";

        User organizer = mock(User.class);
        when(organizer.getId()).thenReturn(42L);
        when(userRepository.findByEmail(organizerPrincipal.getName()))
                .thenReturn(Optional.of(organizer));
    }

    @Test
    void createEventPersistsTheAuthenticatedOrganizer() {
        var date = LocalDate.now().plusDays(2);
        var model = new ExtendedModelMap();

        assertEquals("redirect:/manage-events", controller.createEvent(
                "Campus Meetup",
                "Meet other students",
                date,
                LocalTime.of(14, 0),
                "Campus Hall",
                "Community",
                model,
                new RedirectAttributesModelMap(),
                organizerPrincipal));

        var savedEvent = ArgumentCaptor.forClass(Event.class);
        verify(eventRepository).save(savedEvent.capture());
        assertEquals(42L, savedEvent.getValue().getOrganizerId());
        assertEquals("Campus Meetup", savedEvent.getValue().getName());
    }

    @Test
    void cancelEventMarksOnlyAnEventOwnedByTheOrganizer() {
        var event = new Event(
                "Campus Meetup",
                "Meet other students",
                LocalDate.now().plusDays(2),
                LocalTime.of(14, 0),
                "Campus Hall",
                "Community",
                false);
        event.setOrganizerId(42L);
        when(eventRepository.findByIdAndOrganizerId(9L, 42L))
                .thenReturn(Optional.of(event));

        assertEquals("redirect:/manage-events", controller.cancelEvent(
                9L, new RedirectAttributesModelMap(), organizerPrincipal));

        assertTrue(event.isCancelled());
        verify(eventRepository).save(event);
    }

    @Test
    void editForAnotherOrganizersEventReturnsNotFoundWithoutSaving() {
        when(eventRepository.findByIdAndOrganizerId(9L, 42L))
                .thenReturn(Optional.empty());

        var exception = assertThrows(ResponseStatusException.class,
                () -> controller.editForm(9L, new ExtendedModelMap(), organizerPrincipal));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(eventRepository, never()).save(any(Event.class));
    }
}
