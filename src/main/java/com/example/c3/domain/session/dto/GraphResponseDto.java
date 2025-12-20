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

    public static GraphResponseDto from(Session session) {
        return GraphResponseDto.builder()
                .sessionId(session.getSessionId())
                // ResultResponseDto와 동일한 필드들
                .primaryStyle(PrimaryStyleDto.builder()
                        .typeCode(convertToTypeCode(session.getStyle()))
                        .displayName(session.getStyle())
                        .description(session.getStyleDescription())
                        .build())
                .dataSummary(DataSummaryDto.builder()
                        .aiUsageFrequency(session.getAiUsageFrequency())
                        .avgPromptInterval(session.getAvgPromptInterval())
                        .refinementRate(session.getRefinementRate() != null ? session.getRefinementRate() : "medium")
                        .decisionEventFrequency(session.getDecisionEventFrequency() != null ? session.getDecisionEventFrequency() : "medium")
                        .build())
                .strengths(parseJsonToList(session.getStrengths()))
                .cautions(parseJsonToList(session.getCautions()))
                // null로 반환되는 필드들
                .dailyTimeline(null)
                .roleDistribution(null)
                .relativeStyles(null)
                .aiToolUsage(null)
                // 그래프 전용 필드들
                .graphExecution(parseGraphExecution(session.getGraphExecution()))
                .metrics(parseMetrics(session.getGraphMetrics()))
                .patterns(parsePatterns(session.getGraphPatterns()))
                .llmInsights(parseJsonToList(session.getLlmInsights()))
                .patternInsights(parseJsonToList(session.getPatternInsights()))
                .build();
    }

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

    private static PatternsDto parsePatterns(String json) {
        if (json == null || json.isEmpty()) {
            return PatternsDto.builder()
                    .prompt(defaultPatternDetail())
                    .interval(defaultPatternDetail())
                    .refinement(defaultPatternDetail())
                    .build();
        }
        try {
            Map<String, Object> map = OBJECT_MAPPER.readValue(json, new TypeReference<>() {});
            return PatternsDto.builder()
                    .prompt(parsePatternDetail(map.get("prompt")))
                    .interval(parsePatternDetail(map.get("interval")))
                    .refinement(parsePatternDetail(map.get("refinement")))
                    .build();
        } catch (Exception e) {
            log.warn("Failed to parse patterns JSON: {}", e.getMessage());
            return PatternsDto.builder()
                    .prompt(defaultPatternDetail())
                    .interval(defaultPatternDetail())
                    .refinement(defaultPatternDetail())
                    .build();
        }
    }

    private static PatternDetailDto defaultPatternDetail() {
        return PatternDetailDto.builder()
                .level("medium")
                .score(0.5)
                .description("분석 데이터 없음")
                .build();
    }

    @SuppressWarnings("unchecked")
    private static PatternDetailDto parsePatternDetail(Object obj) {
        if (obj == null) {
            return defaultPatternDetail();
        }
        try {
            Map<String, Object> map = (Map<String, Object>) obj;
            return PatternDetailDto.builder()
                    .level((String) map.getOrDefault("level", "medium"))
                    .score(parseDouble(map.get("score")))
                    .description((String) map.getOrDefault("description", ""))
                    .build();
        } catch (Exception e) {
            return defaultPatternDetail();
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
