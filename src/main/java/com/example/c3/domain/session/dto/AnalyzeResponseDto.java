package com.example.c3.domain.session.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyzeResponseDto {

    private String sessionId;
    private String status;
    private String message;

    public static AnalyzeResponseDto success(String sessionId) {
        return AnalyzeResponseDto.builder()
                .sessionId(sessionId)
                .status("ANALYZED")
                .message("분석이 완료되었습니다")
                .build();
    }

    public static AnalyzeResponseDto pending(String sessionId) {
        return AnalyzeResponseDto.builder()
                .sessionId(sessionId)
                .status("PENDING")
                .message("분석 중입니다")
                .build();
    }
}
