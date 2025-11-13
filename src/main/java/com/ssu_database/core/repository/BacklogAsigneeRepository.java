package com.ssu_database.core.repository;

import com.ssu_database.core.domain.Backlog;
import com.ssu_database.core.domain.BacklogAssignee;
import com.ssu_database.core.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface BacklogAsigneeRepository extends JpaRepository<BacklogAssignee,Long> {

    // 특정 백로그의 모든 담당자 조회
    List<BacklogAssignee> findAllByBacklog(Backlog backlog);

    // 특정 백로그에 특정 사용자가 담당자인지 확인
    Optional<BacklogAssignee> findByBacklogAndUser(Backlog backlog, User user);

    // 특정 백로그의 담당자인지 여부
    boolean existsByBacklogAndUser(Backlog backlog, User user);

    // 특정 백로그의 모든 담당자 삭제 (백로그 삭제 시)
    void deleteAllByBacklog(Backlog backlog);

}
