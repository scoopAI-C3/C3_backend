package com.example.c3.domain.aicollaboration.controller;

import com.example.c3.domain.aicollaboration.dto.AiCollaborationTypeDetailResponseDto;
import com.example.c3.domain.aicollaboration.dto.AiCollaborationTypeListResponseDto;
import com.example.c3.domain.aicollaboration.dto.AiCollaborationTypeResponseDto;
import com.example.c3.domain.aicollaboration.dto.SurveyResultResponseDto;
import com.example.c3.domain.aicollaboration.service.AiCollaborationTypeService;
import com.example.c3.global.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ai-collaboration-types")
@RequiredArgsConstructor
@Tag(name = "AI Collaboration Type API", description = "AI 협업 유형 조회 API")
public class AiCollaborationTypeController {

    private final AiCollaborationTypeService aiCollaborationTypeService;

    @GetMapping
    @Operation(
            summary = "AI 협업 유형 목록 조회",
            description = "활성화된 모든 AI 협업 유형 목록을 조회합니다. 콘텐츠는 포함되지 않습니다."
    )
    public ApiResponse<AiCollaborationTypeListResponseDto> getAllTypes() {
        return ApiResponse.onSuccess(aiCollaborationTypeService.getAllTypes());
    }

    @GetMapping("/{typeCode}")
    @Operation(
            summary = "AI 협업 유형 기본 정보 조회",
            description = "특정 타입 코드의 기본 정보를 조회합니다. 콘텐츠는 포함되지 않습니다."
    )
    public ApiResponse<AiCollaborationTypeResponseDto> getTypeByCode(
            @Parameter(description = "타입 코드 (예: AI_DRIVEN_EXECUTOR)", example = "AI_DRIVEN_EXECUTOR")
            @PathVariable String typeCode
    ) {
        return ApiResponse.onSuccess(aiCollaborationTypeService.getTypeByCode(typeCode));
    }

    @GetMapping("/{typeCode}/detail")
    @Operation(
            summary = "AI 협업 유형 상세 정보 조회",
            description = "특정 타입 코드의 상세 정보를 조회합니다. 타입 설명 콘텐츠가 포함됩니다. language 파라미터로 언어를 지정할 수 있습니다 (ko/en, 기본값: ko)"
    )
    public ApiResponse<AiCollaborationTypeDetailResponseDto> getTypeDetailByCode(
            @Parameter(description = "타입 코드 (예: AI_DRIVEN_EXECUTOR)", example = "AI_DRIVEN_EXECUTOR")
            @PathVariable String typeCode,
            @Parameter(description = "언어 (ko/en, 기본값: ko)") @RequestParam(defaultValue = "ko") String language
    ) {
        return ApiResponse.onSuccess(aiCollaborationTypeService.getTypeDetailByCode(typeCode, language));
    }

    @GetMapping("/all/details")
    @Operation(
            summary = "모든 AI 협업 유형 상세 정보 조회",
            description = "모든 활성화된 AI 협업 유형의 상세 정보(콘텐츠 포함)를 조회합니다. language 파라미터로 언어를 지정할 수 있습니다 (ko/en, 기본값: ko)"
    )
    public ApiResponse<List<AiCollaborationTypeDetailResponseDto>> getAllTypesWithDetails(
            @Parameter(description = "언어 (ko/en, 기본값: ko)") @RequestParam(defaultValue = "ko") String language
    ) {
        return ApiResponse.onSuccess(aiCollaborationTypeService.getAllTypesWithDetails(language));
    }

    @GetMapping("/{typeCode}/exists")
    @Operation(
            summary = "AI 협업 유형 존재 여부 확인",
            description = "특정 타입 코드가 존재하는지 확인합니다."
    )
    public ApiResponse<Boolean> checkTypeExists(
            @Parameter(description = "타입 코드 (예: AI_DRIVEN_EXECUTOR)", example = "AI_DRIVEN_EXECUTOR")
            @PathVariable String typeCode
    ) {
        return ApiResponse.onSuccess(aiCollaborationTypeService.existsByTypeCode(typeCode));
    }

    @GetMapping("/{typeCode}/survey-result")
    @Operation(
            summary = "설문조사 결과 조회",
            description = "설문조사 후 typeCode로 해당 협업 스타일의 결과를 조회합니다. " +
                    "그래프 데이터(dailyTimeline, roleDistribution, relativeStyles, aiToolUsage)는 제외됩니다. " +
                    "language 파라미터로 언어를 지정할 수 있습니다 (ko/en, 기본값: ko)"
    )
    public ApiResponse<SurveyResultResponseDto> getSurveyResult(
            @Parameter(description = "타입 코드 (예: AI_CHECKER)", example = "AI_CHECKER")
            @PathVariable String typeCode,
            @Parameter(description = "언어 (ko/en, 기본값: ko)") @RequestParam(defaultValue = "ko") String language
    ) {
        return ApiResponse.onSuccess(aiCollaborationTypeService.getSurveyResultByTypeCode(typeCode, language));
    }
}
