-- =====================================================
-- AI 협업 타입 마스터 데이터
-- =====================================================
INSERT IGNORE INTO ai_collaboration_type (type_code, display_name, color_code, is_active) VALUES
('AI_DRIVEN_EXECUTOR', 'AI-Driven Executor', 'purple', TRUE),
('AI_ASSISTED_THINKER', 'AI-Assisted Thinker', 'blue', TRUE),
('AI_CHECKER', 'AI Checker', 'green', TRUE),
('BALANCED_COLLABORATOR', 'Balanced Collaborator', 'yellow', TRUE),
('AI_FIRST_DELEGATOR', 'AI-First Delegator', 'orange', TRUE),
('HUMAN_CENTERED_CONTROLLER', 'Human-Centered Controller', 'red', TRUE);

-- =====================================================
-- AI_DRIVEN_EXECUTOR (Purple) - 실행 중심의 AI 활용
-- =====================================================
INSERT IGNORE INTO ai_collaboration_type_content (type_code, section_key, content, display_order) VALUES
('AI_DRIVEN_EXECUTOR', 'title', 'AI-Driven Executor', 1),
('AI_DRIVEN_EXECUTOR', 'subtitle', '"AI 명령을 빠르게 실행하는 타입"', 2),
('AI_DRIVEN_EXECUTOR', 'positioning_key', '포지셔닝 핵심 (중요)', 3),
('AI_DRIVEN_EXECUTOR', 'positioning_desc', '실행 중심의 AI 활용', 4),
('AI_DRIVEN_EXECUTOR', 'characteristic_1', '비교적 단순/반복 작업 요청', 5),
('AI_DRIVEN_EXECUTOR', 'characteristic_2', 'AI 명령 → 실행 즉각 수용', 6),
('AI_DRIVEN_EXECUTOR', 'characteristic_3', '판단 요청 거의 없음', 7),
('AI_DRIVEN_EXECUTOR', 'keyword', '실행력, 효율성, 속도 중시', 8),
('AI_DRIVEN_EXECUTOR', 'strength', 'AI를 통해 빠른 작업 처리 가능', 9),
('AI_DRIVEN_EXECUTOR', 'improvement', 'AI 결과물에 대한 비판적 검토 습관 기르기', 10);

-- =====================================================
-- AI_ASSISTED_THINKER (Blue) - AI + 인간 사고 병렬
-- =====================================================
INSERT IGNORE INTO ai_collaboration_type_content (type_code, section_key, content, display_order) VALUES
('AI_ASSISTED_THINKER', 'title', 'AI-Assisted Thinker', 1),
('AI_ASSISTED_THINKER', 'subtitle', '"AI와 함께 생각하는 협력형 타입"', 2),
('AI_ASSISTED_THINKER', 'positioning_key', '포지셔닝 핵심 (중요)', 3),
('AI_ASSISTED_THINKER', 'positioning_desc', 'AI + 인간 사고 병렬', 4),
('AI_ASSISTED_THINKER', 'characteristic_1', 'AI 의견 참고 후 본인이 최종 판단', 5),
('AI_ASSISTED_THINKER', 'characteristic_2', '"의견 줘", "어떻게 생각해?" 등 협의 요청', 6),
('AI_ASSISTED_THINKER', 'characteristic_3', '사고 과정에 AI를 파트너로 활용', 7),
('AI_ASSISTED_THINKER', 'keyword', '협력, 사고 확장, 다양한 관점', 8),
('AI_ASSISTED_THINKER', 'strength', 'AI를 통해 시야를 넓히면서도 주체적 판단 유지', 9),
('AI_ASSISTED_THINKER', 'improvement', 'AI 의존도가 높아지지 않도록 독립적 사고 훈련 병행', 10);

-- =====================================================
-- AI_CHECKER (Green) - 검증 역할
-- =====================================================
INSERT IGNORE INTO ai_collaboration_type_content (type_code, section_key, content, display_order) VALUES
('AI_CHECKER', 'title', 'AI Checker', 1),
('AI_CHECKER', 'subtitle', '"AI를 검증 도구로 활용하는 타입"', 2),
('AI_CHECKER', 'positioning_key', '포지셔닝 핵심 (중요)', 3),
('AI_CHECKER', 'positioning_desc', 'AI를 검증/확인 역할로 활용', 4),
('AI_CHECKER', 'characteristic_1', '본인 작업 후 AI에게 검토 요청', 5),
('AI_CHECKER', 'characteristic_2', '"이거 확인해줘", "오류 있어?" 등 검증 요청', 6),
('AI_CHECKER', 'characteristic_3', 'AI는 2차 검토자 역할', 7),
('AI_CHECKER', 'keyword', '품질 관리, 검증, 신중함', 8),
('AI_CHECKER', 'strength', '본인 작업의 완성도를 AI로 높일 수 있음', 9),
('AI_CHECKER', 'improvement', 'AI 검증에만 의존하지 않고 스스로의 검토 능력도 강화', 10);

