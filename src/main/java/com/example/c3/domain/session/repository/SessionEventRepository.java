package com.example.c3.domain.session.repository;

import com.example.c3.domain.session.entity.SessionEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SessionEventRepository extends JpaRepository<SessionEvent, Long> {

    @Query("SELECT e FROM SessionEvent e WHERE e.session.sessionId = :sessionId ORDER BY e.eventTimestamp ASC")
    List<SessionEvent> findBySessionIdOrderByTimestamp(@Param("sessionId") String sessionId);

    @Query("SELECT e FROM SessionEvent e WHERE e.session.sessionId = :sessionId AND e.eventType = :eventType")
    List<SessionEvent> findBySessionIdAndEventType(@Param("sessionId") String sessionId, @Param("eventType") String eventType);

    void deleteAllBySessionId(Long sessionId);
}
