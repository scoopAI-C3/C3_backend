package com.example.c3.domain.share.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "공유 링크 생성 요청")
public class CreateShareLinkRequestDto {

    @NotBlank(message = "세션 ID는 필수입니다")
    @Schema(description = "세션 ID", example = "session-abc12345")
    private String sessionId;

    @Schema(description = "만료 시간 (시간 단위, null이면 무제한)", example = "24")
    private Integer expiresInHours;
}
