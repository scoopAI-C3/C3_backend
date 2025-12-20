package com.example.c3.domain.session.service;

import com.example.c3.domain.session.entity.Session;
import com.example.c3.domain.session.entity.SessionEvent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * SpoonOS Python 서비스와 통신하여 AI 협업 스타일 분석 수행
 * Spoon의 통합 프로토콜 레이어를 통해 LLM 호출
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SpoonAIService {

    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;

    @Value("${spoon.service.url:http://localhost:8000}")
    private String spoonServiceUrl;

    /**
     * SpoonOS Python 서비스를 통해 세션 분석 수행
     */
    public AnalysisResult analyzeSession(Session session, List<SessionEvent> events) {
        try {
            return callSpoonService(session.getSessionId(), events);
        } catch (Exception e) {
            log.error("SpoonOS service call failed, using fallback: {}", e.getMessage());
            return fallbackAnalysis(events);
        }
    }

    /**
     * Python SpoonOS 서비스 호출
     */
    private AnalysisResult callSpoonService(String sessionId, List<SessionEvent> events) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Request body 구성
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("sessionId", sessionId);
        requestBody.put("events", events.stream().map(this::eventToMap).collect(Collectors.toList()));

        try {
            String requestJson = objectMapper.writeValueAsString(requestBody);
            HttpEntity<String> entity = new HttpEntity<>(requestJson, headers);

            log.info("Calling SpoonOS service: {}/analyze/graph", spoonServiceUrl);

            ResponseEntity<String> response = restTemplate.exchange(
                    spoonServiceUrl + "/analyze/graph",
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode json = objectMapper.readTree(response.getBody());

                String relativeStylesJson = objectMapper.writeValueAsString(
                        objectMapper.convertValue(json.path("relativeStyles"), Map.class)
                );

                String strengthsJson = objectMapper.writeValueAsString(
                        objectMapper.convertValue(json.path("strengths"), List.class)
                );

                String cautionsJson = objectMapper.writeValueAsString(
                        objectMapper.convertValue(json.path("cautions"), List.class)
                );

                return new AnalysisResult(
                        json.path("style").asText("Balanced Collaborator"),
                        json.path("styleDescription").asText("AI와 균형 있게 협업하는 스타일입니다."),
                        json.path("aiUsageFrequency").asText("medium"),
                        json.path("avgPromptInterval").asText("medium"),
                        json.path("savedTimeMinutes").asInt(30),
                        json.path("tradeoff").asText("균형 잡힌 접근"),
                        strengthsJson,
                        cautionsJson,
                        json.path("refinementRate").asText("medium"),
                        json.path("decisionEventFrequency").asText("medium"),
                        relativeStylesJson
                );
            }

            throw new RuntimeException("Empty response from SpoonOS service");

        } catch (Exception e) {
            log.error("SpoonOS service error: {}", e.getMessage());
            throw new RuntimeException("SpoonOS service call failed", e);
        }
    }

    private Map<String, Object> eventToMap(SessionEvent event) {
        Map<String, Object> map = new HashMap<>();
        map.put("eventType", event.getEventType());
        map.put("promptCount", event.getPromptCount());
        map.put("avgPromptInterval", event.getAvgPromptInterval());
        map.put("avgPromptLength", event.getAvgPromptLength());
        map.put("refinementLoop", event.getRefinementLoop());
        return map;
    }

    /**
     * SpoonOS 서비스 불가 시 규칙 기반 분석으로 폴백
     * 실제 이벤트 데이터를 분석하여 결과 생성
     */
    private AnalysisResult fallbackAnalysis(List<SessionEvent> events) {
        if (events == null || events.isEmpty()) {
            return new AnalysisResult(
                    "Balanced Collaborator",
                    "AI와 균형 있게 협업하는 스타일입니다.",
                    "medium",
                    "medium",
                    30,
                    "균형 잡힌 접근",
                    "[\"균형 잡힌 협업\",\"상황별 유연한 대응\"]",
                    "[\"극단적 시간 압박\",\"매우 단순한 작업\"]",
                    "medium",
                    "medium",
                    "{\"AI-Driven Executor\":0.25,\"AI-Assisted Thinker\":0.25,\"AI Checker\":0.25,\"Balanced Collaborator\":0.25}"
            );
        }

        // 실제 이벤트 데이터 기반 분석
        int totalPrompts = events.stream()
                .filter(e -> e.getPromptCount() != null)
                .mapToInt(SessionEvent::getPromptCount)
                .sum();

        double avgInterval = events.stream()
                .filter(e -> e.getAvgPromptInterval() != null)
                .mapToDouble(SessionEvent::getAvgPromptInterval)
                .average()
                .orElse(10.0);

        int decisionCount = (int) events.stream()
                .filter(e -> "DECISION_BOUNDARY".equals(e.getEventType()) ||
                        "INTERACTION_SUMMARY".equals(e.getEventType()))
                .count();

        int refinementLoops = events.stream()
                .filter(e -> e.getRefinementLoop() != null)
                .mapToInt(SessionEvent::getRefinementLoop)
                .sum();

        String style;
        String description;
        String tradeoff;
        List<String> strengths;
        List<String> cautions;
        Map<String, Double> relativeStyles = new HashMap<>();

        // 이벤트 패턴 기반 스타일 결정
        if (totalPrompts > 50 && avgInterval < 5) {
            style = "AI-Driven Executor";
            description = "AI에 크게 의존하며 빠른 결정을 내리는 스타일입니다.";
            tradeoff = "판단 근거 축적 감소";
            strengths = List.of("해커톤 / 프로토타이핑", "빠른 아이디어 검증");
            cautions = List.of("중요한 의사결정", "장기 전략 수립");
            relativeStyles.put("AI-Driven Executor", 0.6);
            relativeStyles.put("AI-Assisted Thinker", 0.15);
            relativeStyles.put("AI Checker", 0.1);
            relativeStyles.put("Balanced Collaborator", 0.15);
        } else if (decisionCount > 5 && avgInterval > 20) {
            style = "AI-Assisted Thinker";
            description = "AI를 참고하되 신중하게 판단하는 스타일입니다.";
            tradeoff = "시간 소요 증가";
            strengths = List.of("깊이 있는 분석", "신중한 의사결정");
            cautions = List.of("빠른 결정 필요 시", "단순 반복 작업");
            relativeStyles.put("AI-Driven Executor", 0.1);
            relativeStyles.put("AI-Assisted Thinker", 0.6);
            relativeStyles.put("AI Checker", 0.15);
            relativeStyles.put("Balanced Collaborator", 0.15);
        } else if (totalPrompts < 20 && decisionCount < 3) {
            style = "AI Checker";
            description = "AI를 검증 도구로 활용하는 스타일입니다.";
            tradeoff = "AI 활용도 제한";
            strengths = List.of("정확성 검증", "품질 관리");
            cautions = List.of("창의적 작업", "새로운 아이디어 탐색");
            relativeStyles.put("AI-Driven Executor", 0.1);
            relativeStyles.put("AI-Assisted Thinker", 0.15);
            relativeStyles.put("AI Checker", 0.6);
            relativeStyles.put("Balanced Collaborator", 0.15);
        } else {
            style = "Balanced Collaborator";
            description = "AI와 균형 있게 협업하는 스타일입니다.";
            tradeoff = "균형 잡힌 접근";
            strengths = List.of("균형 잡힌 협업", "상황별 유연한 대응");
            cautions = List.of("극단적 시간 압박", "매우 단순한 작업");
            relativeStyles.put("AI-Driven Executor", 0.2);
            relativeStyles.put("AI-Assisted Thinker", 0.25);
            relativeStyles.put("AI Checker", 0.2);
            relativeStyles.put("Balanced Collaborator", 0.35);
        }

        // 이벤트 데이터 기반 메트릭 계산
        String aiUsageFrequency = totalPrompts > 50 ? "high" : (totalPrompts > 20 ? "medium" : "low");
        String intervalCategory = avgInterval < 5 ? "short" : (avgInterval < 30 ? "medium" : "long");
        int savedMinutes = Math.max(10, totalPrompts * 2);

        // refinementRate 계산
        double refinementRatio = totalPrompts > 0 ? (double) refinementLoops / totalPrompts : 0;
        String refinementRate = refinementRatio >= 0.3 ? "high" : (refinementRatio >= 0.1 ? "medium" : "low");

        // decisionEventFrequency 계산
        double decisionRatio = totalPrompts > 0 ? (double) decisionCount / totalPrompts : 0;
        String decisionEventFrequency = decisionRatio >= 0.3 ? "high" : (decisionRatio >= 0.1 ? "medium" : "low");

        String relativeStylesJson;
        String strengthsJson;
        String cautionsJson;
        try {
            relativeStylesJson = objectMapper.writeValueAsString(relativeStyles);
            strengthsJson = objectMapper.writeValueAsString(strengths);
            cautionsJson = objectMapper.writeValueAsString(cautions);
        } catch (Exception e) {
            log.error("JSON serialization failed: {}", e.getMessage());
            relativeStylesJson = "{}";
            strengthsJson = "[]";
            cautionsJson = "[]";
        }

        log.info("Fallback analysis result: style={}, relativeStyles={}, strengths={}, cautions={}",
                style, relativeStylesJson, strengthsJson, cautionsJson);

        return new AnalysisResult(style, description, aiUsageFrequency, intervalCategory, savedMinutes, tradeoff,
                strengthsJson, cautionsJson, refinementRate, decisionEventFrequency, relativeStylesJson);
    }

    public record AnalysisResult(
            String style,
            String styleDescription,
            String aiUsageFrequency,
            String avgPromptInterval,
            int savedTimeMinutes,
            String tradeoff,
            String strengthsJson,
            String cautionsJson,
            String refinementRate,
            String decisionEventFrequency,
            String relativeStylesJson
    ) {}
}
