package com.campus.events.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "events")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "event_date", nullable = false)
    private LocalDate date;

    @Column(name = "event_time", nullable = false)
    private LocalTime time;

    @Column(nullable = false, length = 150)
    private String location;

    @Column(nullable = false, length = 80)
    private String category;

    @Column(nullable = false, columnDefinition = "BIT(1)")
    private boolean cancelled;

    @Column(name = "organizer_id")
    private Long organizerId;

    protected Event() {
    }

    public Event(String name, String description, LocalDate date,
                 LocalTime time, String location, String category,
                 boolean cancelled) {
        this.name = name;
        this.description = description;
        this.date = date;
        this.time = time;
        this.location = location;
        this.category = category;
        this.cancelled = cancelled;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getTime() {
        return time;
    }

    public String getLocation() {
        return location;
    }

    public String getCategory() {
        return category;
    }

    public boolean isCancelled() {
        return cancelled;
    }

    public Long getOrganizerId() {
        return organizerId;
    }

    public void setOrganizerId(Long organizerId) {
        this.organizerId = organizerId;
    }

    public void updateDetails(String name, String description,
                              LocalDate date, LocalTime time,
                              String location, String category) {
        this.name = name;
        this.description = description;
        this.date = date;
        this.time = time;
        this.location = location;
        this.category = category;
    }

    public void cancel() {
        this.cancelled = true;
    }
}
