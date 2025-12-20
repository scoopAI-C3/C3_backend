package com.example.c3.domain.session.service;

import com.example.c3.domain.session.dto.*;
import com.example.c3.domain.session.entity.Session;
import com.example.c3.domain.session.entity.SessionEvent;
import com.example.c3.domain.session.entity.SessionStatus;
import com.example.c3.domain.session.repository.SessionRepository;
import com.example.c3.global.code.status.ErrorStatus;
import com.example.c3.global.exception.GeneralException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class SessionService {

    private final SessionRepository sessionRepository;
    private final SpoonAIService spoonAIService;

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

        // Agent 상태 판단
        String agentState = determineAgentState(eventDto);

        log.info("Observed event for session {}: type={}, agentState={}",
                sessionId, eventDto.getType(), agentState);

        return ObserveResponseDto.of(sessionId, agentState);
    }

    @Transactional
    public AnalyzeResponseDto analyze(AnalyzeRequestDto request) {
        String sessionId = request.getSessionId();

        Session session = sessionRepository.findBySessionIdWithEvents(sessionId)
                .orElseThrow(() -> new GeneralException(ErrorStatus.SESSION_NOT_FOUND));

        List<SessionEvent> events = session.getEvents();

        // Spoon AI를 통한 분석 수행
        SpoonAIService.AnalysisResult result = spoonAIService.analyzeSession(session, events);

        // Decision boundary 카운트
        int decisionCount = (int) events.stream()
                .filter(e -> "DECISION_BOUNDARY".equals(e.getEventType()))
                .count();

        // 결과 저장
        session.updateAnalysisResult(
                result.style(),
                result.styleDescription(),
                decisionCount,
                result.aiUsageFrequency(),
                result.avgPromptInterval(),
                result.savedTimeMinutes(),
                result.tradeoff(),
                result.relativeStylesJson()
        );

        sessionRepository.save(session);

        log.info("Analysis completed for session {}: style={} (via Spoon AI)", sessionId, result.style());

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

    public List<RecentSessionResponseDto> getRecentSessions(String clientIp, int limit) {
        List<Session> sessions = sessionRepository.findRecentAnalyzedByClientIp(clientIp);
        return sessions.stream()
                .limit(limit)
                .map(RecentSessionResponseDto::from)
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

    private String determineAgentState(ObserveRequestDto.EventDto eventDto) {
        // 개입 판단 로직
        if (eventDto.getRefinementLoop() != null && eventDto.getRefinementLoop() >= 5) {
            return "INTERVENTION";
        }

        if (eventDto.getAvgPromptInterval() != null && eventDto.getAvgPromptInterval() < 1.0) {
            return "INTERVENTION";
        }

        return "NORMAL";
    }
}
