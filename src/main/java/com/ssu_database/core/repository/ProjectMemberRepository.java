package com.ssu_database.core.repository;

import com.ssu_database.core.domain.Project;
import com.ssu_database.core.domain.ProjectMember;
import com.ssu_database.core.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProjectMemberRepository extends JpaRepository<ProjectMember,Long> {
    // SprintServiceImpl의 'checkProjectMembership' 헬퍼에서 사용할 메소드
    // (현재 나가지 않은 멤버인지 확인하기 위해 LeftAtIsNull 조건 포함)
    boolean existsByUserAndProjectAndLeftAtIsNull(User user, Project project);

    // (나중에 필요할 수 있는 메소드)
    Optional<ProjectMember> findByUserAndProjectAndLeftAtIsNull(User user, Project project);

    List<ProjectMember> findAllByProjectId(Long projectId);
}
