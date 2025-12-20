package com.example.c3.domain.session.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SessionStartRequestDto {
    // 프론트에서 보내는 추가 정보 (선택사항)
    private String domain;
    private String userAgent;
}
