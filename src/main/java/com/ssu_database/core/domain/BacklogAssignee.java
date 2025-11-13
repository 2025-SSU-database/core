package com.ssu_database.core.domain;


import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "backlog_assignees",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "backlog_id"}))
public class BacklogAssignee {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 2. User (담당자)와 다대일(N:1) 관계를 맺습니다.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // 3. Backlog (업무)와 다대일(N:1) 관계를 맺습니다.
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "backlog_id", nullable = false)
    private Backlog backlog;

    // (선택 사항) 나중에 이런 필드를 추가하기 좋습니다.
    // private String role; // 예: "ASSIGNEE", "REVIEWER"
    // private LocalDateTime assignedAt;

    // 생성자
    public BacklogAssignee(User user, Backlog backlog) {
        this.user = user;
        this.backlog = backlog;
    }

}
