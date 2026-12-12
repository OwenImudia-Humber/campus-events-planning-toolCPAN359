package com.campus.events.repository;

import com.campus.events.model.Event;
import com.campus.events.model.Registration;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    boolean existsByUserIdAndEventId(Long userId, Long eventId);

    Optional<Registration> findByUserIdAndEventId(Long userId, Long eventId);

    @Query("SELECT r.event.id FROM Registration r WHERE r.user.id = :userId")
    List<Long> findEventIdsByUserId(@Param("userId") Long userId);

    @Query("""
            SELECT r.event FROM Registration r
            WHERE r.user.id = :userId
            ORDER BY r.event.date, r.event.time
            """)
    List<Event> findEventsByUserId(@Param("userId") Long userId);
}
