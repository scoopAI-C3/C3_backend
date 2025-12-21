package com.example.c3.domain.aicollaboration.repository;

import com.example.c3.domain.aicollaboration.entity.AiCollaborationTypeContent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AiCollaborationTypeContentRepository extends JpaRepository<AiCollaborationTypeContent, Long> {

    List<AiCollaborationTypeContent> findByTypeCodeOrderByDisplayOrderAsc(String typeCode);

    List<AiCollaborationTypeContent> findByTypeCodeAndSectionKey(String typeCode, String sectionKey);

    // 언어별 조회 메서드
    List<AiCollaborationTypeContent> findByTypeCodeAndLanguageOrderByDisplayOrderAsc(String typeCode, String language);

    void deleteAllByTypeCode(String typeCode);
}
