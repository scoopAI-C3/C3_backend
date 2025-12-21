-- V8: 다국어 지원 추가
-- language 컬럼 추가 + 영어 데이터 삽입

-- ============================================================
-- 2. 복합 유니크 인덱스 추가
-- (MySQL에서는 DROP INDEX IF EXISTS 사용 불가)
-- ============================================================
CREATE UNIQUE INDEX uk_type_section_lang
    ON ai_collaboration_type_content (type_code, section_key, language);

-- ============================================================
-- 3. 영어 데이터 삽입
-- ============================================================

-- AI-Driven Executor (English)
INSERT INTO ai_collaboration_type_content
(type_code, language, section_key, content, display_order)
VALUES
    ('AI_DRIVEN_EXECUTOR', 'en', 'tagline', 'A type that uses AI as an execution partner', 1),
    ('AI_DRIVEN_EXECUTOR', 'en', 'summary', 'You utilize AI not as a tool, but as the main driver of execution. Your collaboration style is optimized for rapid prototyping and delivering results.', 2),
    ('AI_DRIVEN_EXECUTOR', 'en', 'today_message', 'Today, you partnered with AI to make the fastest decisions repeatedly.', 3),
    ('AI_DRIVEN_EXECUTOR', 'en', 'description', 'You prioritize execution speed after making decisions. Rather than waiting for your thoughts to be perfectly organized, you prefer to quickly produce results and move forward with AI. AI is not just a "reference" for you—it is an execution partner you work with.', 4),
    ('AI_DRIVEN_EXECUTOR', 'en', 'catchphrase', 'An execution-focused collaborator moving forward fastest with AI', 5),
    ('AI_DRIVEN_EXECUTOR', 'en', 'strength_1', 'Rapid prototyping and idea validation', 6),
    ('AI_DRIVEN_EXECUTOR', 'en', 'strength_2', 'Maximized execution speed', 7),
    ('AI_DRIVEN_EXECUTOR', 'en', 'strength_3', 'Optimized for hackathons and MVP development', 8),
    ('AI_DRIVEN_EXECUTOR', 'en', 'caution_1', 'Need for careful consideration in important decisions', 9),
    ('AI_DRIVEN_EXECUTOR', 'en', 'caution_2', 'Recommended to incorporate deeper thinking for long-term strategy', 10),
    ('AI_DRIVEN_EXECUTOR', 'en', 'tip', 'Leverage AI''s quick execution power, but for critical decisions, it''s good to take a moment to pause.', 11);

-- AI-Assisted Thinker (English)
INSERT INTO ai_collaboration_type_content
(type_code, language, section_key, content, display_order)
VALUES
    ('AI_ASSISTED_THINKER', 'en', 'tagline', 'A type that thinks deeply with AI', 1),
    ('AI_ASSISTED_THINKER', 'en', 'summary', 'You utilize AI as a thinking partner. Your collaboration style involves exploring various perspectives before reaching conclusions and developing ideas through conversations with AI.', 2),
    ('AI_ASSISTED_THINKER', 'en', 'today_message', 'Today, you expanded your thinking through deep conversations with AI.', 3),
    ('AI_ASSISTED_THINKER', 'en', 'description', 'You view AI not as a simple answer provider, but as a companion in thinking. You prefer questions like "What do you think about this?" or "Are there other perspectives?" to explore problems together with AI. The final judgment is yours, but you actively utilize AI''s perspective in the process.', 4),
    ('AI_ASSISTED_THINKER', 'en', 'catchphrase', 'A deep collaborator who expands thinking through AI conversations', 5),
    ('AI_ASSISTED_THINKER', 'en', 'strength_1', 'Problem analysis from multiple perspectives', 6),
    ('AI_ASSISTED_THINKER', 'en', 'strength_2', 'Deep and thoughtful decision-making', 7),
    ('AI_ASSISTED_THINKER', 'en', 'strength_3', 'Creative idea discovery', 8),
    ('AI_ASSISTED_THINKER', 'en', 'caution_1', 'Time consumption in situations requiring quick decisions', 9),
    ('AI_ASSISTED_THINKER', 'en', 'caution_2', 'Possibility of over-analysis in simple tasks', 10),
    ('AI_ASSISTED_THINKER', 'en', 'tip', 'Deep thinking is a great strength. However, try to balance speed and depth depending on the situation.', 11);

