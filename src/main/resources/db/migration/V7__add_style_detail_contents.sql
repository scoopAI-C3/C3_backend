-- V7: AI 협업 스타일별 상세 설명 데이터 추가
-- 결과 화면에서 표시할 상세 멘트들

-- 기존 데이터 삭제 후 재삽입 (더 상세한 설명으로 교체)
DELETE FROM ai_collaboration_type_content WHERE type_code IN ('AI_DRIVEN_EXECUTOR', 'AI_ASSISTED_THINKER', 'AI_CHECKER', 'BALANCED_COLLABORATOR');

-- ============================================================
-- AI-Driven Executor (AI를 실행 파트너로 사용하는 타입)
-- ============================================================
INSERT INTO ai_collaboration_type_content (type_code, section_key, content, display_order) VALUES
('AI_DRIVEN_EXECUTOR', 'tagline', 'AI를 실행 파트너로 사용하는 타입', 1),
('AI_DRIVEN_EXECUTOR', 'summary', '당신은 AI를 도구가 아닌 실행의 주체로 활용합니다. 빠른 프로토타이핑과 결과 도출에 최적화된 협업 방식을 가지고 있습니다.', 2),
('AI_DRIVEN_EXECUTOR', 'today_message', '오늘 당신은 AI를 실행 파트너로 삼아 가장 빠른 선택을 반복한 하루를 보냈습니다.', 3),
('AI_DRIVEN_EXECUTOR', 'description', '당신은 결정 이후의 실행 속도를 가장 중요하게 여깁니다. 완벽하게 생각이 정리되기를 기다리기보다, AI를 통해 빠르게 결과를 만들고 움직이는 쪽에 가깝습니다. AI는 당신에게 ''참고 자료''가 아니라 함께 일하는 실행 파트너입니다.', 4),
('AI_DRIVEN_EXECUTOR', 'catchphrase', 'AI와 함께 가장 빠르게 앞으로 나아가는 실행형 협업자', 5),
('AI_DRIVEN_EXECUTOR', 'strength_1', '빠른 프로토타이핑과 아이디어 검증', 6),
('AI_DRIVEN_EXECUTOR', 'strength_2', '실행 속도 극대화', 7),
('AI_DRIVEN_EXECUTOR', 'strength_3', '해커톤, MVP 개발에 최적화', 8),
('AI_DRIVEN_EXECUTOR', 'caution_1', '중요한 의사결정 시 신중함 필요', 9),
('AI_DRIVEN_EXECUTOR', 'caution_2', '장기적 전략 수립 시 깊은 사고 병행 권장', 10),
('AI_DRIVEN_EXECUTOR', 'tip', 'AI의 빠른 실행력을 활용하되, 중요한 결정에서는 한 템포 쉬어가는 것도 좋습니다.', 11);

-- ============================================================
-- AI-Assisted Thinker (AI와 함께 생각하는 타입)
-- ============================================================
INSERT INTO ai_collaboration_type_content (type_code, section_key, content, display_order) VALUES
('AI_ASSISTED_THINKER', 'tagline', 'AI와 함께 깊이 생각하는 타입', 1),
('AI_ASSISTED_THINKER', 'summary', '당신은 AI를 사고의 파트너로 활용합니다. 결론을 내리기 전 다양한 관점을 탐색하고, AI와의 대화를 통해 생각을 발전시키는 협업 방식을 가지고 있습니다.', 2),
('AI_ASSISTED_THINKER', 'today_message', '오늘 당신은 AI와 깊은 대화를 나누며 생각을 확장한 하루를 보냈습니다.', 3),
('AI_ASSISTED_THINKER', 'description', '당신은 AI를 단순한 답변 제공자가 아닌 사고의 동반자로 여깁니다. "이건 어떻게 생각해?", "다른 관점은 없을까?"와 같은 질문을 통해 AI와 함께 문제를 탐구합니다. 최종 판단은 당신이 하지만, 그 과정에서 AI의 시각을 적극 활용합니다.', 4),
('AI_ASSISTED_THINKER', 'catchphrase', 'AI와의 대화로 사고를 확장하는 깊이 있는 협업자', 5),
('AI_ASSISTED_THINKER', 'strength_1', '다양한 관점에서의 문제 분석', 6),
('AI_ASSISTED_THINKER', 'strength_2', '깊이 있는 의사결정', 7),
('AI_ASSISTED_THINKER', 'strength_3', '창의적 아이디어 발굴', 8),
('AI_ASSISTED_THINKER', 'caution_1', '빠른 결정이 필요한 상황에서 시간 소요', 9),
('AI_ASSISTED_THINKER', 'caution_2', '단순 작업에서는 과도한 분석 가능성', 10),
('AI_ASSISTED_THINKER', 'tip', '깊이 있는 사고는 큰 장점입니다. 다만 상황에 따라 속도와 깊이의 균형을 조절해보세요.', 11);

