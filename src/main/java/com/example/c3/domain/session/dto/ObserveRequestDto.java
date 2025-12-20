package com.example.c3.domain.session.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ObserveRequestDto {

    @NotBlank(message = "sessionId는 필수입니다")
    private String sessionId;

    @NotNull(message = "event는 필수입니다")
    @Valid
    private EventDto event;

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class EventDto {

        @NotBlank(message = "type은 필수입니다")
        private String type;

        private Integer promptCount;

        private Double avgPromptInterval;

        private Double avgPromptLength;

        private Integer refinementLoop;

        private Long timestamp;
    }
}
