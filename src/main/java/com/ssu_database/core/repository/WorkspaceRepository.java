package com.ssu_database.core.repository;

import com.ssu_database.core.domain.Workspace;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WorkspaceRepository extends JpaRepository<Workspace, String> {

    boolean existsBySubdomain(String subdomain);

    Optional<Workspace> findBySubdomain(String subdomain);
}
