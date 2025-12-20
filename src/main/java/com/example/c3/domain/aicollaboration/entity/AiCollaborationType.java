package com.example.c3.domain.aicollaboration.entity;

import com.example.c3.global.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "ai_collaboration_type")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class AiCollaborationType extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "type_code", nullable = false, unique = true, length = 50)
    private String typeCode;

    @Column(name = "display_name", nullable = false, length = 100)
    private String displayName;

    @Column(name = "color_code", length = 20)
    private String colorCode;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @OneToMany(mappedBy = "aiCollaborationType", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @Builder.Default
    private List<AiCollaborationTypeContent> contents = new ArrayList<>();
}
