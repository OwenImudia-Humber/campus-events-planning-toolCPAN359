package com.campus.events.repository;

import com.campus.events.model.Event;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EventRepository extends JpaRepository<Event, Long> {

    List<Event> findAllByOrganizerIdOrderByIdAsc(Long organizerId);

    Optional<Event> findByIdAndOrganizerId(Long id, Long organizerId);

    @Query("""
            SELECT e FROM Event e
            WHERE e.date >= CURRENT_DATE
              AND e.cancelled = false
              AND (:search IS NULL OR LOWER(e.name) LIKE LOWER(CONCAT('%', :search, '%')))
              AND (:category IS NULL OR e.category = :category)
              AND (:fromDate IS NULL OR e.date >= :fromDate)
            ORDER BY e.date, e.time
            """)
    List<Event> search(
            @Param("search") String search,
            @Param("category") String category,
            @Param("fromDate") LocalDate fromDate
    );

    @Query("SELECT DISTINCT e.category FROM Event e ORDER BY e.category")
    List<String> findDistinctCategories();
}