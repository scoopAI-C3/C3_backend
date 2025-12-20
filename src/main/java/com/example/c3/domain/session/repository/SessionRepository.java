package com.example.c3.domain.session.repository;

import com.example.c3.domain.session.entity.Session;
import com.example.c3.domain.session.entity.SessionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SessionRepository extends JpaRepository<Session, Long> {

    Optional<Session> findBySessionId(String sessionId);

    @Query("SELECT s FROM Session s LEFT JOIN FETCH s.events WHERE s.sessionId = :sessionId")
    Optional<Session> findBySessionIdWithEvents(@Param("sessionId") String sessionId);

    List<Session> findByClientIpAndStatusOrderByCreatedAtDesc(String clientIp, SessionStatus status);

    @Query("SELECT s FROM Session s WHERE s.clientIp = :clientIp AND s.status = 'ANALYZED' ORDER BY s.endedAt DESC")
    List<Session> findRecentAnalyzedByClientIp(@Param("clientIp") String clientIp);

    boolean existsBySessionId(String sessionId);
}
