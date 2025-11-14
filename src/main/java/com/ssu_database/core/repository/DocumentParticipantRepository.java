package com.ssu_database.core.repository;

import com.ssu_database.core.domain.DocumentParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DocumentParticipantRepository extends JpaRepository<DocumentParticipant, String> {
    List<DocumentParticipant> findByDocumentId(String documentId);
    
    Optional<DocumentParticipant> findByDocumentIdAndUserId(String documentId, Long userId);
    
    boolean existsByDocumentIdAndUserId(String documentId, Long userId);
}
