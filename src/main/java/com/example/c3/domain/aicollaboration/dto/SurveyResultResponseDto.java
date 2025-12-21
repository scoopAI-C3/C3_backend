package com.example.c3.domain.aicollaboration.dto;

import com.example.c3.domain.aicollaboration.entity.AiCollaborationType;
import com.example.c3.domain.aicollaboration.entity.AiCollaborationTypeContent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 설문조사 결과 응답 DTO
 * typeCode만으로 결과 조회 시 사용 (그래프 데이터 제외)
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SurveyResultResponseDto {

    private PrimaryStyleDto primaryStyle;
    private StyleDetailDto styleDetail;
    private DataSummaryDto dataSummary;
    private List<String> strengths;
    private List<String> cautions;

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PrimaryStyleDto {
        private String typeCode;
        private String displayName;
        private String description;
    }

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class StyleDetailDto {
        private String tagline;
        private String summary;
        private String todayMessage;
        private String description;
        private String catchphrase;
        private List<String> detailStrengths;
        private List<String> detailCautions;
        private String tip;
    }

    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class DataSummaryDto {
        private String aiUsageFrequency;
        private String avgPromptInterval;
        private String refinementRate;
        private String decisionEventFrequency;
    }

    /**
     * AiCollaborationType 엔티티와 언어별 콘텐츠로부터 SurveyResultResponseDto 생성
     */
    public static SurveyResultResponseDto from(AiCollaborationType type, List<AiCollaborationTypeContent> contents) {
        Map<String, String> contentsMap = contents.stream()
                .collect(Collectors.toMap(
                        AiCollaborationTypeContent::getSectionKey,
                        AiCollaborationTypeContent::getContent,
                        (existing, replacement) -> existing
                ));

        // strengths 추출 (strength_1, strength_2, strength_3)
        List<String> strengths = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            String strength = contentsMap.get("strength_" + i);
            if (strength != null && !strength.isEmpty()) {
                strengths.add(strength);
            }
        }

        // cautions 추출 (caution_1, caution_2)
        List<String> cautions = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            String caution = contentsMap.get("caution_" + i);
            if (caution != null && !caution.isEmpty()) {
                cautions.add(caution);
            }
        }

        // StyleDetail 생성
        StyleDetailDto styleDetail = StyleDetailDto.builder()
                .tagline(contentsMap.get("tagline"))
                .summary(contentsMap.get("summary"))
                .todayMessage(contentsMap.get("today_message"))
                .description(contentsMap.get("description"))
                .catchphrase(contentsMap.get("catchphrase"))
                .detailStrengths(strengths)
                .detailCautions(cautions)
                .tip(contentsMap.get("tip"))
                .build();

        // DataSummary - 설문 결과이므로 기본값(medium) 사용
        DataSummaryDto dataSummary = DataSummaryDto.builder()
                .aiUsageFrequency("medium")
                .avgPromptInterval("medium")
                .refinementRate("medium")
                .decisionEventFrequency("medium")
                .build();

        // PrimaryStyle 생성
        PrimaryStyleDto primaryStyle = PrimaryStyleDto.builder()
                .typeCode(type.getTypeCode())
                .displayName(type.getDisplayName())
                .description(contentsMap.get("tagline"))
                .build();

        return SurveyResultResponseDto.builder()
                .primaryStyle(primaryStyle)
                .styleDetail(styleDetail)
                .dataSummary(dataSummary)
                .strengths(strengths)
                .cautions(cautions)
                .build();
    }
}
