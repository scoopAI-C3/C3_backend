package com.example.c3.domain.aicollaboration.repository;

import com.example.c3.domain.aicollaboration.entity.AiCollaborationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AiCollaborationTypeRepository extends JpaRepository<AiCollaborationType, Long> {

    Optional<AiCollaborationType> findByTypeCode(String typeCode);

    List<AiCollaborationType> findAllByIsActiveTrue();

    @Query("SELECT DISTINCT a FROM AiCollaborationType a " +
           "LEFT JOIN FETCH a.contents c " +
           "WHERE a.typeCode = :typeCode AND a.isActive = true " +
           "ORDER BY c.displayOrder ASC")
    Optional<AiCollaborationType> findByTypeCodeWithContents(String typeCode);

    @Query("SELECT DISTINCT a FROM AiCollaborationType a " +
           "LEFT JOIN FETCH a.contents " +
           "WHERE a.isActive = true")
    List<AiCollaborationType> findAllWithContents();

    boolean existsByTypeCode(String typeCode);
}
