-- V1: AI 협업 분석 서비스 스키마 생성
-- 이 마이그레이션은 한 번만 실행됩니다

-- AI 협업 타입 마스터 테이블
CREATE TABLE IF NOT EXISTS ai_collaboration_type (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    type_code VARCHAR(50) UNIQUE NOT NULL,
    display_name VARCHAR(100) NOT NULL,
    color_code VARCHAR(20),
    is_active BOOLEAN DEFAULT TRUE,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- AI 협업 타입 콘텐츠 테이블
CREATE TABLE IF NOT EXISTS ai_collaboration_type_content (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    type_code VARCHAR(50) NOT NULL,
    section_key VARCHAR(50) NOT NULL,
    content TEXT NOT NULL,
    display_order INT DEFAULT 0,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_type_content_type FOREIGN KEY (type_code)
        REFERENCES ai_collaboration_type(type_code) ON DELETE CASCADE,
    INDEX idx_type_content_type_code (type_code),
    INDEX idx_type_content_section (section_key)
);

-- 세션 테이블
CREATE TABLE IF NOT EXISTS sessions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    session_id VARCHAR(36) UNIQUE NOT NULL,
    client_ip VARCHAR(45),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    started_at TIMESTAMP,
    ended_at TIMESTAMP,
    style VARCHAR(50),
    style_description TEXT,
    decision_count INT,
    ai_usage_frequency VARCHAR(20),
    avg_prompt_interval VARCHAR(20),
    saved_time_minutes INT,
    tradeoff TEXT,
    relative_styles JSON,
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_session_id (session_id),
    INDEX idx_client_ip (client_ip),
    INDEX idx_status (status)
);

-- 세션 이벤트 테이블
CREATE TABLE IF NOT EXISTS session_events (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    session_id VARCHAR(36) NOT NULL,
    event_type VARCHAR(50) NOT NULL,
    prompt_count INT,
    avg_prompt_interval DOUBLE,
    avg_prompt_length DOUBLE,
    refinement_loop INT,
    event_timestamp BIGINT,
    recorded_at TIMESTAMP,
    agent_state VARCHAR(30),
    created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    modified_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_event_session_id (session_id),
    INDEX idx_event_type (event_type)
);
