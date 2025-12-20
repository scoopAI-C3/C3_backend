package com.example.c3.domain.share.dto;

import com.example.c3.domain.session.dto.ResultResponseDto;
import com.example.c3.domain.share.entity.ShareLink;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.format.DateTimeFormatter;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "공유된 분석 결과 응답")
public class SharedResultResponseDto {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Schema(description = "공유 정보")
    private ShareInfoDto shareInfo;

    @Schema(description = "분석 결과")
    private ResultResponseDto result;

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ShareInfoDto {
        @Schema(description = "공유 토큰", example = "abc123def456")
        private String shareToken;

        @Schema(description = "공유 생성 시간", example = "2025-12-20 22:00:00")
        private String sharedAt;

        @Schema(description = "조회 수", example = "10")
        private Integer viewCount;
    }

    public static SharedResultResponseDto from(ShareLink shareLink, ResultResponseDto result) {
        return SharedResultResponseDto.builder()
                .shareInfo(ShareInfoDto.builder()
                        .shareToken(shareLink.getShareToken())
                        .sharedAt(shareLink.getCreatedAt() != null ?
                                shareLink.getCreatedAt().format(FORMATTER) : null)
                        .viewCount(shareLink.getViewCount())
                        .build())
                .result(result)
                .build();
    }
}
