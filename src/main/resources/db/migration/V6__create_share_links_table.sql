-- V6: 공유 링크 테이블 생성

CREATE TABLE share_links (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    share_token VARCHAR(32) NOT NULL UNIQUE COMMENT '공유 토큰 (URL에 사용)',
    session_id BIGINT NOT NULL COMMENT '공유 대상 세션 ID',
    expires_at DATETIME NULL COMMENT '만료 시간 (NULL이면 무제한)',
    is_active BOOLEAN NOT NULL DEFAULT TRUE COMMENT '활성화 여부',
    view_count INT NOT NULL DEFAULT 0 COMMENT '조회 수',
    created_date DATETIME DEFAULT CURRENT_TIMESTAMP,
    modified_date DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_share_links_session FOREIGN KEY (session_id) REFERENCES sessions(id) ON DELETE CASCADE,
    INDEX idx_share_token (share_token),
    INDEX idx_session_id (session_id),
    INDEX idx_is_active (is_active)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='분석 결과 공유 링크';
