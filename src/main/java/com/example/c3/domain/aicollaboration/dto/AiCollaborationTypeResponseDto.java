package com.example.c3.domain.aicollaboration.dto;

import com.example.c3.domain.aicollaboration.entity.AiCollaborationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiCollaborationTypeResponseDto {

    private Long id;
    private String typeCode;
    private String displayName;
    private String colorCode;
    private Boolean isActive;

    public static AiCollaborationTypeResponseDto from(AiCollaborationType entity) {
        return AiCollaborationTypeResponseDto.builder()
                .id(entity.getId())
                .typeCode(entity.getTypeCode())
                .displayName(entity.getDisplayName())
                .colorCode(entity.getColorCode())
                .isActive(entity.getIsActive())
                .build();
    }
}
