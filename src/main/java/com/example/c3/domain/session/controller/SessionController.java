package com.example.c3.domain.session.controller;

import com.example.c3.domain.session.dto.*;
import com.example.c3.domain.session.service.SessionService;
import com.example.c3.global.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Session API", description = "세션 관찰/분석 API")
public class SessionController {

    private final SessionService sessionService;

    @PostMapping("/observe")
    @Operation(summary = "행동 관찰 기록", description = "Chrome Extension에서 행동 요약을 전송합니다")
    public ApiResponse<ObserveResponseDto> observe(
            @Valid @RequestBody ObserveRequestDto request,
            HttpServletRequest httpRequest
    ) {
        String clientIp = getClientIp(httpRequest);
        ObserveResponseDto response = sessionService.observe(request, clientIp);
        return ApiResponse.onSuccess(response);
    }

    @PostMapping("/analyze")
    @Operation(summary = "세션 분석 요청", description = "세션 종료 시 분석을 요청합니다")
    public ApiResponse<AnalyzeResponseDto> analyze(
            @Valid @RequestBody AnalyzeRequestDto request
    ) {
        AnalyzeResponseDto response = sessionService.analyze(request);
        return ApiResponse.onSuccess(response);
    }

    @GetMapping("/result/{sessionId}")
    @Operation(summary = "분석 결과 조회", description = "세션 분석 결과를 조회합니다")
    public ApiResponse<ResultResponseDto> getResult(
            @Parameter(description = "세션 ID") @PathVariable String sessionId
    ) {
        ResultResponseDto response = sessionService.getResult(sessionId);
        return ApiResponse.onSuccess(response);
    }

    @GetMapping("/recent")
    @Operation(summary = "최근 기록 조회", description = "같은 IP에서의 최근 분석 결과를 조회합니다")
    public ApiResponse<List<ResultResponseDto>> getRecentResults(
            @Parameter(description = "조회할 개수") @RequestParam(defaultValue = "5") int limit,
            HttpServletRequest httpRequest
    ) {
        String clientIp = getClientIp(httpRequest);
        List<ResultResponseDto> results = sessionService.getRecentResults(clientIp, limit);
        return ApiResponse.onSuccess(results);
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        String xRealIp = request.getHeader("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        return request.getRemoteAddr();
    }
}