-- ============================================================
-- AI Checker (AI를 검증 도구로 활용하는 타입)
-- ============================================================
INSERT INTO ai_collaboration_type_content (type_code, section_key, content, display_order) VALUES
('AI_CHECKER', 'tagline', 'AI를 검증 파트너로 활용하는 타입', 1),
('AI_CHECKER', 'summary', '당신은 먼저 스스로 생각하고 결정한 후, AI를 통해 검증하고 보완합니다. 주체적인 판단력을 유지하면서 AI를 품질 관리 도구로 활용하는 협업 방식입니다.', 2),
('AI_CHECKER', 'today_message', '오늘 당신은 스스로의 판단을 AI와 함께 검증하며 완성도를 높인 하루를 보냈습니다.', 3),
('AI_CHECKER', 'description', '당신은 AI에게 먼저 답을 구하기보다, 자신의 생각을 정리한 후 AI를 통해 확인합니다. "이 방향이 맞을까?", "놓친 부분이 있을까?"와 같은 검증 중심의 질문을 선호합니다. AI는 당신에게 2차 검토자이자 품질 보증 파트너입니다.', 4),
('AI_CHECKER', 'catchphrase', '주체적 판단과 AI 검증의 균형을 이루는 신중한 협업자', 5),
('AI_CHECKER', 'strength_1', '높은 주체성과 독립적 사고력', 6),
('AI_CHECKER', 'strength_2', '결과물의 완성도와 정확성', 7),
('AI_CHECKER', 'strength_3', '신중하고 안정적인 의사결정', 8),
('AI_CHECKER', 'caution_1', 'AI의 창의적 활용 기회를 놓칠 수 있음', 9),
('AI_CHECKER', 'caution_2', '새로운 아이디어 탐색에 소극적일 수 있음', 10),
('AI_CHECKER', 'tip', '검증 중심의 활용도 훌륭합니다. 가끔은 AI에게 새로운 아이디어를 요청해보는 것도 좋습니다.', 11);

-- ============================================================
-- Balanced Collaborator (균형 잡힌 협업자)
-- ============================================================
INSERT INTO ai_collaboration_type_content (type_code, section_key, content, display_order) VALUES
('BALANCED_COLLABORATOR', 'tagline', '상황에 맞게 AI를 유연하게 활용하는 타입', 1),
('BALANCED_COLLABORATOR', 'summary', '당신은 상황에 따라 AI 활용 방식을 유연하게 조절합니다. 때로는 빠른 실행을, 때로는 깊은 사고를, 때로는 검증을 요청하며 최적의 협업 방식을 찾아갑니다.', 2),
('BALANCED_COLLABORATOR', 'today_message', '오늘 당신은 상황에 맞게 AI와 유연하게 협업하며 균형 잡힌 하루를 보냈습니다.', 3),
('BALANCED_COLLABORATOR', 'description', '당신은 하나의 협업 패턴에 고정되지 않습니다. 급한 작업에서는 AI의 실행력을, 중요한 결정에서는 함께 사고하는 방식을, 최종 점검에서는 검증 도구로 AI를 활용합니다. 유연성이 당신의 가장 큰 강점입니다.', 4),
('BALANCED_COLLABORATOR', 'catchphrase', '모든 상황에서 최적의 AI 협업을 찾아가는 유연한 협업자', 5),
('BALANCED_COLLABORATOR', 'strength_1', '상황별 최적의 AI 활용', 6),
('BALANCED_COLLABORATOR', 'strength_2', '높은 적응력과 유연성', 7),
('BALANCED_COLLABORATOR', 'strength_3', '다양한 업무 유형 대응 가능', 8),
('BALANCED_COLLABORATOR', 'caution_1', '일관된 전략 부재로 효율 저하 가능성', 9),
('BALANCED_COLLABORATOR', 'caution_2', '상황 판단에 에너지 소모', 10),
('BALANCED_COLLABORATOR', 'tip', '유연함은 큰 장점입니다. 자주 사용하는 패턴을 정리해두면 더 효율적인 협업이 가능합니다.', 11);
