package com.campus.events.model;

import java.time.LocalDate;
import java.time.LocalTime;

public record ManagedEvent(
    long id,
    String name,
    String description,
    LocalDate date,
    LocalTime time,
    String location,
    String category,
    boolean cancelled
) {
}
