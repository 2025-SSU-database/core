package com.ssu_database.core.repository;

import com.ssu_database.core.domain.ProjectDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProjectDocumentRepository extends JpaRepository<ProjectDocument,Long> {
}
