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
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResultResponseDto {

    private String sessionId;
    private StyleDto style;
    private MetricsDto metrics;
    private List<TimelineDto> timeline;
    private CostMirrorDto costMirror;
    private Map<String, Double> relativeStyles;

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class StyleDto {
        private String type;
        private String description;
    }

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class MetricsDto {
        private Integer decisionCount;
        private String aiUsageFrequency;
        private String avgPromptInterval;
    }

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class TimelineDto {
        private String time;
        private String type;
    }

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CostMirrorDto {
        private Integer savedTimeMinutes;
        private String tradeoff;
    }

    public static ResultResponseDto from(Session session) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

        List<TimelineDto> timelineList = session.getEvents().stream()
                .filter(e -> "DECISION_BOUNDARY".equals(e.getEventType()))
                .map(e -> TimelineDto.builder()
                        .time(e.getRecordedAt() != null ? e.getRecordedAt().format(formatter) : "")
                        .type(e.getEventType())
                        .build())
                .collect(Collectors.toList());

        Map<String, Double> relativeStylesMap = parseRelativeStyles(session.getRelativeStyles());

        return ResultResponseDto.builder()
                .sessionId(session.getSessionId())
                .style(StyleDto.builder()
                        .type(session.getStyle())
                        .description(session.getStyleDescription())
                        .build())
                .metrics(MetricsDto.builder()
                        .decisionCount(session.getDecisionCount())
                        .aiUsageFrequency(session.getAiUsageFrequency())
                        .avgPromptInterval(session.getAvgPromptInterval())
                        .build())
                .timeline(timelineList)
                .costMirror(CostMirrorDto.builder()
                        .savedTimeMinutes(session.getSavedTimeMinutes())
                        .tradeoff(session.getTradeoff())
                        .build())
                .relativeStyles(relativeStylesMap)
                .build();
    }

    private static Map<String, Double> parseRelativeStyles(String json) {
        if (json == null || json.isEmpty()) {
            return Collections.emptyMap();
        }
        try {
            ObjectMapper mapper = new ObjectMapper();
            return mapper.readValue(json, new TypeReference<Map<String, Double>>() {});
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }
}
