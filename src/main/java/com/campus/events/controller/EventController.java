
package com.campus.events.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;
import java.util.Map;

@Controller
public class EventController {

    @GetMapping("/events")
    public String showUpcomingEvents(Model model) {

        List<Map<String, String>> events = List.of(

            Map.of(
                "name", "Campus Tech Meetup",
                "description", "Meet other students interested in technology and software development.",
                "date", "December 15, 2026",
                "time", "2:00 PM",
                "location", "Computer Lab 204",
                "category", "Technology"
            ),

            Map.of(
                "name", "Winter Career Fair",
                "description", "Connect with employers and explore career opportunities.",
                "date", "January 12, 2027",
                "time", "10:00 AM",
                "location", "Campus Conference Hall",
                "category", "Career"
            )

        );

        model.addAttribute("events", events);

        return "events";
    }
}
