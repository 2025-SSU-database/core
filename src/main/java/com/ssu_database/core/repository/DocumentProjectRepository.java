package com.ssu_database.core.repository;

import com.ssu_database.core.domain.DocumentProject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentProjectRepository extends JpaRepository<DocumentProject, String> {
    List<DocumentProject> findByProjectId(Long projectId);
    
    List<DocumentProject> findByDocumentId(String documentId);
    
    Optional<DocumentProject> findByDocumentIdAndProjectId(String documentId, Long projectId);
    
    boolean existsByDocumentIdAndProjectId(String documentId, Long projectId);
}

