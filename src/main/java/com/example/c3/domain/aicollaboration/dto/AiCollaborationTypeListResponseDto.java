package com.example.c3.domain.aicollaboration.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiCollaborationTypeListResponseDto {

    private int totalCount;
    private List<AiCollaborationTypeResponseDto> types;

    public static AiCollaborationTypeListResponseDto from(List<AiCollaborationTypeResponseDto> types) {
        return AiCollaborationTypeListResponseDto.builder()
                .totalCount(types.size())
                .types(types)
                .build();
    }
}
