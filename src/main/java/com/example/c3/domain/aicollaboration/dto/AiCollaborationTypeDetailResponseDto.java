package com.example.c3.domain.aicollaboration.dto;

import com.example.c3.domain.aicollaboration.entity.AiCollaborationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiCollaborationTypeDetailResponseDto {

    private Long id;
    private String typeCode;
    private String displayName;
    private String colorCode;
    private Boolean isActive;
    private Map<String, String> contents;
    private List<AiCollaborationTypeContentResponseDto> contentList;

    public static AiCollaborationTypeDetailResponseDto from(AiCollaborationType entity) {
        List<AiCollaborationTypeContentResponseDto> contentList = entity.getContents().stream()
                .sorted((a, b) -> a.getDisplayOrder().compareTo(b.getDisplayOrder()))
                .map(AiCollaborationTypeContentResponseDto::from)
                .toList();

        Map<String, String> contentsMap = entity.getContents().stream()
                .collect(Collectors.toMap(
                        content -> content.getSectionKey(),
                        content -> content.getContent(),
                        (existing, replacement) -> existing
                ));

        return AiCollaborationTypeDetailResponseDto.builder()
                .id(entity.getId())
                .typeCode(entity.getTypeCode())
                .displayName(entity.getDisplayName())
                .colorCode(entity.getColorCode())
                .isActive(entity.getIsActive())
                .contents(contentsMap)
                .contentList(contentList)
                .build();
    }

    /**
     * 언어별 콘텐츠를 사용하여 DTO 생성
     */
    public static AiCollaborationTypeDetailResponseDto from(AiCollaborationType entity,
            List<com.example.c3.domain.aicollaboration.entity.AiCollaborationTypeContent> contents) {
        List<AiCollaborationTypeContentResponseDto> contentList = contents.stream()
                .sorted((a, b) -> a.getDisplayOrder().compareTo(b.getDisplayOrder()))
                .map(AiCollaborationTypeContentResponseDto::from)
                .toList();

        Map<String, String> contentsMap = contents.stream()
                .collect(Collectors.toMap(
                        content -> content.getSectionKey(),
                        content -> content.getContent(),
                        (existing, replacement) -> existing
                ));

        return AiCollaborationTypeDetailResponseDto.builder()
                .id(entity.getId())
                .typeCode(entity.getTypeCode())
                .displayName(entity.getDisplayName())
                .colorCode(entity.getColorCode())
                .isActive(entity.getIsActive())
                .contents(contentsMap)
                .contentList(contentList)
                .build();
    }
}
