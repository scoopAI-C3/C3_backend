package com.example.c3.domain.aicollaboration.entity;

import com.example.c3.global.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ai_collaboration_type_content")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class AiCollaborationTypeContent extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "type_code", nullable = false, length = 50, insertable = false, updatable = false)
    private String typeCode;

    @Column(name = "language", nullable = false, length = 5)
    @Builder.Default
    private String language = "ko";

    @Column(name = "section_key", nullable = false, length = 50)
    private String sectionKey;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "display_order")
    @Builder.Default
    private Integer displayOrder = 0;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "type_code", referencedColumnName = "type_code")
    private AiCollaborationType aiCollaborationType;
}
