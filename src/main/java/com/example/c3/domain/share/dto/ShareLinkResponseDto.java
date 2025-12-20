package com.example.c3.domain.share.dto;

import com.example.c3.domain.share.entity.ShareLink;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "공유 링크 응답")
public class ShareLinkResponseDto {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Schema(description = "공유 토큰", example = "abc123def456")
    private String shareToken;

    @Schema(description = "공유 링크 URL", example = "https://example.com/share/abc123def456")
    private String shareUrl;

    @Schema(description = "세션 ID", example = "session-abc12345")
    private String sessionId;

    @Schema(description = "만료 시간", example = "2025-12-21 22:00:00")
    private String expiresAt;

    @Schema(description = "활성화 여부", example = "true")
    private Boolean isActive;

    @Schema(description = "조회 수", example = "10")
    private Integer viewCount;

    @Schema(description = "생성 시간", example = "2025-12-20 22:00:00")
    private String createdAt;

    public static ShareLinkResponseDto from(ShareLink shareLink, String baseUrl) {
        return ShareLinkResponseDto.builder()
                .shareToken(shareLink.getShareToken())
                .shareUrl(baseUrl + "/#/share/" + shareLink.getShareToken())
                .sessionId(shareLink.getSession().getSessionId())
                .expiresAt(shareLink.getExpiresAt() != null ?
                        shareLink.getExpiresAt().format(FORMATTER) : null)
                .isActive(shareLink.getIsActive())
                .viewCount(shareLink.getViewCount())
                .createdAt(shareLink.getCreatedAt() != null ?
                        shareLink.getCreatedAt().format(FORMATTER) : null)
                .build();
    }
}
