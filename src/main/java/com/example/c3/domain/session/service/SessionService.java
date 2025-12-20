package com.example.c3.domain.session.service;

import com.example.c3.domain.session.dto.*;
import com.example.c3.domain.session.entity.Session;
import com.example.c3.domain.session.entity.SessionEvent;
import com.example.c3.domain.session.entity.SessionStatus;
import com.example.c3.domain.session.repository.SessionRepository;
import com.example.c3.global.code.status.ErrorStatus;
import com.example.c3.global.exception.GeneralException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class SessionService {

    private final SessionRepository sessionRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public ObserveResponseDto observe(ObserveRequestDto request, String clientIp) {
        String sessionId = request.getSessionId();
        ObserveRequestDto.EventDto eventDto = request.getEvent();

        // 세션 조회 또는 생성
        Session session = sessionRepository.findBySessionId(sessionId)
                .orElseGet(() -> createNewSession(sessionId, clientIp));

        // 이벤트 생성
        SessionEvent event = SessionEvent.builder()
                .eventType(eventDto.getType())
                .promptCount(eventDto.getPromptCount())
                .avgPromptInterval(eventDto.getAvgPromptInterval())
                .avgPromptLength(eventDto.getAvgPromptLength())
                .refinementLoop(eventDto.getRefinementLoop())
                .eventTimestamp(eventDto.getTimestamp())
                .recordedAt(LocalDateTime.now())
                .build();

        session.addEvent(event);
        sessionRepository.save(session);

        // Agent 상태 판단 (간단한 규칙 기반)
        String agentState = determineAgentState(session, eventDto);

        log.info("Observed event for session {}: type={}, agentState={}",
                sessionId, eventDto.getType(), agentState);

        return ObserveResponseDto.of(sessionId, agentState);
    }

    @Transactional
    public AnalyzeResponseDto analyze(AnalyzeRequestDto request) {
        String sessionId = request.getSessionId();

        Session session = sessionRepository.findBySessionIdWithEvents(sessionId)
                .orElseThrow(() -> new GeneralException(ErrorStatus.SESSION_NOT_FOUND));

        // 분석 수행
        AnalysisResult result = performAnalysis(session);

        // 결과 저장
        session.updateAnalysisResult(
                result.style,
                result.styleDescription,
                result.decisionCount,
                result.aiUsageFrequency,
                result.avgPromptInterval,
                result.savedTimeMinutes,
                result.tradeoff,
                result.relativeStylesJson
        );

        sessionRepository.save(session);

        log.info("Analysis completed for session {}: style={}", sessionId, result.style);

        return AnalyzeResponseDto.success(sessionId);
    }

    public ResultResponseDto getResult(String sessionId) {
        Session session = sessionRepository.findBySessionIdWithEvents(sessionId)
                .orElseThrow(() -> new GeneralException(ErrorStatus.SESSION_NOT_FOUND));

        if (session.getStatus() != SessionStatus.ANALYZED) {
            throw new GeneralException(ErrorStatus.SESSION_NOT_ANALYZED);
        }

        return ResultResponseDto.from(session);
    }

    public List<ResultResponseDto> getRecentResults(String clientIp, int limit) {
        List<Session> sessions = sessionRepository.findRecentAnalyzedByClientIp(clientIp);
        return sessions.stream()
                .limit(limit)
                .map(ResultResponseDto::from)
                .toList();
    }

    private Session createNewSession(String sessionId, String clientIp) {
        return Session.builder()
                .sessionId(sessionId)
                .clientIp(clientIp)
                .status(SessionStatus.ACTIVE)
                .startedAt(LocalDateTime.now())
                .build();
    }

    private String determineAgentState(Session session, ObserveRequestDto.EventDto eventDto) {
        // 간단한 개입 판단 로직
        // - refinementLoop가 5 이상이면 개입 필요
        // - avgPromptInterval이 너무 짧으면 (1초 미만) 개입 필요
        // - promptCount가 급격히 증가하면 개입 필요

        if (eventDto.getRefinementLoop() != null && eventDto.getRefinementLoop() >= 5) {
            return "INTERVENTION";
        }

        if (eventDto.getAvgPromptInterval() != null && eventDto.getAvgPromptInterval() < 1.0) {
            return "INTERVENTION";
        }

        return "NORMAL";
    }

    private AnalysisResult performAnalysis(Session session) {
        List<SessionEvent> events = session.getEvents();

        // 기본 메트릭 계산
        int totalPromptCount = events.stream()
                .filter(e -> e.getPromptCount() != null)
                .mapToInt(SessionEvent::getPromptCount)
                .sum();

        double avgInterval = events.stream()
                .filter(e -> e.getAvgPromptInterval() != null)
                .mapToDouble(SessionEvent::getAvgPromptInterval)
                .average()
                .orElse(0.0);

        int decisionBoundaryCount = (int) events.stream()
                .filter(e -> "DECISION_BOUNDARY".equals(e.getEventType()))
                .count();

        // AI 사용 빈도 판단
        String aiUsageFrequency = determineAiUsageFrequency(totalPromptCount, events.size());
        String avgPromptIntervalStr = determinePromptIntervalCategory(avgInterval);

        // 스타일 판단
        StyleInfo styleInfo = determineStyle(totalPromptCount, avgInterval, decisionBoundaryCount, events);

        // 상대적 스타일 비율
        Map<String, Double> relativeStyles = calculateRelativeStyles(styleInfo.type);
        String relativeStylesJson = serializeToJson(relativeStyles);

        // 절약 시간 추정 (간단한 휴리스틱)
        int savedMinutes = Math.max(0, totalPromptCount * 2);
        String tradeoff = determineTradeoff(styleInfo.type);

        return new AnalysisResult(
                styleInfo.type,
                styleInfo.description,
                decisionBoundaryCount,
                aiUsageFrequency,
                avgPromptIntervalStr,
                savedMinutes,
                tradeoff,
                relativeStylesJson
        );
    }

    private String determineAiUsageFrequency(int promptCount, int eventCount) {
        if (promptCount > 50 || eventCount > 20) return "high";
        if (promptCount > 20 || eventCount > 10) return "medium";
        return "low";
    }

    private String determinePromptIntervalCategory(double avgInterval) {
        if (avgInterval < 5) return "short";
        if (avgInterval < 30) return "medium";
        return "long";
    }

    private StyleInfo determineStyle(int promptCount, double avgInterval, int decisions, List<SessionEvent> events) {
        // 간단한 스타일 분류 로직
        if (promptCount > 50 && avgInterval < 5) {
            return new StyleInfo("AI-Driven Executor", "AI에 크게 의존하며 빠른 결정을 내리는 스타일입니다.");
        }
        if (decisions > 5 && avgInterval > 20) {
            return new StyleInfo("AI-Assisted Thinker", "AI를 참고하되 신중하게 판단하는 스타일입니다.");
        }
        if (promptCount < 20 && decisions < 3) {
            return new StyleInfo("AI Checker", "AI를 검증 도구로 활용하는 스타일입니다.");
        }
        return new StyleInfo("Balanced Collaborator", "AI와 균형 있게 협업하는 스타일입니다.");
    }

    private Map<String, Double> calculateRelativeStyles(String primaryStyle) {
        Map<String, Double> styles = new HashMap<>();
        styles.put("AI-Driven Executor", 0.1);
        styles.put("AI-Assisted Thinker", 0.2);
        styles.put("AI Checker", 0.2);
        styles.put("Balanced Collaborator", 0.2);

        // 주요 스타일에 가중치
        styles.put(primaryStyle, 0.5);

        // 정규화
        double sum = styles.values().stream().mapToDouble(Double::doubleValue).sum();
        styles.replaceAll((k, v) -> Math.round(v / sum * 100) / 100.0);

        return styles;
    }

    private String determineTradeoff(String style) {
        return switch (style) {
            case "AI-Driven Executor" -> "판단 근거 축적 감소";
            case "AI-Assisted Thinker" -> "시간 소요 증가";
            case "AI Checker" -> "AI 활용도 제한";
            default -> "균형 잡힌 접근";
        };
    }

    private String serializeToJson(Map<String, Double> map) {
        try {
            return objectMapper.writeValueAsString(map);
        } catch (Exception e) {
            log.error("Failed to serialize relative styles", e);
            return "{}";
        }
    }

    private record AnalysisResult(
            String style,
            String styleDescription,
            int decisionCount,
            String aiUsageFrequency,
            String avgPromptInterval,
            int savedTimeMinutes,
            String tradeoff,
            String relativeStylesJson
    ) {}

    private record StyleInfo(String type, String description) {}
}
