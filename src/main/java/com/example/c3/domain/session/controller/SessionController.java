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
@Tag(name = "Session API", description = "세션 관찰/분석 API (Spoon AI 연동)")
public class SessionController {

    private final SessionService sessionService;

    @PostMapping("/session/start")
    @Operation(summary = "세션 시작", description = "새로운 세션을 시작합니다. 백엔드에서 세션 ID를 생성하여 반환합니다.")
    public ApiResponse<SessionStartResponseDto> startSession(
            HttpServletRequest httpRequest
    ) {
        String clientIp = getClientIp(httpRequest);
        SessionStartResponseDto response = sessionService.startSession(
                clientIp
        );
        return ApiResponse.onSuccess(response);
    }

    @PostMapping("/session/observe")
    @Operation(summary = "행동 관찰 기록", description = "Chrome Extension에서 행동 요약을 전송합니다")
    public ApiResponse<ObserveResponseDto> observe(
            @Valid @RequestBody ObserveRequestDto request,
            HttpServletRequest httpRequest
    ) {
        String clientIp = getClientIp(httpRequest);
        ObserveResponseDto response = sessionService.observe(request, clientIp);
        return ApiResponse.onSuccess(response);
    }

    @PostMapping("/session/analyze")
    @Operation(summary = "세션 분석 요청", description = "세션 종료 시 Spoon AI를 통해 분석을 요청합니다")
    public ApiResponse<AnalyzeResponseDto> analyze(
            @Valid @RequestBody AnalyzeRequestDto request
    ) {
        AnalyzeResponseDto response = sessionService.analyze(request);
        return ApiResponse.onSuccess(response);
    }

    @GetMapping("/session/result/{sessionId}")
    @Operation(summary = "분석 결과 조회", description = "세션 분석 결과를 조회합니다. language 파라미터로 언어를 지정할 수 있습니다 (ko/en, 기본값: ko)")
    public ApiResponse<ResultResponseDto> getResult(
            @Parameter(description = "세션 ID") @PathVariable String sessionId,
            @Parameter(description = "언어 (ko/en, 기본값: ko)") @RequestParam(defaultValue = "ko") String language
    ) {
        ResultResponseDto response = sessionService.getResult(sessionId, language);
        return ApiResponse.onSuccess(response);
    }

    @GetMapping("/session/graph/{sessionId}")
    @Operation(summary = "그래프 분석 결과 조회", description = "파이썬 SpoonOS 서비스에서 반환한 Graph 실행 정보를 조회합니다. 노드 실행 정보, 메트릭, 패턴 분석, LLM 인사이트 등이 포함됩니다. language 파라미터로 언어를 지정할 수 있습니다 (ko/en, 기본값: ko)")
    public ApiResponse<GraphResponseDto> getGraph(
            @Parameter(description = "세션 ID") @PathVariable String sessionId,
            @Parameter(description = "언어 (ko/en, 기본값: ko)") @RequestParam(defaultValue = "ko") String language
    ) {
        GraphResponseDto response = sessionService.getGraph(sessionId, language);
        return ApiResponse.onSuccess(response);
    }

    @GetMapping("/session/recent")
    @Operation(summary = "최근 협업 기록 조회", description = "왼쪽 사이드바용 최근 협업 기록을 조회합니다")
    public ApiResponse<RecentSessionResponseDto> getRecentSessions(
            @Parameter(description = "조회할 개수") @RequestParam(defaultValue = "5") int limit,
            HttpServletRequest httpRequest
    ) {
        String clientIp = getClientIp(httpRequest);
        RecentSessionResponseDto result = sessionService.getRecentSessions(clientIp, limit);
        return ApiResponse.onSuccess(result);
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
