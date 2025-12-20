-- V5: sessions 테이블에 Graph 분석 결과 필드 추가

ALTER TABLE sessions ADD COLUMN graph_execution JSON NULL COMMENT 'Graph 실행 정보 (nodesExecuted, executionTime 등)';
ALTER TABLE sessions ADD COLUMN graph_metrics JSON NULL COMMENT 'Graph 메트릭 정보';
ALTER TABLE sessions ADD COLUMN graph_patterns JSON NULL COMMENT 'Graph 패턴 분석 결과';
ALTER TABLE sessions ADD COLUMN llm_insights JSON NULL COMMENT 'LLM 인사이트';
ALTER TABLE sessions ADD COLUMN pattern_insights JSON NULL COMMENT '패턴 인사이트';
