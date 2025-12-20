-- V3: session_events 테이블에 domain 필드 추가
-- AI 도구 사용 추적을 위한 도메인 저장

ALTER TABLE session_events
ADD COLUMN domain VARCHAR(100) AFTER event_type;

-- 인덱스 추가
CREATE INDEX idx_event_domain ON session_events(domain);
