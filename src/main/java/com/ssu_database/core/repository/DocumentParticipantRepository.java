package com.ssu_database.core.repository;

import com.ssu_database.core.domain.DocumentParticipant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DocumentParticipantRepository extends JpaRepository<DocumentParticipant, String> {
}
