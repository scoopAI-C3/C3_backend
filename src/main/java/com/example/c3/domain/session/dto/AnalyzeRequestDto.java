package com.example.c3.domain.session.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalyzeRequestDto {

    @NotBlank(message = "sessionId는 필수입니다")
    private String sessionId;

    /**
     * 분석 결과 언어 (ko/en, 기본값: ko)
     */
    @Builder.Default
    private String language = "ko";
}
