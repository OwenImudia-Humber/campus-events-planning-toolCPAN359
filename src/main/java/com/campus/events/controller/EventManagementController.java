package com.campus.events.controller;

import com.campus.events.model.ManagedEvent;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

@Controller
@RequestMapping("/manage-events")
public class EventManagementController {

    private final Map<Long, ManagedEvent> events =
            new ConcurrentSkipListMap<>();

    private final AtomicLong nextId = new AtomicLong(1);

    @ModelAttribute("today")
    public String today() {
        return LocalDate.now().toString();
    }

    @GetMapping
    public String manageEvents(Model model) {
        model.addAttribute("events",
                java.util.List.copyOf(events.values()));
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

        long id = nextId.getAndIncrement();

        events.put(id, new ManagedEvent(
                id, name, description, date, time,
                location, category, false));

        redirectAttributes.addFlashAttribute(
                "success", "Event created successfully.");

        return "redirect:/manage-events";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable("id") long id, Model model) {

        ManagedEvent event = findEvent(id);

        if (event.cancelled()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Event is cancelled");
        }

        model.addAttribute("event", event);
        model.addAttribute("editing", true);

        return "event-form";
    }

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

        ManagedEvent existingEvent = findEvent(id);

        if (existingEvent.cancelled()) {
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

        events.compute(id, (key, event) -> {
            if (event == null) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Event not found");
            }

            if (event.cancelled()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Event is cancelled");
            }

            return updatedEvent;
        });

        redirectAttributes.addFlashAttribute(
                "success", "Event updated successfully.");

        return "redirect:/manage-events";
    }

    @PostMapping("/{id}/cancel")
    public String cancelEvent(
            @PathVariable("id") long id,
            RedirectAttributes redirectAttributes) {

        events.compute(id, (key, event) -> {
            if (event == null) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Event not found");
            }

            return new ManagedEvent(
                    event.id(),
                    event.name(),
                    event.description(),
                    event.date(),
                    event.time(),
                    event.location(),
                    event.category(),
                    true);
        });

        redirectAttributes.addFlashAttribute(
                "success", "Event cancelled successfully.");

        return "redirect:/manage-events";
    }

    private ManagedEvent findEvent(long id) {
        ManagedEvent event = events.get(id);

        if (event == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Event not found");
        }

        return event;
    }

    private String validateEvent(ManagedEvent event) {

        if (event.name().isBlank()
                || event.description().isBlank()
                || event.location().isBlank()
                || event.category().isBlank()) {
            return "All fields are required.";
        }

        if (event.date().isBefore(LocalDate.now())) {
            return "Event date cannot be in the past.";
        }

        return null;
    }
}
