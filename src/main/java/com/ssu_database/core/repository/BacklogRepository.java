package com.ssu_database.core.repository;

import com.ssu_database.core.domain.Backlog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BacklogRepository extends JpaRepository<Backlog,Long> {

    List<Backlog> findAllByAssignedSprintId(Long sprintId);

    List<Backlog> findAllByProjectId(Long projectId);

}

