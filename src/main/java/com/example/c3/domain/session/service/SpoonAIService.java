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

@Service
@RequiredArgsConstructor
@Slf4j
public class SpoonAIService {

    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;

    @Value("${spoon.api.url:https://api.spoonai.com/v1}")
    private String spoonApiUrl;

    @Value("${spoon.api.key:}")
    private String spoonApiKey;

    /**
     * Spoon AI를 통해 세션 분석 수행
     * Spoon의 통합 프로토콜 레이어를 통해 LLM을 호출하여 AI 협업 스타일 분석
     */
    public AnalysisResult analyzeSession(Session session, List<SessionEvent> events) {
        try {
            String prompt = buildAnalysisPrompt(session, events);
            String llmResponse = callSpoonLLM(prompt);
            return parseAnalysisResponse(llmResponse);
        } catch (Exception e) {
            log.error("Spoon AI analysis failed, falling back to rule-based analysis", e);
            return fallbackAnalysis(session, events);
        }
    }

    /**
     * Spoon AI LLM 호출
     */
    private String callSpoonLLM(String prompt) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(spoonApiKey);

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", "gpt-4");  // Spoon에서 지원하는 모델
        requestBody.put("messages", List.of(
                Map.of("role", "system", "content", getSystemPrompt()),
                Map.of("role", "user", "content", prompt)
        ));
        requestBody.put("temperature", 0.7);
        requestBody.put("max_tokens", 1000);

