package com.campus.events.controller;

import com.campus.events.model.Event;
import com.campus.events.model.User;
import com.campus.events.repository.EventRepository;
import com.campus.events.repository.RegistrationRepository;
import com.campus.events.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.ui.ExtendedModelMap;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class EventControllerTest {

    private EventRepository eventRepository;
    private RegistrationRepository registrationRepository;
    private UserRepository userRepository;
    private EventController controller;

    @BeforeEach
    void setUp() {
        eventRepository = mock(EventRepository.class);
        registrationRepository = mock(RegistrationRepository.class);
        userRepository = mock(UserRepository.class);
        controller = new EventController(eventRepository, registrationRepository, userRepository);
    }

    @Test
    void searchFiltersAreTrimmedParsedAndExposeOrganizerNavigation() {
        var event = new Event(
                "Career Fair",
                "Meet employers",
                LocalDate.of(2027, 1, 12),
                LocalTime.of(10, 0),
                "Campus Hall",
                "Career",
                false);
        var authentication = new UsernamePasswordAuthenticationToken(
                "organizer@example.test",
                "unused",
                List.of(new SimpleGrantedAuthority("ROLE_ORGANIZER")));
        var model = new ExtendedModelMap();
        var date = LocalDate.of(2027, 1, 12);

        when(eventRepository.search("Career", "Career", date)).thenReturn(List.of(event));
        when(eventRepository.findDistinctCategories()).thenReturn(List.of("Career"));

        assertEquals("events", controller.showUpcomingEvents(
                " Career ", " Career ", "2027-01-12", model, authentication, authentication));

        verify(eventRepository).search("Career", "Career", date);
        assertEquals("Career", model.getAttribute("search"));
        assertEquals("Career", model.getAttribute("selectedCategory"));
        assertEquals("2027-01-12", model.getAttribute("selectedDate"));
        assertEquals(List.of(event), model.getAttribute("events"));
        assertTrue((Boolean) model.getAttribute("signedIn"));
        assertTrue((Boolean) model.getAttribute("isOrganizer"));
    }

    @Test
    void invalidDateIsReportedAndNotAppliedAsAFilter() {
        var model = new ExtendedModelMap();

        when(eventRepository.search(null, null, null)).thenReturn(List.of());
        when(eventRepository.findDistinctCategories()).thenReturn(List.of());

        controller.showUpcomingEvents(null, null, "not-a-date", model, null, null);

        verify(eventRepository).search(null, null, null);
        assertEquals("Enter a valid date.", model.getAttribute("dateError"));
        assertEquals("", model.getAttribute("selectedDate"));
        assertEquals(Boolean.FALSE, model.getAttribute("filtersActive"));
    }

    @Test
    void studentSeesWhichEventsTheyAreRegisteredFor() {
        var student = mock(User.class);
        when(student.getId()).thenReturn(5L);
        var authentication = new UsernamePasswordAuthenticationToken(
                "student@example.test",
                "unused",
                List.of(new SimpleGrantedAuthority("ROLE_STUDENT")));
        var model = new ExtendedModelMap();

        when(eventRepository.search(null, null, null)).thenReturn(List.of());
        when(eventRepository.findDistinctCategories()).thenReturn(List.of());
        when(userRepository.findByEmail("student@example.test")).thenReturn(Optional.of(student));
        when(registrationRepository.findEventIdsByUserId(5L)).thenReturn(List.of(7L));

        controller.showUpcomingEvents(null, null, null, model, authentication, authentication);

        assertTrue((Boolean) model.getAttribute("isStudent"));
        assertEquals(List.of(7L), model.getAttribute("registeredEventIds"));
    }
}
