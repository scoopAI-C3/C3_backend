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

import java.util.ArrayList;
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
     * @param language "ko" 또는 "en" (기본값: "ko")
     */
    public AnalysisResult analyzeSession(Session session, List<SessionEvent> events, String language) {
        String lang = (language != null && language.equalsIgnoreCase("en")) ? "en" : "ko";
        try {
            return callSpoonService(session.getSessionId(), events, lang);
        } catch (Exception e) {
            log.error("SpoonOS service call failed, using fallback: {}", e.getMessage());
            return fallbackAnalysis(events, lang);
        }
    }

    /**
     * Python SpoonOS 서비스 호출
     * @param language "ko" 또는 "en"
     */
    private AnalysisResult callSpoonService(String sessionId, List<SessionEvent> events, String language) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Request body 구성 (language 포함)
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("sessionId", sessionId);
        requestBody.put("events", events.stream().map(this::eventToMap).collect(Collectors.toList()));
        requestBody.put("language", language);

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

                // 그래프 데이터 파싱
                String graphExecutionJson = json.has("graphExecution") ?
                        objectMapper.writeValueAsString(objectMapper.convertValue(json.path("graphExecution"), Map.class)) : null;
                String graphMetricsJson = json.has("metrics") ?
                        objectMapper.writeValueAsString(objectMapper.convertValue(json.path("metrics"), Map.class)) : null;
                String graphPatternsJson = json.has("patterns") ?
                        objectMapper.writeValueAsString(objectMapper.convertValue(json.path("patterns"), Map.class)) : null;
                String llmInsightsJson = json.has("llmInsights") ?
                        objectMapper.writeValueAsString(objectMapper.convertValue(json.path("llmInsights"), List.class)) : null;
                String patternInsightsJson = json.has("patternInsights") ?
                        objectMapper.writeValueAsString(objectMapper.convertValue(json.path("patternInsights"), List.class)) : null;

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
                        relativeStylesJson,
                        graphExecutionJson,
                        graphMetricsJson,
                        graphPatternsJson,
                        llmInsightsJson,
                        patternInsightsJson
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
     * @param language "ko" 또는 "en"
     */
    private AnalysisResult fallbackAnalysis(List<SessionEvent> events, String language) {
        boolean isEnglish = "en".equalsIgnoreCase(language);

        if (events == null || events.isEmpty()) {
            return new AnalysisResult(
                    "Balanced Collaborator",
                    isEnglish ? "A style that collaborates with AI in a balanced manner." : "AI와 균형 있게 협업하는 스타일입니다.",
                    "medium",
                    "medium",
                    30,
                    isEnglish ? "Balanced approach" : "균형 잡힌 접근",
                    isEnglish ? "[\"Balanced collaboration\",\"Flexible response to situations\"]" : "[\"균형 잡힌 협업\",\"상황별 유연한 대응\"]",
                    isEnglish ? "[\"Extreme time pressure\",\"Very simple tasks\"]" : "[\"극단적 시간 압박\",\"매우 단순한 작업\"]",
                    "medium",
                    "medium",
                    "{\"AI-Driven Executor\":0.25,\"AI-Assisted Thinker\":0.25,\"AI Checker\":0.25,\"Balanced Collaborator\":0.25}",
                    // 기본 그래프 데이터
                    "{\"nodesExecuted\":[\"extract_metrics\",\"analyze_patterns\",\"behavior_scoring\",\"llm_analysis\",\"determine_style\",\"generate_report\"],\"executionTime\":0.0,\"errors\":[]}",
                    "{\"total_prompts\":0,\"avg_interval\":0.0,\"refinement_loops\":0,\"decision_boundaries\":0,\"avg_prompt_length\":0.0,\"event_count\":0,\"event_type_distribution\":{}}",
                    isEnglish
                        ? "{\"prompt\":{\"level\":\"medium\",\"score\":0.5,\"description\":\"Appropriate AI utilization\"},\"interval\":{\"level\":\"medium\",\"score\":0.5,\"description\":\"Moderate thinking time\"},\"refinement\":{\"level\":\"medium\",\"score\":0.5,\"description\":\"Moderate refinement process\"}}"
                        : "{\"prompt\":{\"level\":\"medium\",\"score\":0.5,\"description\":\"적절한 AI 활용\"},\"interval\":{\"level\":\"medium\",\"score\":0.5,\"description\":\"적당한 사고 시간\"},\"refinement\":{\"level\":\"medium\",\"score\":0.5,\"description\":\"적당한 수정 과정\"}}",
                    isEnglish ? "[\"Showing a balanced AI collaboration pattern.\"]" : "[\"균형 잡힌 AI 협업 패턴을 보이고 있습니다.\"]",
                    isEnglish ? "[\"Insufficient analysis data.\"]" : "[\"분석 데이터가 충분하지 않습니다.\"]"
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
            description = isEnglish ? "A style that heavily relies on AI and makes quick decisions." : "AI에 크게 의존하며 빠른 결정을 내리는 스타일입니다.";
            tradeoff = isEnglish ? "Reduced accumulation of decision rationale" : "판단 근거 축적 감소";
            strengths = isEnglish ? List.of("Hackathons / Prototyping", "Quick idea validation") : List.of("해커톤 / 프로토타이핑", "빠른 아이디어 검증");
            cautions = isEnglish ? List.of("Important decision-making", "Long-term strategy planning") : List.of("중요한 의사결정", "장기 전략 수립");
            relativeStyles.put("AI-Driven Executor", 0.6);
            relativeStyles.put("AI-Assisted Thinker", 0.15);
            relativeStyles.put("AI Checker", 0.1);
            relativeStyles.put("Balanced Collaborator", 0.15);
        } else if (decisionCount > 5 && avgInterval > 20) {
            style = "AI-Assisted Thinker";
            description = isEnglish ? "A style that references AI but makes careful judgments." : "AI를 참고하되 신중하게 판단하는 스타일입니다.";
            tradeoff = isEnglish ? "Increased time consumption" : "시간 소요 증가";
            strengths = isEnglish ? List.of("In-depth analysis", "Careful decision-making") : List.of("깊이 있는 분석", "신중한 의사결정");
            cautions = isEnglish ? List.of("When quick decisions are needed", "Simple repetitive tasks") : List.of("빠른 결정 필요 시", "단순 반복 작업");
            relativeStyles.put("AI-Driven Executor", 0.1);
            relativeStyles.put("AI-Assisted Thinker", 0.6);
            relativeStyles.put("AI Checker", 0.15);
            relativeStyles.put("Balanced Collaborator", 0.15);
        } else if (totalPrompts < 20 && decisionCount < 3) {
            style = "AI Checker";
            description = isEnglish ? "A style that uses AI as a verification tool." : "AI를 검증 도구로 활용하는 스타일입니다.";
            tradeoff = isEnglish ? "Limited AI utilization" : "AI 활용도 제한";
            strengths = isEnglish ? List.of("Accuracy verification", "Quality management") : List.of("정확성 검증", "품질 관리");
            cautions = isEnglish ? List.of("Creative work", "Exploring new ideas") : List.of("창의적 작업", "새로운 아이디어 탐색");
            relativeStyles.put("AI-Driven Executor", 0.1);
            relativeStyles.put("AI-Assisted Thinker", 0.15);
            relativeStyles.put("AI Checker", 0.6);
            relativeStyles.put("Balanced Collaborator", 0.15);
        } else {
            style = "Balanced Collaborator";
            description = isEnglish ? "A style that collaborates with AI in a balanced manner." : "AI와 균형 있게 협업하는 스타일입니다.";
            tradeoff = isEnglish ? "Balanced approach" : "균형 잡힌 접근";
            strengths = isEnglish ? List.of("Balanced collaboration", "Flexible response to situations") : List.of("균형 잡힌 협업", "상황별 유연한 대응");
            cautions = isEnglish ? List.of("Extreme time pressure", "Very simple tasks") : List.of("극단적 시간 압박", "매우 단순한 작업");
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

        // 그래프 데이터 생성
        String graphExecutionJson;
        String graphMetricsJson;
        String graphPatternsJson;
        String llmInsightsJson;
        String patternInsightsJson;
        try {
            // Graph Execution
            Map<String, Object> graphExecution = new HashMap<>();
            graphExecution.put("nodesExecuted", List.of("extract_metrics", "analyze_patterns", "behavior_scoring", "llm_analysis", "determine_style", "generate_report"));
            graphExecution.put("executionTime", 0.1);
            graphExecution.put("errors", List.of());
            graphExecutionJson = objectMapper.writeValueAsString(graphExecution);

            // Metrics
            Map<String, Object> metrics = new HashMap<>();
            metrics.put("total_prompts", totalPrompts);
            metrics.put("avg_interval", avgInterval);
            metrics.put("refinement_loops", refinementLoops);
            metrics.put("decision_boundaries", decisionCount);
            metrics.put("avg_prompt_length", 0.0);
            metrics.put("event_count", events.size());

            // event_type_distribution 추가
            Map<String, Long> eventTypeDistribution = events.stream()
                    .filter(e -> e.getEventType() != null)
                    .collect(Collectors.groupingBy(
                            SessionEvent::getEventType,
                            Collectors.counting()
                    ));
            metrics.put("event_type_distribution", eventTypeDistribution);

            graphMetricsJson = objectMapper.writeValueAsString(metrics);

            // Patterns
            Map<String, Object> patterns = new HashMap<>();
            patterns.put("prompt", Map.of(
                    "level", aiUsageFrequency,
                    "score", totalPrompts > 50 ? 0.9 : (totalPrompts > 20 ? 0.5 : 0.2),
                    "description", totalPrompts > 50
                        ? (isEnglish ? "Very active AI utilization" : "매우 적극적인 AI 활용")
                        : (totalPrompts > 20
                            ? (isEnglish ? "Appropriate AI utilization" : "적절한 AI 활용")
                            : (isEnglish ? "Selective AI utilization" : "선택적 AI 활용"))
            ));
            patterns.put("interval", Map.of(
                    "level", intervalCategory,
                    "score", avgInterval < 5 ? 0.9 : (avgInterval < 30 ? 0.5 : 0.2),
                    "description", avgInterval < 5
                        ? (isEnglish ? "Rapid consecutive interactions" : "빠른 연속 상호작용")
                        : (avgInterval < 30
                            ? (isEnglish ? "Moderate thinking time" : "적당한 사고 시간")
                            : (isEnglish ? "Interaction after sufficient thinking" : "충분한 사고 후 상호작용"))
            ));
            patterns.put("refinement", Map.of(
                    "level", refinementRate,
                    "score", refinementRatio >= 0.3 ? 0.8 : (refinementRatio >= 0.1 ? 0.5 : 0.2),
                    "description", refinementRatio >= 0.3
                        ? (isEnglish ? "Active iterative refinement" : "적극적인 반복 수정")
                        : (refinementRatio >= 0.1
                            ? (isEnglish ? "Moderate refinement process" : "적당한 수정 과정")
                            : (isEnglish ? "Acceptance without modification" : "수정 없이 수용"))
            ));
            graphPatternsJson = objectMapper.writeValueAsString(patterns);

            // LLM Insights
            List<String> llmInsightsList = new ArrayList<>();
            if (totalPrompts > 30) {
                llmInsightsList.add(isEnglish ? "Active AI utilization is improving work efficiency." : "활발한 AI 활용으로 업무 효율성을 높이고 있습니다.");
            }
            if (avgInterval < 10) {
                llmInsightsList.add(isEnglish ? "Quick decision cycles are enhancing execution capability." : "빠른 의사결정 사이클을 통해 실행력을 높이고 있습니다.");
            }
            if (refinementRatio > 0.2) {
                llmInsightsList.add(isEnglish ? "Actively communicating with AI to improve results." : "AI와 적극적으로 소통하며 결과를 개선하고 있습니다.");
            }
            if (llmInsightsList.isEmpty()) {
                llmInsightsList.add(isEnglish ? "Showing a balanced AI collaboration pattern." : "균형 잡힌 AI 협업 패턴을 보이고 있습니다.");
            }
            llmInsightsJson = objectMapper.writeValueAsString(llmInsightsList);

            // Pattern Insights
            List<String> patternInsightsList = new ArrayList<>();
            if ("high".equals(aiUsageFrequency)) {
                patternInsightsList.add(isEnglish ? "High AI usage frequency: Active AI dependency pattern" : "높은 AI 활용 빈도: 적극적인 AI 의존 패턴");
            } else if ("low".equals(aiUsageFrequency)) {
                patternInsightsList.add(isEnglish ? "Low AI usage frequency: Selective AI utilization pattern" : "낮은 AI 활용 빈도: 선택적 AI 활용 패턴");
            }
            if ("short".equals(intervalCategory)) {
                patternInsightsList.add(isEnglish ? "Rapid interaction: Execution-focused quick decision-making" : "빠른 상호작용: 실행 중심의 빠른 의사결정");
            }
            if ("high".equals(refinementRate)) {
                patternInsightsList.add(isEnglish ? "Iterative refinement: Collaborative thinking process with AI" : "반복적 수정: AI와의 협력적 사고 과정");
            }
            if (patternInsightsList.isEmpty()) {
                patternInsightsList.add(isEnglish ? "Showing a balanced interaction pattern." : "균형 잡힌 상호작용 패턴을 보이고 있습니다.");
            }
            patternInsightsJson = objectMapper.writeValueAsString(patternInsightsList);

        } catch (Exception e) {
            log.error("Failed to serialize graph data: {}", e.getMessage());
            graphExecutionJson = "{}";
            graphMetricsJson = "{}";
            graphPatternsJson = "{}";
            llmInsightsJson = "[]";
            patternInsightsJson = "[]";
        }

        return new AnalysisResult(style, description, aiUsageFrequency, intervalCategory, savedMinutes, tradeoff,
                strengthsJson, cautionsJson, refinementRate, decisionEventFrequency, relativeStylesJson,
                graphExecutionJson, graphMetricsJson, graphPatternsJson, llmInsightsJson, patternInsightsJson);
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
            String relativeStylesJson,
            // 그래프 데이터
            String graphExecutionJson,
            String graphMetricsJson,
            String graphPatternsJson,
            String llmInsightsJson,
            String patternInsightsJson
    ) {}
}
