package com.ssu_database.core.repository;

import com.ssu_database.core.domain.WorkspaceMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WorkspaceMemberRepository extends JpaRepository<WorkspaceMember, Long> {

    Optional<WorkspaceMember> findByUserIdAndWorkspaceId(Long userId, String workspaceId);

    List<WorkspaceMember> findByUserId(Long userId);

    List<WorkspaceMember> findByWorkspaceId(String workspaceId);

    boolean existsByUserIdAndWorkspaceId(Long userId, String workspaceId);
}
