package com.campus.events.controller;

import com.campus.events.model.Event;
import com.campus.events.model.Registration;
import com.campus.events.model.User;
import com.campus.events.repository.EventRepository;
import com.campus.events.repository.RegistrationRepository;
import com.campus.events.repository.UserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;

@Controller
@RequestMapping("/registrations")
public class RegistrationController {

    private final RegistrationRepository registrationRepository;
    private final EventRepository eventRepository;
    private final UserRepository userRepository;

    public RegistrationController(RegistrationRepository registrationRepository,
                                  EventRepository eventRepository,
                                  UserRepository userRepository) {
        this.registrationRepository = registrationRepository;
        this.eventRepository = eventRepository;
        this.userRepository = userRepository;
    }

    // show the events the student signed up for
    @GetMapping
    public String myRegistrations(Model model, Principal principal) {
        User student = findStudent(principal);

        model.addAttribute("events",
                registrationRepository.findEventsByUserId(student.getId()));

        return "my-registrations";
    }

    @PostMapping("/{id}/register")
    public String register(
            @PathVariable("id") long id,
            RedirectAttributes redirectAttributes,
            Principal principal) {

        User student = findStudent(principal);
        Event event = findEvent(id);

        String error = validateRegistration(student, event);

        if (error != null) {
            redirectAttributes.addFlashAttribute("error", error);
            return "redirect:/events";
        }

        registrationRepository.save(new Registration(student, event));

        redirectAttributes.addFlashAttribute(
                "success", "You are registered for " + event.getName() + ".");

        return "redirect:/events";
    }

    @PostMapping("/{id}/cancel")
    public String cancelRegistration(
            @PathVariable("id") long id,
            RedirectAttributes redirectAttributes,
            Principal principal) {

        User student = findStudent(principal);

        // only finds a registration that belongs to this student
        Registration registration = registrationRepository
                .findByUserIdAndEventId(student.getId(), id)
                .orElse(null);

        if (registration == null) {
            redirectAttributes.addFlashAttribute(
                    "error", "You are not registered for this event.");
            return "redirect:/registrations";
        }

        registrationRepository.delete(registration);

        redirectAttributes.addFlashAttribute(
                "success", "Registration cancelled successfully.");

        return "redirect:/registrations";
    }

    private User findStudent(Principal principal) {

        if (principal == null) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Student not found");
        }

        return userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Student not found"));
    }

    private Event findEvent(long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Event not found"));
    }

    private String validateRegistration(User student, Event event) {

        if (event.isCancelled()) {
            return "This event has been cancelled.";
        }

        if (event.getDate().isBefore(LocalDate.now())) {
            return "This event has already happened.";
        }

        if (registrationRepository.existsByUserIdAndEventId(
                student.getId(), event.getId())) {
            return "You are already registered for this event.";
        }

        return null;
    }
}
