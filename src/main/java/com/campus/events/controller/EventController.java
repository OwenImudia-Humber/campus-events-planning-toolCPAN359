
package com.campus.events.controller;

import com.campus.events.model.Event;
import com.campus.events.repository.EventRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@Controller
public class EventController {

    private final EventRepository eventRepository;

    public EventController(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    @GetMapping("/events")
    public String showUpcomingEvents(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String date,
            Model model,
            Principal principal,
            Authentication authentication) {

        LocalDate fromDate = null;
        String dateError = null;

        if (date != null && !date.isBlank()) {
            try {
                fromDate = LocalDate.parse(date);
            } catch (DateTimeParseException e) {
                dateError = "Enter a valid date.";
            }
        }

        String searchText = (search == null) ? "" : search.trim();
        String selectedCategory = (category == null) ? "" : category.trim();

        List<Event> events = eventRepository.search(
                searchText.isEmpty() ? null : searchText,
                selectedCategory.isEmpty() ? null : selectedCategory,
                fromDate
        );

        boolean filtersActive = !searchText.isEmpty()
                || !selectedCategory.isEmpty()
                || fromDate != null;

        model.addAttribute("events", events);
        model.addAttribute("categories", eventRepository.findDistinctCategories());
        model.addAttribute("search", searchText);
        model.addAttribute("selectedCategory", selectedCategory);
        model.addAttribute("selectedDate",
                fromDate == null ? "" : fromDate.toString());
        model.addAttribute("filtersActive", filtersActive);
        model.addAttribute("dateError", dateError);
        model.addAttribute("signedIn", principal != null);
        model.addAttribute("isOrganizer", authentication != null
                && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ORGANIZER".equals(authority.getAuthority())));

        return "events";
    }
}
