package com.example.c3.domain.session.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ObserveResponseDto {

    private String status;
    private String agentState;
    private AgentEventDto agentEvent;

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AgentEventDto {
        private String type;
        private String startTime;
        private String endTime;
        private String summary;
    }

    public static ObserveResponseDto of(String agentState, AgentEventDto agentEvent) {
        return ObserveResponseDto.builder()
                .status("ok")
                .agentState(agentState)
                .agentEvent(agentEvent)
                .build();
    }
}
