package com.example.c3.domain.aicollaboration.service;

import com.example.c3.domain.aicollaboration.dto.AiCollaborationTypeDetailResponseDto;
import com.example.c3.domain.aicollaboration.dto.AiCollaborationTypeListResponseDto;
import com.example.c3.domain.aicollaboration.dto.AiCollaborationTypeResponseDto;
import com.example.c3.domain.aicollaboration.dto.SurveyResultResponseDto;
import com.example.c3.domain.aicollaboration.entity.AiCollaborationType;
import com.example.c3.domain.aicollaboration.entity.AiCollaborationTypeContent;
import com.example.c3.domain.aicollaboration.repository.AiCollaborationTypeContentRepository;
import com.example.c3.domain.aicollaboration.repository.AiCollaborationTypeRepository;
import com.example.c3.global.code.status.ErrorStatus;
import com.example.c3.global.exception.GeneralException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AiCollaborationTypeService {

    private final AiCollaborationTypeRepository aiCollaborationTypeRepository;
    private final AiCollaborationTypeContentRepository aiCollaborationTypeContentRepository;

    /**
     * 모든 활성화된 AI 협업 타입 목록 조회
     */
    public AiCollaborationTypeListResponseDto getAllTypes() {
        List<AiCollaborationTypeResponseDto> types = aiCollaborationTypeRepository.findAllByIsActiveTrue()
                .stream()
                .map(AiCollaborationTypeResponseDto::from)
                .toList();

        return AiCollaborationTypeListResponseDto.from(types);
    }

    /**
     * 특정 타입 코드로 타입 정보 조회 (콘텐츠 미포함)
     */
    public AiCollaborationTypeResponseDto getTypeByCode(String typeCode) {
        AiCollaborationType type = aiCollaborationTypeRepository.findByTypeCode(typeCode)
                .orElseThrow(() -> new GeneralException(ErrorStatus.AI_COLLABORATION_TYPE_NOT_FOUND));

        return AiCollaborationTypeResponseDto.from(type);
    }

    /**
     * 특정 타입 코드로 상세 정보 조회 (콘텐츠 포함)
     * @param language "ko" 또는 "en" (기본값: "ko")
     */
    public AiCollaborationTypeDetailResponseDto getTypeDetailByCode(String typeCode, String language) {
        AiCollaborationType type = aiCollaborationTypeRepository.findByTypeCode(typeCode)
                .orElseThrow(() -> new GeneralException(ErrorStatus.AI_COLLABORATION_TYPE_NOT_FOUND));

        // 언어 기본값 설정
        String lang = (language != null && language.equalsIgnoreCase("en")) ? "en" : "ko";

        // 언어별 콘텐츠 조회
        List<AiCollaborationTypeContent> contents = aiCollaborationTypeContentRepository
                .findByTypeCodeAndLanguageOrderByDisplayOrderAsc(typeCode, lang);

        return AiCollaborationTypeDetailResponseDto.from(type, contents);
    }

    /**
     * 모든 타입의 상세 정보 조회 (콘텐츠 포함)
     * @param language "ko" 또는 "en" (기본값: "ko")
     */
    public List<AiCollaborationTypeDetailResponseDto> getAllTypesWithDetails(String language) {
        // 언어 기본값 설정
        String lang = (language != null && language.equalsIgnoreCase("en")) ? "en" : "ko";

        return aiCollaborationTypeRepository.findAllByIsActiveTrue()
                .stream()
                .map(type -> {
                    List<AiCollaborationTypeContent> contents = aiCollaborationTypeContentRepository
                            .findByTypeCodeAndLanguageOrderByDisplayOrderAsc(type.getTypeCode(), lang);
                    return AiCollaborationTypeDetailResponseDto.from(type, contents);
                })
                .toList();
    }

    /**
     * 타입 코드 존재 여부 확인
     */
    public boolean existsByTypeCode(String typeCode) {
        return aiCollaborationTypeRepository.existsByTypeCode(typeCode);
    }

    /**
     * 설문조사 결과 조회 (그래프 데이터 제외)
     * typeCode로 해당 협업 스타일의 결과 정보만 반환
     * @param language "ko" 또는 "en" (기본값: "ko")
     */
    public SurveyResultResponseDto getSurveyResultByTypeCode(String typeCode, String language) {
        AiCollaborationType type = aiCollaborationTypeRepository.findByTypeCode(typeCode)
                .orElseThrow(() -> new GeneralException(ErrorStatus.AI_COLLABORATION_TYPE_NOT_FOUND));

        // 언어 기본값 설정
        String lang = (language != null && language.equalsIgnoreCase("en")) ? "en" : "ko";

        // 언어별 콘텐츠 조회
        List<AiCollaborationTypeContent> contents = aiCollaborationTypeContentRepository
                .findByTypeCodeAndLanguageOrderByDisplayOrderAsc(typeCode, lang);

        return SurveyResultResponseDto.from(type, contents);
    }
}