        try {
            String requestJson = objectMapper.writeValueAsString(requestBody);
            HttpEntity<String> entity = new HttpEntity<>(requestJson, headers);

            ResponseEntity<String> response = restTemplate.exchange(
                    spoonApiUrl + "/chat/completions",
                    HttpMethod.POST,
                    entity,
                    String.class
            );

            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                JsonNode jsonNode = objectMapper.readTree(response.getBody());
                return jsonNode.path("choices").get(0).path("message").path("content").asText();
            }
        } catch (Exception e) {
            log.error("Spoon LLM call failed: {}", e.getMessage());
            throw new RuntimeException("LLM call failed", e);
        }

        throw new RuntimeException("Empty response from Spoon AI");
    }

    private String getSystemPrompt() {
        return """
            You are an AI collaboration style analyzer. Analyze user's interaction patterns with AI tools and determine their collaboration style.

            Available styles:
            1. AI-Driven Executor: Heavily relies on AI, makes quick decisions with AI suggestions
            2. AI-Assisted Thinker: Uses AI as reference but makes careful judgments
            3. AI Checker: Uses AI primarily for verification
            4. Balanced Collaborator: Collaborates with AI in a balanced manner

            Respond ONLY in JSON format with these fields:
            {
                "style": "style name",
                "styleDescription": "detailed description in Korean",
                "aiUsageFrequency": "high/medium/low",
                "avgPromptInterval": "short/medium/long",
                "savedTimeMinutes": number,
                "tradeoff": "tradeoff description in Korean",
                "relativeStyles": {
                    "AI-Driven Executor": 0.0-1.0,
                    "AI-Assisted Thinker": 0.0-1.0,
                    "AI Checker": 0.0-1.0,
                    "Balanced Collaborator": 0.0-1.0
                }
            }
            """;
    }

    private String buildAnalysisPrompt(Session session, List<SessionEvent> events) {
        StringBuilder sb = new StringBuilder();
        sb.append("Analyze the following AI collaboration session:\n\n");
        sb.append("Session ID: ").append(session.getSessionId()).append("\n");
        sb.append("Total events: ").append(events.size()).append("\n\n");

        int totalPrompts = 0;
        double totalInterval = 0;
        int intervalCount = 0;
        int refinementLoops = 0;

        for (SessionEvent event : events) {
            if (event.getPromptCount() != null) {
                totalPrompts += event.getPromptCount();
            }
            if (event.getAvgPromptInterval() != null) {
                totalInterval += event.getAvgPromptInterval();
                intervalCount++;
            }
            if (event.getRefinementLoop() != null) {
                refinementLoops += event.getRefinementLoop();
            }
        }

        sb.append("Metrics:\n");
        sb.append("- Total prompt count: ").append(totalPrompts).append("\n");
        sb.append("- Average prompt interval: ").append(intervalCount > 0 ? totalInterval / intervalCount : 0).append(" seconds\n");
        sb.append("- Total refinement loops: ").append(refinementLoops).append("\n");
        sb.append("- Decision boundaries detected: ").append(
                events.stream().filter(e -> "DECISION_BOUNDARY".equals(e.getEventType())).count()
        ).append("\n");

        sb.append("\nPlease analyze this session and provide the collaboration style assessment.");

        return sb.toString();
    }

    private AnalysisResult parseAnalysisResponse(String response) {
        try {
            // JSON 부분만 추출
            int jsonStart = response.indexOf("{");
            int jsonEnd = response.lastIndexOf("}") + 1;
            if (jsonStart >= 0 && jsonEnd > jsonStart) {
                String jsonStr = response.substring(jsonStart, jsonEnd);
                JsonNode json = objectMapper.readTree(jsonStr);

                Map<String, Double> relativeStyles = new HashMap<>();
                JsonNode stylesNode = json.path("relativeStyles");
                if (!stylesNode.isMissingNode()) {
                    stylesNode.fields().forEachRemaining(entry ->
                            relativeStyles.put(entry.getKey(), entry.getValue().asDouble())
                    );
                }

                return new AnalysisResult(
                        json.path("style").asText("Balanced Collaborator"),
                        json.path("styleDescription").asText("AI와 균형 있게 협업하는 스타일입니다."),
                        json.path("aiUsageFrequency").asText("medium"),
                        json.path("avgPromptInterval").asText("medium"),
                        json.path("savedTimeMinutes").asInt(30),
                        json.path("tradeoff").asText("균형 잡힌 접근"),
                        objectMapper.writeValueAsString(relativeStyles)
                );
            }
        } catch (Exception e) {
            log.error("Failed to parse LLM response: {}", e.getMessage());
        }

        return fallbackAnalysis(null, null);
    }

    /**
     * LLM 호출 실패 시 규칙 기반 분석으로 폴백
     */
    private AnalysisResult fallbackAnalysis(Session session, List<SessionEvent> events) {
        if (events == null || events.isEmpty()) {
            return new AnalysisResult(
                    "Balanced Collaborator",
                    "AI와 균형 있게 협업하는 스타일입니다.",
                    "medium",
                    "medium",
                    30,
                    "균형 잡힌 접근",
                    "{\"AI-Driven Executor\":0.25,\"AI-Assisted Thinker\":0.25,\"AI Checker\":0.25,\"Balanced Collaborator\":0.25}"
            );
        }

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
                .filter(e -> "DECISION_BOUNDARY".equals(e.getEventType()))
                .count();

        String style;
        String description;
        String tradeoff;
        Map<String, Double> relativeStyles = new HashMap<>();

        if (totalPrompts > 50 && avgInterval < 5) {
            style = "AI-Driven Executor";
            description = "AI에 크게 의존하며 빠른 결정을 내리는 스타일입니다.";
            tradeoff = "판단 근거 축적 감소";
            relativeStyles.put("AI-Driven Executor", 0.6);
            relativeStyles.put("AI-Assisted Thinker", 0.15);
            relativeStyles.put("AI Checker", 0.1);
            relativeStyles.put("Balanced Collaborator", 0.15);
        } else if (decisionCount > 5 && avgInterval > 20) {
            style = "AI-Assisted Thinker";
            description = "AI를 참고하되 신중하게 판단하는 스타일입니다.";
            tradeoff = "시간 소요 증가";
            relativeStyles.put("AI-Driven Executor", 0.1);
            relativeStyles.put("AI-Assisted Thinker", 0.6);
            relativeStyles.put("AI Checker", 0.15);
            relativeStyles.put("Balanced Collaborator", 0.15);
        } else if (totalPrompts < 20 && decisionCount < 3) {
            style = "AI Checker";
            description = "AI를 검증 도구로 활용하는 스타일입니다.";
            tradeoff = "AI 활용도 제한";
            relativeStyles.put("AI-Driven Executor", 0.1);
            relativeStyles.put("AI-Assisted Thinker", 0.15);
            relativeStyles.put("AI Checker", 0.6);
            relativeStyles.put("Balanced Collaborator", 0.15);
        } else {
            style = "Balanced Collaborator";
            description = "AI와 균형 있게 협업하는 스타일입니다.";
            tradeoff = "균형 잡힌 접근";
            relativeStyles.put("AI-Driven Executor", 0.2);
            relativeStyles.put("AI-Assisted Thinker", 0.25);
            relativeStyles.put("AI Checker", 0.2);
            relativeStyles.put("Balanced Collaborator", 0.35);
        }

        String aiUsageFrequency = totalPrompts > 50 ? "high" : (totalPrompts > 20 ? "medium" : "low");
        String intervalCategory = avgInterval < 5 ? "short" : (avgInterval < 30 ? "medium" : "long");
        int savedMinutes = Math.max(10, totalPrompts * 2);

        String relativeStylesJson;
        try {
            relativeStylesJson = objectMapper.writeValueAsString(relativeStyles);
        } catch (Exception e) {
            relativeStylesJson = "{}";
        }

        return new AnalysisResult(style, description, aiUsageFrequency, intervalCategory, savedMinutes, tradeoff, relativeStylesJson);
    }

    public record AnalysisResult(
            String style,
            String styleDescription,
            String aiUsageFrequency,
            String avgPromptInterval,
            int savedTimeMinutes,
            String tradeoff,
            String relativeStylesJson
    ) {}
}
