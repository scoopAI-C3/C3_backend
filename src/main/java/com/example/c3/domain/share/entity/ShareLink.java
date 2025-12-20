package com.example.c3.domain.share.entity;

import com.example.c3.domain.session.entity.Session;
import com.example.c3.global.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "share_links")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class ShareLink extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 공유 링크 토큰 (URL에 사용되는 고유 식별자)
     */
    @Column(name = "share_token", nullable = false, unique = true, length = 32)
    private String shareToken;

    /**
     * 공유 대상 세션
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "session_id", nullable = false)
    private Session session;

    /**
     * 공유 링크 만료 시간 (null이면 무제한)
     */
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;

    /**
     * 공유 링크 활성화 여부
     */
    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    /**
     * 조회 수
     */
    @Column(name = "view_count", nullable = false)
    @Builder.Default
    private Integer viewCount = 0;

    /**
     * 링크 비활성화
     */
    public void deactivate() {
        this.isActive = false;
    }

    /**
     * 조회 수 증가
     */
    public void incrementViewCount() {
        this.viewCount++;
    }

    /**
     * 만료 여부 확인
     */
    public boolean isExpired() {
        if (expiresAt == null) {
            return false;
        }
        return LocalDateTime.now().isAfter(expiresAt);
    }

    /**
     * 유효한 링크인지 확인
     */
    public boolean isValid() {
        return isActive && !isExpired();
    }
}