-- =====================================================
-- BALANCED_COLLABORATOR (Yellow) - 균형형
-- =====================================================
INSERT IGNORE INTO ai_collaboration_type_content (type_code, section_key, content, display_order) VALUES
('BALANCED_COLLABORATOR', 'title', 'Balanced Collaborator', 1),
('BALANCED_COLLABORATOR', 'subtitle', '"상황에 따라 유연하게 AI를 활용하는 타입"', 2),
('BALANCED_COLLABORATOR', 'positioning_key', '포지셔닝 핵심 (중요)', 3),
('BALANCED_COLLABORATOR', 'positioning_desc', '균형 잡힌 AI 활용', 4),
('BALANCED_COLLABORATOR', 'characteristic_1', '때로는 실행 요청, 때로는 논의', 5),
('BALANCED_COLLABORATOR', 'characteristic_2', '작업 유형에 따라 유연하게 활용', 6),
('BALANCED_COLLABORATOR', 'characteristic_3', 'AI 활용 방식이 다양함', 7),
('BALANCED_COLLABORATOR', 'keyword', '유연성, 적응력, 균형', 8),
('BALANCED_COLLABORATOR', 'strength', '상황에 맞는 최적의 AI 활용 가능', 9),
('BALANCED_COLLABORATOR', 'improvement', '일관된 AI 활용 전략 수립으로 효율 극대화', 10);

-- =====================================================
-- AI_FIRST_DELEGATOR (Orange) - 판단까지 AI에게
-- =====================================================
INSERT IGNORE INTO ai_collaboration_type_content (type_code, section_key, content, display_order) VALUES
('AI_FIRST_DELEGATOR', 'title', 'AI-First Delegator', 1),
('AI_FIRST_DELEGATOR', 'subtitle', '"판단까지 AI에게 맡기는 타입"', 2),
('AI_FIRST_DELEGATOR', 'positioning_key', '포지셔닝 핵심 (중요)', 3),
('AI_FIRST_DELEGATOR', 'positioning_desc', 'Executor와 달리 ''실행''보다 ''판단''을 먼저 위임', 4),
('AI_FIRST_DELEGATOR', 'characteristic_1', '문제 인식 → 즉시 AI에게 위임', 5),
('AI_FIRST_DELEGATOR', 'characteristic_2', '결정 자체를 AI에 맡기는 경향', 6),
('AI_FIRST_DELEGATOR', 'characteristic_3', '판단 과정을 AI에게 의존', 7),
('AI_FIRST_DELEGATOR', 'keyword', '위임, 신뢰, 효율 추구', 8),
('AI_FIRST_DELEGATOR', 'strength', '빠른 의사결정과 업무 처리 가능', 9),
('AI_FIRST_DELEGATOR', 'improvement', '핵심 판단은 직접 내리는 습관 기르기', 10);

-- =====================================================
-- HUMAN_CENTERED_CONTROLLER (Red) - 도구로서의 AI
-- =====================================================
INSERT IGNORE INTO ai_collaboration_type_content (type_code, section_key, content, display_order) VALUES
('HUMAN_CENTERED_CONTROLLER', 'title', 'Human-Centered Controller', 1),
('HUMAN_CENTERED_CONTROLLER', 'subtitle', '"AI를 철저히 도구로만 쓰는 타입"', 2),
('HUMAN_CENTERED_CONTROLLER', 'positioning_key', '포지셔닝 핵심 (중요)', 3),
('HUMAN_CENTERED_CONTROLLER', 'positioning_not', 'AI를 안 쓰는 사람 ❌', 4),
('HUMAN_CENTERED_CONTROLLER', 'positioning_desc', 'AI를 의도적으로 통제하는 사람 ⭕', 5),
('HUMAN_CENTERED_CONTROLLER', 'characteristic_1', '주체성 강함', 6),
('HUMAN_CENTERED_CONTROLLER', 'characteristic_2', '판단 요청 거의 없음', 7),
('HUMAN_CENTERED_CONTROLLER', 'characteristic_3', 'AI는 참고 자료 수준으로만 활용', 8),
('HUMAN_CENTERED_CONTROLLER', 'keyword', '주체성, 통제력, 독립적 사고', 9),
('HUMAN_CENTERED_CONTROLLER', 'strength', '높은 자기 주도성과 명확한 주관 유지', 10),
('HUMAN_CENTERED_CONTROLLER', 'improvement', 'AI의 장점을 더 적극적으로 활용해보기', 11);
