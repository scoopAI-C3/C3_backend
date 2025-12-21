package com.example.c3.domain.session.dto;

import com.example.c3.domain.session.entity.Session;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * 그래프 분석 결과 응답 DTO
 * ResultResponseDto와 유사한 구조 + 파이썬 SpoonOS 서비스의 Graph 실행 정보 포함
 */
@Slf4j
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GraphResponseDto {

    private String sessionId;

    // ResultResponseDto와 동일한 필드들
    private PrimaryStyleDto primaryStyle;
    private DataSummaryDto dataSummary;
    private List<String> strengths;
    private List<String> cautions;

    // null로 반환되는 필드들 (분석 데이터 없음)
    private Object dailyTimeline;
    private Object roleDistribution;
    private Object relativeStyles;
    private Object aiToolUsage;

    // 그래프 전용 필드들
    private GraphExecutionDto graphExecution;
    private MetricsDto metrics;
    private PatternsDto patterns;
    private List<String> llmInsights;
    private List<String> patternInsights;

    /**
     * 스타일 정보
     */
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PrimaryStyleDto {
        private String typeCode;
        private String displayName;
        private String description;
    }

    /**
     * 데이터 요약
     */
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

    /**
     * 그래프 실행 정보
     */
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class GraphExecutionDto {
        private List<String> nodesExecuted;
        private Double executionTime;
        private List<String> errors;
    }

    /**
     * 메트릭 정보
     */
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class MetricsDto {
        private Integer totalPrompts;
        private Double avgInterval;
        private Integer refinementLoops;
        private Integer decisionBoundaries;
        private Double avgPromptLength;
        private Integer eventCount;
        private Map<String, Integer> eventTypeDistribution;
    }

    /**
     * 패턴 분석 정보
     */
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PatternsDto {
        private PatternDetailDto prompt;
        private PatternDetailDto interval;
        private PatternDetailDto refinement;
    }

    /**
     * 개별 패턴 상세 정보
     */
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PatternDetailDto {
        private String level;
        private Double score;
        private String description;
    }

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    public static GraphResponseDto from(Session session, Map<String, String> styleContentMap, String language) {
        boolean isEnglish = "en".equalsIgnoreCase(language);

        // 스타일 설명 - styleContentMap에서 가져오거나 번역
        String styleDescription = styleContentMap.getOrDefault("styleDetail",
                isEnglish ? translateStyleDescription(session.getStyleDescription()) : session.getStyleDescription());

        // strengths, cautions - styleContentMap에서 가져오거나 DB 값 번역
        List<String> strengths = getTranslatedList(styleContentMap, "strengths", session.getStrengths(), isEnglish);
        List<String> cautions = getTranslatedList(styleContentMap, "cautions", session.getCautions(), isEnglish);

        return GraphResponseDto.builder()
                .sessionId(session.getSessionId())
                // ResultResponseDto와 동일한 필드들
                .primaryStyle(PrimaryStyleDto.builder()
                        .typeCode(convertToTypeCode(session.getStyle()))
                        .displayName(session.getStyle())
                        .description(styleDescription)
                        .build())
                .dataSummary(DataSummaryDto.builder()
                        .aiUsageFrequency(session.getAiUsageFrequency())
                        .avgPromptInterval(session.getAvgPromptInterval())
                        .refinementRate(session.getRefinementRate() != null ? session.getRefinementRate() : "medium")
                        .decisionEventFrequency(session.getDecisionEventFrequency() != null ? session.getDecisionEventFrequency() : "medium")
                        .build())
                .strengths(strengths)
                .cautions(cautions)
                // null로 반환되는 필드들
                .dailyTimeline(null)
                .roleDistribution(null)
                .relativeStyles(null)
                .aiToolUsage(null)
                // 그래프 전용 필드들
                .graphExecution(parseGraphExecution(session.getGraphExecution()))
                .metrics(parseMetrics(session.getGraphMetrics()))
                .patterns(parsePatterns(session.getGraphPatterns(), isEnglish))
                .llmInsights(translateList(parseJsonToList(session.getLlmInsights()), isEnglish))
                .patternInsights(translateList(parseJsonToList(session.getPatternInsights()), isEnglish))
                .build();
    }

    /**
     * styleContentMap에서 리스트를 가져오거나 DB 값을 번역
     */
    private static List<String> getTranslatedList(Map<String, String> styleContentMap, String key, String jsonValue, boolean isEnglish) {
        // styleContentMap에 해당 키가 있으면 파싱해서 사용
        if (styleContentMap.containsKey(key)) {
            return parseJsonToList(styleContentMap.get(key));
        }
        // 없으면 DB 값을 번역
        List<String> list = parseJsonToList(jsonValue);
        return isEnglish ? translateList(list, true) : list;
    }

    /**
     * 리스트 항목들을 번역
     */
    private static List<String> translateList(List<String> list, boolean isEnglish) {
        if (!isEnglish || list == null || list.isEmpty()) {
            return list;
        }
        return list.stream()
                .map(GraphResponseDto::translateToEnglish)
                .collect(java.util.stream.Collectors.toList());
    }

    /**
     * 스타일 설명 번역
     */
    private static String translateStyleDescription(String description) {
        if (description == null) return null;
        return KOREAN_TO_ENGLISH_MAP.getOrDefault(description, description);
    }

    /**
     * 개별 문자열 번역
     */
    private static String translateToEnglish(String text) {
        if (text == null) return null;
        return KOREAN_TO_ENGLISH_MAP.getOrDefault(text, text);
    }

    /**
     * 한국어-영어 번역 맵
     */
    private static final Map<String, String> KOREAN_TO_ENGLISH_MAP = Map.ofEntries(
            // 스타일 설명
            Map.entry("AI에 크게 의존하며 빠른 결정을 내리는 스타일입니다.", "A style that heavily relies on AI and makes quick decisions."),
            Map.entry("AI를 참고하되 신중하게 판단하는 스타일입니다.", "A style that references AI but makes careful judgments."),
            Map.entry("AI를 검증 도구로 활용하는 스타일입니다.", "A style that uses AI as a verification tool."),
            Map.entry("AI와 균형 있게 협업하는 스타일입니다.", "A style that collaborates with AI in a balanced manner."),

            // 강점
            Map.entry("해커톤 / 프로토타이핑", "Hackathons / Prototyping"),
            Map.entry("빠른 아이디어 검증", "Quick idea validation"),
            Map.entry("깊이 있는 분석", "In-depth analysis"),
            Map.entry("신중한 의사결정", "Careful decision-making"),
            Map.entry("정확성 검증", "Accuracy verification"),
            Map.entry("품질 관리", "Quality management"),
            Map.entry("균형 잡힌 협업", "Balanced collaboration"),
            Map.entry("상황별 유연한 대응", "Flexible response to situations"),

            // 주의사항
            Map.entry("중요한 의사결정", "Important decision-making"),
            Map.entry("장기 전략 수립", "Long-term strategy planning"),
            Map.entry("빠른 결정 필요 시", "When quick decisions are needed"),
            Map.entry("단순 반복 작업", "Simple repetitive tasks"),
            Map.entry("창의적 작업", "Creative work"),
            Map.entry("새로운 아이디어 탐색", "Exploring new ideas"),
            Map.entry("극단적 시간 압박", "Extreme time pressure"),
            Map.entry("매우 단순한 작업", "Very simple tasks"),

            // 트레이드오프
            Map.entry("판단 근거 축적 감소", "Reduced accumulation of decision rationale"),
            Map.entry("시간 소요 증가", "Increased time consumption"),
            Map.entry("AI 활용도 제한", "Limited AI utilization"),
            Map.entry("균형 잡힌 접근", "Balanced approach"),

            // 패턴 설명
            Map.entry("매우 적극적인 AI 활용", "Very active AI utilization"),
            Map.entry("적절한 AI 활용", "Appropriate AI utilization"),
            Map.entry("선택적 AI 활용", "Selective AI utilization"),
            Map.entry("빠른 연속 상호작용", "Rapid consecutive interactions"),
            Map.entry("적당한 사고 시간", "Moderate thinking time"),
            Map.entry("충분한 사고 후 상호작용", "Interaction after sufficient thinking"),
            Map.entry("적극적인 반복 수정", "Active iterative refinement"),
            Map.entry("적당한 수정 과정", "Moderate refinement process"),
            Map.entry("수정 없이 수용", "Acceptance without modification"),
            Map.entry("분석 데이터 없음", "No analysis data"),

            // LLM Insights
            Map.entry("활발한 AI 활용으로 업무 효율성을 높이고 있습니다.", "Active AI utilization is improving work efficiency."),
            Map.entry("빠른 의사결정 사이클을 통해 실행력을 높이고 있습니다.", "Quick decision cycles are enhancing execution capability."),
            Map.entry("AI와 적극적으로 소통하며 결과를 개선하고 있습니다.", "Actively communicating with AI to improve results."),
            Map.entry("균형 잡힌 AI 협업 패턴을 보이고 있습니다.", "Showing a balanced AI collaboration pattern."),
            Map.entry("AI를 선택적으로 활용하여 주체적인 판단을 유지하고 있습니다.", "Selectively using AI to maintain independent judgment."),
            Map.entry("신중한 검토를 통해 AI 결과의 정확성을 높이고 있습니다.", "Improving AI result accuracy through careful review."),
            Map.entry("충분한 사고 시간을 가지고 결정을 내리고 있습니다.", "Taking sufficient thinking time before making decisions."),
            Map.entry("AI 결과를 검증하며 품질을 관리하고 있습니다.", "Managing quality by verifying AI results."),

            // Pattern Insights
            Map.entry("높은 AI 활용 빈도: 적극적인 AI 의존 패턴", "High AI usage frequency: Active AI dependency pattern"),
            Map.entry("낮은 AI 활용 빈도: 선택적 AI 활용 패턴", "Low AI usage frequency: Selective AI utilization pattern"),
            Map.entry("중간 AI 활용 빈도: 균형 잡힌 AI 활용 패턴", "Medium AI usage frequency: Balanced AI utilization pattern"),
            Map.entry("빠른 상호작용: 실행 중심의 빠른 의사결정", "Rapid interaction: Execution-focused quick decision-making"),
            Map.entry("느린 상호작용: 신중한 의사결정 패턴", "Slow interaction: Careful decision-making pattern"),
            Map.entry("중간 상호작용: 균형 잡힌 의사결정 패턴", "Medium interaction: Balanced decision-making pattern"),
            Map.entry("반복적 수정: AI와의 협력적 사고 과정", "Iterative refinement: Collaborative thinking process with AI"),
            Map.entry("낮은 수정 빈도: AI 결과 수용 패턴", "Low refinement: AI result acceptance pattern"),
            Map.entry("균형 잡힌 상호작용 패턴을 보이고 있습니다.", "Showing a balanced interaction pattern."),
            Map.entry("분석 데이터가 충분하지 않습니다.", "Insufficient analysis data.")
    );

    private static String convertToTypeCode(String style) {
        if (style == null) return "BALANCED_COLLABORATOR";
        return style.toUpperCase()
                .replace("-", "_")
                .replace(" ", "_");
    }

    private static GraphExecutionDto parseGraphExecution(String json) {
        if (json == null || json.isEmpty()) {
            return GraphExecutionDto.builder()
                    .nodesExecuted(Collections.emptyList())
                    .executionTime(0.0)
                    .errors(Collections.emptyList())
                    .build();
        }
        try {
            Map<String, Object> map = OBJECT_MAPPER.readValue(json, new TypeReference<>() {});
            return GraphExecutionDto.builder()
                    .nodesExecuted(parseListFromObject(map.get("nodesExecuted")))
                    .executionTime(parseDouble(map.get("executionTime")))
                    .errors(parseListFromObject(map.get("errors")))
                    .build();
        } catch (Exception e) {
            log.warn("Failed to parse graphExecution JSON: {}", e.getMessage());
            return GraphExecutionDto.builder()
                    .nodesExecuted(Collections.emptyList())
                    .executionTime(0.0)
                    .errors(Collections.emptyList())
                    .build();
        }
    }

    private static MetricsDto parseMetrics(String json) {
        if (json == null || json.isEmpty()) {
            return MetricsDto.builder()
                    .totalPrompts(0)
                    .avgInterval(0.0)
                    .refinementLoops(0)
                    .decisionBoundaries(0)
                    .avgPromptLength(0.0)
                    .eventCount(0)
                    .eventTypeDistribution(Collections.emptyMap())
                    .build();
        }
        try {
            Map<String, Object> map = OBJECT_MAPPER.readValue(json, new TypeReference<>() {});
            return MetricsDto.builder()
                    .totalPrompts(parseInteger(map.get("total_prompts")))
                    .avgInterval(parseDouble(map.get("avg_interval")))
                    .refinementLoops(parseInteger(map.get("refinement_loops")))
                    .decisionBoundaries(parseInteger(map.get("decision_boundaries")))
                    .avgPromptLength(parseDouble(map.get("avg_prompt_length")))
                    .eventCount(parseInteger(map.get("event_count")))
                    .eventTypeDistribution(parseMapToIntegerMap(map.get("event_type_distribution")))
                    .build();
        } catch (Exception e) {
            log.warn("Failed to parse metrics JSON: {}", e.getMessage());
            return MetricsDto.builder()
                    .totalPrompts(0)
                    .avgInterval(0.0)
                    .refinementLoops(0)
                    .decisionBoundaries(0)
                    .avgPromptLength(0.0)
                    .eventCount(0)
                    .eventTypeDistribution(Collections.emptyMap())
                    .build();
        }
    }

    private static PatternsDto parsePatterns(String json, boolean isEnglish) {
        if (json == null || json.isEmpty()) {
            return PatternsDto.builder()
                    .prompt(defaultPatternDetail(isEnglish))
                    .interval(defaultPatternDetail(isEnglish))
                    .refinement(defaultPatternDetail(isEnglish))
                    .build();
        }
        try {
            Map<String, Object> map = OBJECT_MAPPER.readValue(json, new TypeReference<>() {});
            return PatternsDto.builder()
                    .prompt(parsePatternDetail(map.get("prompt"), isEnglish))
                    .interval(parsePatternDetail(map.get("interval"), isEnglish))
                    .refinement(parsePatternDetail(map.get("refinement"), isEnglish))
                    .build();
        } catch (Exception e) {
            log.warn("Failed to parse patterns JSON: {}", e.getMessage());
            return PatternsDto.builder()
                    .prompt(defaultPatternDetail(isEnglish))
                    .interval(defaultPatternDetail(isEnglish))
                    .refinement(defaultPatternDetail(isEnglish))
                    .build();
        }
    }

    private static PatternDetailDto defaultPatternDetail(boolean isEnglish) {
        return PatternDetailDto.builder()
                .level("medium")
                .score(0.5)
                .description(isEnglish ? "No analysis data" : "분석 데이터 없음")
                .build();
    }

    @SuppressWarnings("unchecked")
    private static PatternDetailDto parsePatternDetail(Object obj, boolean isEnglish) {
        if (obj == null) {
            return defaultPatternDetail(isEnglish);
        }
        try {
            Map<String, Object> map = (Map<String, Object>) obj;
            String description = (String) map.getOrDefault("description", "");
            if (isEnglish) {
                description = translateToEnglish(description);
            }
            return PatternDetailDto.builder()
                    .level((String) map.getOrDefault("level", "medium"))
                    .score(parseDouble(map.get("score")))
                    .description(description)
                    .build();
        } catch (Exception e) {
            return defaultPatternDetail(isEnglish);
        }
    }

    private static List<String> parseJsonToList(String json) {
        if (json == null || json.isEmpty()) {
            return Collections.emptyList();
        }
        try {
            return OBJECT_MAPPER.readValue(json, new TypeReference<>() {});
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    @SuppressWarnings("unchecked")
    private static List<String> parseListFromObject(Object obj) {
        if (obj == null) {
            return Collections.emptyList();
        }
        try {
            return (List<String>) obj;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private static Integer parseInteger(Object obj) {
        if (obj == null) return 0;
        if (obj instanceof Number) return ((Number) obj).intValue();
        try {
            return Integer.parseInt(obj.toString());
        } catch (Exception e) {
            return 0;
        }
    }

    private static Double parseDouble(Object obj) {
        if (obj == null) return 0.0;
        if (obj instanceof Number) return ((Number) obj).doubleValue();
        try {
            return Double.parseDouble(obj.toString());
        } catch (Exception e) {
            return 0.0;
        }
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Integer> parseMapToIntegerMap(Object obj) {
        if (obj == null) {
            return Collections.emptyMap();
        }
        try {
            Map<String, Object> sourceMap = (Map<String, Object>) obj;
            return sourceMap.entrySet().stream()
                    .collect(java.util.stream.Collectors.toMap(
                            Map.Entry::getKey,
                            e -> parseInteger(e.getValue())
                    ));
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }
}
