package com.campus.events.controller;

import com.campus.events.model.ManagedEvent;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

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

    @GetMapping
    public String manageEvents(Model model) {
        model.addAttribute("events", java.util.List.copyOf(events.values()));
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
            @RequestParam("category") String category) {

        validateEvent(name, description, location, category);

        long id = nextId.getAndIncrement();

        events.put(id, new ManagedEvent(
                id, name, description, date, time,
                location, category, false));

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
            @RequestParam("category") String category) {

        validateEvent(name, description, location, category);

        events.compute(id, (key, event) -> {
            if (event == null) {
                throw new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Event not found");
            }

            if (event.cancelled()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST, "Event is cancelled");
            }

            return new ManagedEvent(
                    id, name, description, date, time,
                    location, category, false);
        });

        return "redirect:/manage-events";
    }

    @PostMapping("/{id}/cancel")
    public String cancelEvent(@PathVariable("id") long id) {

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

    private void validateEvent(String name, String description,
                               String location, String category) {
        if (name.isBlank() || description.isBlank()
                || location.isBlank() || category.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "All fields are required");
        }
    }
}
