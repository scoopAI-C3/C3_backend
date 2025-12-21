package com.example.c3.domain.session.service;

import com.example.c3.domain.aicollaboration.entity.AiCollaborationTypeContent;
import com.example.c3.domain.aicollaboration.repository.AiCollaborationTypeContentRepository;
import com.example.c3.domain.session.dto.*;
import com.example.c3.domain.session.entity.Session;
import com.example.c3.domain.session.entity.SessionEvent;
import com.example.c3.domain.session.entity.SessionStatus;
import com.example.c3.domain.session.repository.SessionEventRepository;
import com.example.c3.domain.session.repository.SessionRepository;
import com.example.c3.global.code.status.ErrorStatus;
import com.example.c3.global.exception.GeneralException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class SessionService {

    private final SessionRepository sessionRepository;
    private final SessionEventRepository sessionEventRepository;
    private final SpoonAIService spoonAIService;
    private final AiCollaborationTypeContentRepository contentRepository;

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    /**
     * 세션 시작 API
     * 백엔드에서 UUID 기반 세션 ID 생성
     */
    @Transactional
    public SessionStartResponseDto startSession(String clientIp) {
        // 백엔드에서 세션 ID 생성 (UUID)
        String sessionId = generateSessionId();

        // 새 세션 생성
        Session session = Session.builder()
                .sessionId(sessionId)
                .clientIp(clientIp)
                .status(SessionStatus.ACTIVE)
                .startedAt(LocalDateTime.now())
                .build();

        sessionRepository.save(session);

        log.info("Session started: {}", sessionId);

        return SessionStartResponseDto.of(sessionId, session.getStartedAt().format(TIME_FORMATTER));
    }

    /**
     * UUID 기반 세션 ID 생성
     */
    private String generateSessionId() {
        return "session-" + UUID.randomUUID().toString().substring(0, 8);
    }

    /**
     * 행동 관찰 API - 프론트에서 전송한 데이터 기반으로 분석
     */
    @Transactional
    public ObserveResponseDto observe(ObserveRequestDto request, String clientIp) {
        String sessionId = request.getSessionId();

        // 세션 조회 또는 생성
        Session session = sessionRepository.findBySessionId(sessionId)
                .orElseGet(() -> createAndSaveSession(sessionId, clientIp));

        // 프론트에서 전송한 메트릭
        ObserveRequestDto.InteractionMetricsDto metrics = request.getInteractionMetrics();
        Integer promptCount = metrics.getPromptSubmitCount();
        Double avgInterval = metrics.getAvgPromptIntervalSec();
        Boolean refinementDetected = metrics.getRefinementLoopDetected();

        LocalDateTime now = LocalDateTime.now();

        // Timeline 이벤트들 저장 (개별 이벤트는 refinementLoop 0으로 설정)
        if (request.getInteractionTimeline() != null) {
            for (ObserveRequestDto.InteractionTimelineDto timelineItem : request.getInteractionTimeline()) {
                log.debug("Timeline item: type={}, domain={}, timestamp={}",
                        timelineItem.getType(), timelineItem.getDomain(), timelineItem.getTimestamp());
                SessionEvent event = SessionEvent.builder()
                        .eventType(timelineItem.getType())
                        .domain(timelineItem.getDomain())
                        .promptCount(1)
                        .avgPromptInterval(avgInterval)
                        .refinementLoop(0)  // 개별 이벤트는 0, 요약 이벤트에서만 refinement 표시
                        .recordedAt(now)
                        .build();
                session.addEvent(event);
            }
        }

        // 요약 이벤트 저장 (domain은 null로 설정하여 aiToolUsage 중복 계산 방지)
        String eventType = determineEventType(promptCount, avgInterval, refinementDetected);
        SessionEvent summaryEvent = SessionEvent.builder()
                .eventType(eventType)
                .domain(null)  // aiToolUsage는 timeline 이벤트 기반으로만 계산
                .promptCount(promptCount)
                .avgPromptInterval(avgInterval)
                .refinementLoop(refinementDetected != null && refinementDetected ? 1 : 0)
                .recordedAt(now)
                .build();
        session.addEvent(summaryEvent);

        sessionRepository.save(session);

        // 프론트 데이터 기반으로 Agent 해석 이벤트 생성
        String startTime = calculateStartTime(request);
        String endTime = now.format(TIME_FORMATTER);
        String summary = generateSummary(promptCount, avgInterval, refinementDetected);
        String agentState = determineAgentState(promptCount, avgInterval, refinementDetected);

        ObserveResponseDto.AgentEventDto agentEvent = ObserveResponseDto.AgentEventDto.builder()
                .type(eventType)
                .startTime(startTime)
                .endTime(endTime)
                .summary(summary)
                .build();

        log.info("Observed event for session {}: type={}, summary={}", sessionId, eventType, summary);

        return ObserveResponseDto.of(agentState, agentEvent);
    }

    /**
     * Timeline에서 시작 시간 추출
     */
    private String calculateStartTime(ObserveRequestDto request) {
        List<ObserveRequestDto.InteractionTimelineDto> timeline = request.getInteractionTimeline();
        if (timeline != null && !timeline.isEmpty()) {
            return timeline.get(0).getTimestamp();
        }
        return LocalDateTime.now().format(TIME_FORMATTER);
    }

    /**
     * 프론트 데이터 기반 요약 생성
     */
    private String generateSummary(Integer promptCount, Double avgInterval, Boolean refinementDetected) {
        StringBuilder summary = new StringBuilder();
        int count = promptCount != null ? promptCount : 0;

        // 연속 질문 패턴
        if (count >= 3) {
            summary.append("연속 질문 ").append(count).append("회");

            if (avgInterval != null && avgInterval < 10) {
                summary.append(" 후 실행 결정을 AI에게 위임");
            } else if (avgInterval != null && avgInterval > 30) {
                summary.append(" → 신중한 판단 후 결정");
            }
        }

        // 수정/재질문 패턴
        if (refinementDetected != null && refinementDetected) {
            if (summary.length() > 0) summary.append(" | ");
            summary.append("수정·재질문 반복 → 사고 보조 중심 사용");
        }

        // 단일 질문
        if (count == 1) {
            summary.append("단일 질문 → 검증 목적 사용");
        }

        // 기본값
        if (summary.length() == 0) {
            summary.append("AI와 상호작용 진행 중");
        }

        return summary.toString();
    }

    /**
     * 이벤트 타입 결정
     */
    private String determineEventType(Integer promptCount, Double avgInterval, Boolean refinementDetected) {
        int count = promptCount != null ? promptCount : 0;

        if (refinementDetected != null && refinementDetected) {
            return "REFINEMENT_LOOP";
        }
        if (count >= 5 && avgInterval != null && avgInterval < 10) {
            return "RAPID_INTERACTION";
        }
        if (count >= 3) {
            return "INTERACTION_SUMMARY";
        }
        return "SINGLE_INTERACTION";
    }

    /**
     * Agent 상태 결정
     */
    private String determineAgentState(Integer promptCount, Double avgInterval, Boolean refinementDetected) {
        if (refinementDetected != null && refinementDetected) {
            return "INTERVENTION_NEEDED";
        }
        if (avgInterval != null && avgInterval < 5.0) {
            return "RAPID_USAGE_DETECTED";
        }
        return "INTERACTION_SUMMARY";
    }

    @Transactional
    public AnalyzeResponseDto analyze(AnalyzeRequestDto request) {
        String sessionId = request.getSessionId();
        String language = request.getLanguage() != null ? request.getLanguage() : "ko";

        Session session = sessionRepository.findBySessionIdWithEvents(sessionId)
                .orElseThrow(() -> new GeneralException(ErrorStatus.SESSION_NOT_FOUND));

        List<SessionEvent> events = session.getEvents();

        // Spoon AI를 통한 분석 수행 (language 전달)
        SpoonAIService.AnalysisResult result = spoonAIService.analyzeSession(session, events, language);

        // Decision boundary 카운트 (프론트 데이터 기반)
        int decisionCount = (int) events.stream()
                .filter(e -> "DECISION_BOUNDARY".equals(e.getEventType()) ||
                        "INTERACTION_SUMMARY".equals(e.getEventType()) ||
                        "RAPID_INTERACTION".equals(e.getEventType()) ||
                        "REFINEMENT_LOOP".equals(e.getEventType()))
                .count();

        log.info("Analysis result for session {}: style={}, relativeStyles={}, strengths={}, cautions={}",
                sessionId, result.style(), result.relativeStylesJson(), result.strengthsJson(), result.cautionsJson());

        // 결과 저장 (AI 분석 결과 기반)
        session.updateAnalysisResult(
                result.style(),
                result.styleDescription(),
                decisionCount,
                result.aiUsageFrequency(),
                result.avgPromptInterval(),
                result.savedTimeMinutes(),
                result.tradeoff(),
                result.strengthsJson(),
                result.cautionsJson(),
                result.refinementRate(),
                result.decisionEventFrequency(),
                result.relativeStylesJson()
        );

        // 그래프 데이터 저장
        session.updateGraphData(
                result.graphExecutionJson(),
                result.graphMetricsJson(),
                result.graphPatternsJson(),
                result.llmInsightsJson(),
                result.patternInsightsJson()
        );

        // saveAndFlush로 즉시 DB에 반영 (트랜잭션 타이밍 문제 해결)
        sessionRepository.saveAndFlush(session);

        log.info("Analysis saved for session {}: status={}", sessionId, session.getStatus());

        return AnalyzeResponseDto.success(sessionId);
    }

    public ResultResponseDto getResult(String sessionId, String language) {
        Session session = sessionRepository.findBySessionIdWithEvents(sessionId)
                .orElseThrow(() -> new GeneralException(ErrorStatus.SESSION_NOT_FOUND));

        if (session.getStatus() != SessionStatus.ANALYZED) {
            throw new GeneralException(ErrorStatus.SESSION_NOT_ANALYZED);
        }

        // 스타일 콘텐츠 조회 (언어별)
        Map<String, String> styleContentMap = getStyleContentMap(session.getStyle(), language);

        return ResultResponseDto.from(session, styleContentMap, language);
    }

    /**
     * 스타일명으로 콘텐츠 Map 조회
     * "AI-Driven Executor" -> "AI_DRIVEN_EXECUTOR"로 변환하여 조회
     * @param language "ko" 또는 "en" (기본값: "ko")
     */
    private Map<String, String> getStyleContentMap(String styleName, String language) {
        if (styleName == null) {
            return Map.of();
        }

        // 언어 기본값 설정
        String lang = (language != null && language.equalsIgnoreCase("en")) ? "en" : "ko";

        // 스타일명을 type_code로 변환
        String typeCode = styleName.toUpperCase()
                .replace("-", "_")
                .replace(" ", "_");

        List<AiCollaborationTypeContent> contents = contentRepository.findByTypeCodeAndLanguageOrderByDisplayOrderAsc(typeCode, lang);

        // sectionKey -> content Map으로 변환
        return contents.stream()
                .collect(Collectors.toMap(
                        AiCollaborationTypeContent::getSectionKey,
                        AiCollaborationTypeContent::getContent,
                        (existing, replacement) -> existing  // 중복 시 기존 값 유지
                ));
    }

    /**
     * 그래프 분석 결과 조회 API
     * 파이썬 SpoonOS 서비스에서 반환한 Graph 실행 정보 조회
     * @param language "ko" 또는 "en" (기본값: "ko")
     */
    public GraphResponseDto getGraph(String sessionId, String language) {
        Session session = sessionRepository.findBySessionIdWithEvents(sessionId)
                .orElseThrow(() -> new GeneralException(ErrorStatus.SESSION_NOT_FOUND));

        if (session.getStatus() != SessionStatus.ANALYZED) {
            throw new GeneralException(ErrorStatus.SESSION_NOT_ANALYZED);
        }

        // 스타일 콘텐츠 조회 (언어별)
        Map<String, String> styleContentMap = getStyleContentMap(session.getStyle(), language);

        log.info("Graph data retrieved for session {} with language {}", sessionId, language);

        return GraphResponseDto.from(session, styleContentMap, language);
    }

    public RecentSessionResponseDto getRecentSessions(String clientIp, int limit) {
        List<SessionEvent> events = sessionEventRepository.findRecentEventsByClientIp(clientIp);
        List<SessionEvent> limitedEvents = events.stream()
                .limit(limit)
                .toList();
        return RecentSessionResponseDto.from(limitedEvents);
    }

    private Session createAndSaveSession(String sessionId, String clientIp) {
        Session session = Session.builder()
                .sessionId(sessionId)
                .clientIp(clientIp)
                .status(SessionStatus.ACTIVE)
                .startedAt(LocalDateTime.now())
                .build();
        return sessionRepository.save(session);
    }
}