-- AI Checker (English)
INSERT INTO ai_collaboration_type_content
(type_code, language, section_key, content, display_order)
VALUES
    ('AI_CHECKER', 'en', 'tagline', 'A type that uses AI as a verification partner', 1),
    ('AI_CHECKER', 'en', 'summary', 'You think and decide on your own first, then verify and supplement through AI. This collaboration style maintains independent judgment while using AI as a quality control tool.', 2),
    ('AI_CHECKER', 'en', 'today_message', 'Today, you verified your own judgments with AI to enhance quality.', 3),
    ('AI_CHECKER', 'en', 'description', 'Rather than asking AI for answers first, you organize your thoughts and then verify through AI. You prefer verification-focused questions like "Is this direction correct?" or "Did I miss anything?" AI is your secondary reviewer and quality assurance partner.', 4),
    ('AI_CHECKER', 'en', 'catchphrase', 'A careful collaborator balancing independent judgment and AI verification', 5),
    ('AI_CHECKER', 'en', 'strength_1', 'High independence and autonomous thinking', 6),
    ('AI_CHECKER', 'en', 'strength_2', 'Completeness and accuracy of results', 7),
    ('AI_CHECKER', 'en', 'strength_3', 'Careful and stable decision-making', 8),
    ('AI_CHECKER', 'en', 'caution_1', 'May miss opportunities for creative AI utilization', 9),
    ('AI_CHECKER', 'en', 'caution_2', 'May be passive in exploring new ideas', 10),
    ('AI_CHECKER', 'en', 'tip', 'Verification-focused usage is excellent. Sometimes try asking AI for new ideas as well.', 11);

-- Balanced Collaborator (English)
INSERT INTO ai_collaboration_type_content
(type_code, language, section_key, content, display_order)
VALUES
    ('BALANCED_COLLABORATOR', 'en', 'tagline', 'A type that flexibly utilizes AI according to the situation', 1),
    ('BALANCED_COLLABORATOR', 'en', 'summary', 'You flexibly adjust your AI utilization method according to the situation. Sometimes you request quick execution, sometimes deep thinking, and sometimes verification, finding the optimal collaboration method.', 2),
    ('BALANCED_COLLABORATOR', 'en', 'today_message', 'Today, you collaborated flexibly with AI according to each situation, maintaining balance.', 3),
    ('BALANCED_COLLABORATOR', 'en', 'description', 'You are not fixed to one collaboration pattern. For urgent tasks, you utilize AI''s execution power; for important decisions, you think together; and for final checks, you use AI as a verification tool. Flexibility is your greatest strength.', 4),
    ('BALANCED_COLLABORATOR', 'en', 'catchphrase', 'A flexible collaborator finding optimal AI collaboration in every situation', 5),
    ('BALANCED_COLLABORATOR', 'en', 'strength_1', 'Optimal AI utilization for each situation', 6),
    ('BALANCED_COLLABORATOR', 'en', 'strength_2', 'High adaptability and flexibility', 7),
    ('BALANCED_COLLABORATOR', 'en', 'strength_3', 'Capable of handling various work types', 8),
    ('BALANCED_COLLABORATOR', 'en', 'caution_1', 'Possible efficiency reduction due to lack of consistent strategy', 9),
    ('BALANCED_COLLABORATOR', 'en', 'caution_2', 'Energy consumption in situational judgment', 10),
    ('BALANCED_COLLABORATOR', 'en', 'tip', 'Flexibility is a great advantage. Organizing frequently used patterns can enable more efficient collaboration.', 11);
