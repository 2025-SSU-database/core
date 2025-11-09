package com.ssu_database.core.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "backlogs")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@SQLDelete(sql = "UPDATE backlogs SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@Where(clause = "deleted_at IS NULL")
public class Backlog extends BaseTimeEntity {

    public enum BacklogStatus {
        TODO, IN_PROGRESS, IN_REVIEW, DONE, ARCHIVED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_sprint_id", nullable = false)
    private Sprint assignedSprint;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    private Integer priority;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BacklogStatus status = BacklogStatus.TODO;

    @OneToMany(mappedBy = "backlog", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BacklogAssignee> assignees = new ArrayList<>();

    // (참고) Backlog에서 담당 유저 목록을 직접 가져오는 헬퍼 메서드
    public List<User> getAssigneeUsers() {
        return assignees.stream()
                .map(BacklogAssignee::getUser)
                .toList();
    }
}
