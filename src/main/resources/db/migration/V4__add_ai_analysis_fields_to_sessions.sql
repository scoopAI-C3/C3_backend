-- V4: sessions 테이블에 AI 분석 결과 필드 추가
-- strengths, cautions, refinement_rate, decision_event_frequency

ALTER TABLE sessions
ADD COLUMN strengths JSON AFTER tradeoff;

ALTER TABLE sessions
ADD COLUMN cautions JSON AFTER strengths;

ALTER TABLE sessions
ADD COLUMN refinement_rate VARCHAR(20) AFTER cautions;

ALTER TABLE sessions
ADD COLUMN decision_event_frequency VARCHAR(20) AFTER refinement_rate;
