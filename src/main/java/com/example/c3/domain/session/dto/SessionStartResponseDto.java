package com.example.c3.domain.session.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionStartResponseDto {

    private String sessionId;
    private String status;
    private String startedAt;

    public static SessionStartResponseDto of(String sessionId, String startedAt) {
        return SessionStartResponseDto.builder()
                .sessionId(sessionId)
                .status("ACTIVE")
                .startedAt(startedAt)
                .build();
    }
}
