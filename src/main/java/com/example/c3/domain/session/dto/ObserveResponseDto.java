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

    private String sessionId;
    private String agentState;
    private String message;

    public static ObserveResponseDto of(String sessionId, String agentState) {
        return ObserveResponseDto.builder()
                .sessionId(sessionId)
                .agentState(agentState)
                .message(agentState.equals("INTERVENTION") ? "개입이 필요합니다" : "정상 기록됨")
                .build();
    }
}
