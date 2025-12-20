package com.example.c3.domain.session.dto;

import com.example.c3.domain.session.entity.Session;
import com.example.c3.domain.session.entity.SessionEvent;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResultResponseDto {

    private String sessionId;
    private PrimaryStyleDto primaryStyle;
    private DataSummaryDto dataSummary;
    private List<String> strengths;
    private List<String> cautions;
    private DailyTimelineDto dailyTimeline;
    private Map<String, Double> roleDistribution;
    private Map<String, Double> relativeStyles;
    private Map<String, Double> aiToolUsage;

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PrimaryStyleDto {
        private String typeCode;
        private String displayName;
        private String description;
    }

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DataSummaryDto {
        private String aiUsageFrequency;
        private String avgPromptInterval;
        private String refinementRate;
        private String decisionEventFrequency;
    }

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DailyTimelineDto {
        private Integer decisionCount;
        private List<TimelineEventDto> events;
    }

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TimelineEventDto {
        private String start;
        private String end;
        private String label;
    }

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");

    public static ResultResponseDto from(Session session) {
        List<SessionEvent> events = session.getEvents();

        // Timeline events 추출
        List<TimelineEventDto> timelineEvents = events.stream()
                .filter(e -> "DECISION_BOUNDARY".equals(e.getEventType()) ||
                        "INTERACTION_SUMMARY".equals(e.getEventType()) ||
                        "RAPID_INTERACTION".equals(e.getEventType()))
                .map(e -> TimelineEventDto.builder()
                        .start(e.getRecordedAt() != null ? e.getRecordedAt().format(TIME_FORMATTER) : "")
                        .end(e.getRecordedAt() != null ? e.getRecordedAt().plusMinutes(5).format(TIME_FORMATTER) : "")
                        .label(generateEventLabel(e))
                        .build())
                .collect(Collectors.toList());

        int decisionCount = session.getDecisionCount() != null ? session.getDecisionCount() : timelineEvents.size();

        // relative styles 파싱 (AI 분석 결과)
        Map<String, Double> relativeStylesMap = parseJsonToMap(session.getRelativeStyles());

        // Role distribution 계산 (이벤트 데이터 기반)
        Map<String, Double> roleDistributionMap = calculateRoleDistribution(events);

        // AI tool usage 계산 (프론트에서 전송한 domain 기반)
        Map<String, Double> aiToolUsageMap = calculateAiToolUsage(events);

        // AI 분석 결과에서 strengths, cautions 가져오기
        List<String> strengths = parseJsonToList(session.getStrengths());
        List<String> cautions = parseJsonToList(session.getCautions());

        // AI 분석 결과에서 refinementRate, decisionEventFrequency 가져오기
        String refinementRate = session.getRefinementRate() != null ? session.getRefinementRate() : "medium";
        String decisionEventFrequency = session.getDecisionEventFrequency() != null ? session.getDecisionEventFrequency() : "medium";

        return ResultResponseDto.builder()
                .sessionId(session.getSessionId())
                .primaryStyle(PrimaryStyleDto.builder()
                        .typeCode(convertToTypeCode(session.getStyle()))
                        .displayName(session.getStyle())
                        .description(session.getStyleDescription())
                        .build())
                .dataSummary(DataSummaryDto.builder()
                        .aiUsageFrequency(session.getAiUsageFrequency())
                        .avgPromptInterval(session.getAvgPromptInterval())
                        .refinementRate(refinementRate)
                        .decisionEventFrequency(decisionEventFrequency)
                        .build())
                .strengths(strengths)
                .cautions(cautions)
                .dailyTimeline(DailyTimelineDto.builder()
                        .decisionCount(decisionCount)
                        .events(timelineEvents)
                        .build())
                .roleDistribution(roleDistributionMap)
                .relativeStyles(relativeStylesMap)
                .aiToolUsage(aiToolUsageMap)
                .build();
    }

    private static String convertToTypeCode(String style) {
        if (style == null) return "BALANCED_COLLABORATOR";
        return style.toUpperCase()
                .replace("-", "_")
                .replace(" ", "_");
    }

    private static List<String> getStrengthsForStyle(String style) {
        if (style == null) return List.of("균형 잡힌 협업", "다양한 상황 대응");

        return switch (style) {
            case "AI-Driven Executor" -> List.of("해커톤 / 프로토타이핑", "빠른 아이디어 검증");
            case "AI-Assisted Thinker" -> List.of("깊이 있는 분석", "신중한 의사결정");
            case "AI Checker" -> List.of("정확성 검증", "품질 관리");
            case "Balanced Collaborator" -> List.of("균형 잡힌 협업", "상황별 유연한 대응");
            default -> List.of("AI 활용 최적화", "효율적 협업");
        };
    }

    private static List<String> getCautionsForStyle(String style) {
        if (style == null) return List.of("극단적 상황", "시간 압박");

        return switch (style) {
            case "AI-Driven Executor" -> List.of("중요한 의사결정", "장기 전략 수립");
            case "AI-Assisted Thinker" -> List.of("빠른 결정 필요 시", "단순 반복 작업");
            case "AI Checker" -> List.of("창의적 작업", "새로운 아이디어 탐색");
            case "Balanced Collaborator" -> List.of("극단적 시간 압박", "매우 단순한 작업");
            default -> List.of("주의 필요 상황", "재검토 권장");
        };
    }

    private static String calculateRefinementRate(List<SessionEvent> events) {
        if (events == null || events.isEmpty()) return "medium";

        long refinementCount = events.stream()
                .filter(e -> e.getRefinementLoop() != null && e.getRefinementLoop() >= 1)
                .count();

        double rate = (double) refinementCount / events.size();
        if (rate >= 0.5) return "high";
        if (rate >= 0.2) return "medium";
        return "low";
    }

    private static String calculateDecisionEventFrequency(List<SessionEvent> events) {
        if (events == null || events.isEmpty()) return "medium";

        long decisionCount = events.stream()
                .filter(e -> "DECISION_BOUNDARY".equals(e.getEventType()) ||
                        "INTERACTION_SUMMARY".equals(e.getEventType()))
                .count();

        double rate = (double) decisionCount / events.size();
        if (rate >= 0.5) return "high";
        if (rate >= 0.2) return "medium";
        return "low";
    }

    private static String generateEventLabel(SessionEvent event) {
        Integer promptCount = event.getPromptCount();
        Double avgInterval = event.getAvgPromptInterval();
        Integer refinementLoop = event.getRefinementLoop();

        if (refinementLoop != null && refinementLoop >= 1) {
            return "수정·재질문 반복 → 사고 보조 중심";
        }
        if (promptCount != null && promptCount >= 3) {
            if (avgInterval != null && avgInterval < 10) {
                return "연속 질문 후 실행 위임";
            }
            return "연속 질문 " + promptCount + "회 → 신중한 판단";
        }
        if ("DECISION_BOUNDARY".equals(event.getEventType())) {
            return "선택 판단 요청";
        }
        return "AI와 상호작용";
    }

    private static Map<String, Double> calculateRoleDistribution(List<SessionEvent> events) {
        if (events == null || events.isEmpty()) {
            Map<String, Double> defaultMap = new LinkedHashMap<>();
            defaultMap.put("information", 0.25);
            defaultMap.put("thinking", 0.25);
            defaultMap.put("execution", 0.25);
            defaultMap.put("decision", 0.20);
            return defaultMap;
        }

        long informationCount = events.stream()
                .filter(e -> e.getPromptCount() != null && e.getPromptCount() <= 2)
                .count();
        long thinkingCount = events.stream()
                .filter(e -> e.getRefinementLoop() != null && e.getRefinementLoop() >= 1)
                .count();
        long executionCount = events.stream()
                .filter(e -> e.getAvgPromptInterval() != null && e.getAvgPromptInterval() < 10)
                .count();
        long decisionCount = events.stream()
                .filter(e -> "DECISION_BOUNDARY".equals(e.getEventType()) ||
                        "INTERACTION_SUMMARY".equals(e.getEventType()))
                .count();

        double totalWeight = informationCount + thinkingCount + executionCount + decisionCount;
        if (totalWeight == 0) totalWeight = 1;

        Map<String, Double> result = new LinkedHashMap<>();
        result.put("information", Math.round(informationCount / totalWeight * 100) / 100.0);
        result.put("thinking", Math.round(thinkingCount / totalWeight * 100) / 100.0);
        result.put("execution", Math.round(executionCount / totalWeight * 100) / 100.0);
        result.put("decision", Math.round(decisionCount / totalWeight * 100) / 100.0);
        return result;
    }

    private static Map<String, Double> calculateAiToolUsage(List<SessionEvent> events) {
        if (events == null || events.isEmpty()) {
            Map<String, Double> defaultMap = new LinkedHashMap<>();
            defaultMap.put("chatgpt", 0.34);
            defaultMap.put("claude", 0.33);
            defaultMap.put("gemini", 0.33);
            return defaultMap;
        }

        Map<String, Long> domainCounts = events.stream()
                .filter(e -> e.getDomain() != null && !e.getDomain().isEmpty())
                .collect(Collectors.groupingBy(
                        e -> normalizeDomain(e.getDomain()),
                        Collectors.counting()
                ));

        if (domainCounts.isEmpty()) {
            Map<String, Double> defaultMap = new LinkedHashMap<>();
            defaultMap.put("chatgpt", 0.34);
            defaultMap.put("claude", 0.33);
            defaultMap.put("gemini", 0.33);
            return defaultMap;
        }

        long total = domainCounts.values().stream().mapToLong(Long::longValue).sum();

        Map<String, Double> result = new LinkedHashMap<>();
        for (Map.Entry<String, Long> entry : domainCounts.entrySet()) {
            result.put(entry.getKey(), Math.round((double) entry.getValue() / total * 100) / 100.0);
        }
        return result;
    }

    private static String normalizeDomain(String domain) {
        if (domain == null) return "unknown";
        String lowerDomain = domain.toLowerCase();

        if (lowerDomain.contains("openai") || lowerDomain.contains("chatgpt")) return "chatgpt";
        if (lowerDomain.contains("claude") || lowerDomain.contains("anthropic")) return "claude";
        if (lowerDomain.contains("gemini") || lowerDomain.contains("google") || lowerDomain.contains("bard")) return "gemini";
        if (lowerDomain.contains("copilot") || lowerDomain.contains("github")) return "copilot";
        if (lowerDomain.contains("perplexity")) return "perplexity";

        String[] parts = lowerDomain.split("\\.");
        if (parts.length >= 2) return parts[parts.length - 2];
        return lowerDomain;
    }

    private static Map<String, Double> parseJsonToMap(String json) {
        if (json == null || json.isEmpty()) return Collections.emptyMap();
        try {
            return OBJECT_MAPPER.readValue(json, new TypeReference<Map<String, Double>>() {});
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }

    private static List<String> parseJsonToList(String json) {
        if (json == null || json.isEmpty()) return Collections.emptyList();
        try {
            return OBJECT_MAPPER.readValue(json, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }
}
