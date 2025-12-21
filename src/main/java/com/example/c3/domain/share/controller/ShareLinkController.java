package com.example.c3.domain.share.controller;

import com.example.c3.domain.share.dto.CreateShareLinkRequestDto;
import com.example.c3.domain.share.dto.ShareLinkResponseDto;
import com.example.c3.domain.share.dto.SharedResultResponseDto;
import com.example.c3.domain.share.service.ShareLinkService;
import com.example.c3.global.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Share API", description = "분석 결과 공유 링크 API")
public class ShareLinkController {

    private final ShareLinkService shareLinkService;

    @PostMapping("/share/create")
    @Operation(summary = "공유 링크 생성", description = "세션 분석 결과를 공유할 수 있는 링크를 생성합니다")
    public ApiResponse<ShareLinkResponseDto> createShareLink(
            @Valid @RequestBody CreateShareLinkRequestDto request
    ) {
        ShareLinkResponseDto response = shareLinkService.createShareLink(request);
        return ApiResponse.onSuccess(response);
    }

    @GetMapping("/share/{shareToken}")
    @Operation(summary = "공유된 결과 조회", description = "공유 링크를 통해 분석 결과를 조회합니다. language 파라미터로 언어를 지정할 수 있습니다 (ko/en, 기본값: ko)")
    public ApiResponse<SharedResultResponseDto> getSharedResult(
            @Parameter(description = "공유 토큰") @PathVariable String shareToken,
            @Parameter(description = "언어 (ko/en, 기본값: ko)") @RequestParam(defaultValue = "ko") String language
    ) {
        SharedResultResponseDto response = shareLinkService.getSharedResult(shareToken, language);
        return ApiResponse.onSuccess(response);
    }

    @GetMapping("/share/info/{shareToken}")
    @Operation(summary = "공유 링크 정보 조회", description = "공유 링크의 메타 정보를 조회합니다")
    public ApiResponse<ShareLinkResponseDto> getShareLinkInfo(
            @Parameter(description = "공유 토큰") @PathVariable String shareToken
    ) {
        ShareLinkResponseDto response = shareLinkService.getShareLinkInfo(shareToken);
        return ApiResponse.onSuccess(response);
    }

    @GetMapping("/share/session/{sessionId}")
    @Operation(summary = "세션의 공유 링크 목록 조회", description = "특정 세션에 대해 생성된 모든 공유 링크를 조회합니다")
    public ApiResponse<List<ShareLinkResponseDto>> getShareLinksBySession(
            @Parameter(description = "세션 ID") @PathVariable String sessionId
    ) {
        List<ShareLinkResponseDto> response = shareLinkService.getShareLinksBySessionId(sessionId);
        return ApiResponse.onSuccess(response);
    }

    @DeleteMapping("/share/{shareToken}")
    @Operation(summary = "공유 링크 삭제", description = "공유 링크를 비활성화합니다")
    public ApiResponse<String> deleteShareLink(
            @Parameter(description = "공유 토큰") @PathVariable String shareToken
    ) {
        shareLinkService.deleteShareLink(shareToken);
        return ApiResponse.onSuccess("공유 링크가 삭제되었습니다.");
    }
}
