package com.example.c3.domain.aicollaboration.dto;

import com.example.c3.domain.aicollaboration.entity.AiCollaborationTypeContent;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiCollaborationTypeContentResponseDto {

    private Long id;
    private String sectionKey;
    private String content;
    private Integer displayOrder;

    public static AiCollaborationTypeContentResponseDto from(AiCollaborationTypeContent entity) {
        return AiCollaborationTypeContentResponseDto.builder()
                .id(entity.getId())
                .sectionKey(entity.getSectionKey())
                .content(entity.getContent())
                .displayOrder(entity.getDisplayOrder())
                .build();
    }
}
