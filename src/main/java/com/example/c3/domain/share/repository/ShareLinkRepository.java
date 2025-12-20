package com.example.c3.domain.share.repository;

import com.example.c3.domain.share.entity.ShareLink;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ShareLinkRepository extends JpaRepository<ShareLink, Long> {

    /**
     * 공유 토큰으로 활성화된 ShareLink 조회
     */
    @Query("SELECT sl FROM ShareLink sl " +
            "JOIN FETCH sl.session s " +
            "LEFT JOIN FETCH s.events " +
            "WHERE sl.shareToken = :token AND sl.isActive = true")
    Optional<ShareLink> findByShareTokenWithSession(@Param("token") String shareToken);

    /**
     * 공유 토큰으로 ShareLink 조회
     */
    Optional<ShareLink> findByShareToken(String shareToken);

    /**
     * 세션 ID로 모든 공유 링크 조회
     */
    @Query("SELECT sl FROM ShareLink sl WHERE sl.session.sessionId = :sessionId ORDER BY sl.createdAt DESC")
    List<ShareLink> findBySessionId(@Param("sessionId") String sessionId);

    /**
     * 세션 ID로 활성화된 공유 링크 조회
     */
    @Query("SELECT sl FROM ShareLink sl WHERE sl.session.sessionId = :sessionId AND sl.isActive = true ORDER BY sl.createdAt DESC")
    List<ShareLink> findActiveBySessionId(@Param("sessionId") String sessionId);

    /**
     * 공유 토큰 존재 여부 확인
     */
    boolean existsByShareToken(String shareToken);
}
