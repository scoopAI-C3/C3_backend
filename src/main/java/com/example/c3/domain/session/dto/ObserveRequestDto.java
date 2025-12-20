package com.example.c3.domain.session.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ObserveRequestDto {

    @NotBlank(message = "sessionId는 필수입니다")
    private String sessionId;

    @Valid
    private ContextDto context;

    @NotNull(message = "interactionMetrics는 필수입니다")
    @Valid
    private InteractionMetricsDto interactionMetrics;

    private List<InteractionTimelineDto> interactionTimeline;

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ContextDto {
        private String domain;
        private String sessionStartAt;
        private String sessionEndAt;
    }

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class InteractionMetricsDto {
        private Integer promptSubmitCount;
        private Double avgPromptIntervalSec;
        private Boolean refinementLoopDetected;
    }

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class InteractionTimelineDto {
        private String type;
        private String domain;
        private String timestamp;
    }
}
