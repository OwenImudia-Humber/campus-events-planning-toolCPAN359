package com.campus.events.controller;

import com.campus.events.model.Event;
import com.campus.events.model.ManagedEvent;
import com.campus.events.repository.EventRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;

@Controller
@RequestMapping("/manage-events")
public class EventManagementController {

    private final EventRepository eventRepository;

    public EventManagementController(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @ModelAttribute("today")
    public String today() {
        return LocalDate.now().toString();
    }

    @GetMapping
    public String manageEvents(Model model) {
        model.addAttribute("events",
                eventRepository.findAll(Sort.by("id"))
                        .stream()
                        .map(this::toManagedEvent)
                        .toList());

        return "manage-events";
    }

    @GetMapping("/create")
    public String createForm(Model model) {
        model.addAttribute("event",
                new ManagedEvent(0, "", "", null, null, "", "", false));

        model.addAttribute("editing", false);

        return "event-form";
    }

    @PostMapping("/create")
    public String createEvent(
            @RequestParam("name") String name,
            @RequestParam("description") String description,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam("time") @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime time,
            @RequestParam("location") String location,
            @RequestParam("category") String category,
            Model model,
            RedirectAttributes redirectAttributes) {

        ManagedEvent event = new ManagedEvent(
                0, name, description, date, time,
                location, category, false);

        String error = validateEvent(event);

        if (error != null) {
            model.addAttribute("event", event);
            model.addAttribute("editing", false);
            model.addAttribute("error", error);
            return "event-form";
        }

        eventRepository.save(new Event(
                name, description, date, time,
                location, category, false));

        redirectAttributes.addFlashAttribute(
                "success", "Event created successfully.");

        return "redirect:/manage-events";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") long id, Model model) {

        Event event = findEvent(id);

        if (event.isCancelled()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Event is cancelled");
        }

        model.addAttribute("event", toManagedEvent(event));
        model.addAttribute("editing", true);

        return "event-form";
    }

    @Transactional
    @PostMapping("/{id}/edit")
    public String editEvent(
            @PathVariable("id") long id,
            @RequestParam("name") String name,
            @RequestParam("description") String description,
            @RequestParam("date") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam("time") @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime time,
            @RequestParam("location") String location,
            @RequestParam("category") String category,
            Model model,
            RedirectAttributes redirectAttributes) {

        Event existingEvent = findEvent(id);

        if (existingEvent.isCancelled()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Event is cancelled");
        }

        ManagedEvent updatedEvent = new ManagedEvent(
                id, name, description, date, time,
                location, category, false);

        String error = validateEvent(updatedEvent);

        if (error != null) {
            model.addAttribute("event", updatedEvent);
            model.addAttribute("editing", true);
            model.addAttribute("error", error);
            return "event-form";
        }

        existingEvent.updateDetails(
                name, description, date, time,
                location, category);

        eventRepository.save(existingEvent);

        redirectAttributes.addFlashAttribute(
                "success", "Event updated successfully.");

        return "redirect:/manage-events";
    }

    @Transactional
    @PostMapping("/{id}/cancel")
    public String cancelEvent(
            @PathVariable("id") long id,
            RedirectAttributes redirectAttributes) {

        Event event = findEvent(id);

        event.cancel();
        eventRepository.save(event);

        redirectAttributes.addFlashAttribute(
                "success", "Event cancelled successfully.");

        return "redirect:/manage-events";
    }

    private Event findEvent(long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Event not found"));
    }

    private ManagedEvent toManagedEvent(Event event) {
        return new ManagedEvent(
                event.getId(),
                event.getName(),
                event.getDescription(),
                event.getDate(),
                event.getTime(),
                event.getLocation(),
                event.getCategory(),
                event.isCancelled());
    }

    private String validateEvent(ManagedEvent event) {

        if (event.name().isBlank()
                || event.description().isBlank()
                || event.location().isBlank()
                || event.category().isBlank()) {
            return "All fields are required.";
        }

        if (event.date() == null || event.time() == null) {
            return "Date and time are required.";
        }

        if (event.date().isBefore(LocalDate.now())) {
            return "Event date cannot be in the past.";
        }

        if (event.name().length() > 150
                || event.location().length() > 150
                || event.category().length() > 80) {
            return "Event name, location or category is too long.";
        }

        return null;
    }
}
