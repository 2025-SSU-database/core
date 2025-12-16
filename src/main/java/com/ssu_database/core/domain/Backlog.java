package com.ssu_database.core.domain;

import com.ssu_database.core.annotation.ValidDateRange;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.time.LocalDate;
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
@ValidDateRange(startDateField = "startDate", endDateField = "endDate")
public class Backlog extends BaseTimeEntity {

    public enum BacklogStatus {
        TODO, IN_PROGRESS, IN_REVIEW, DONE, ARCHIVED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // assignedSprint는 이제 nullable 허용 (프로젝트 레벨 백로그 허용)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_sprint_id", nullable = true)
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

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private BacklogStatus status = BacklogStatus.TODO;

    @OneToMany(mappedBy = "backlog", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<BacklogAssignee> assignees = new ArrayList<>();

    // (참고) Backlog에서 담당 유저 목록을 직접 가져오는 헬퍼 메서드
    public List<User> getAssigneeUsers() {
        if (assignees == null) {
            return new ArrayList<>();
        }
        return assignees.stream()
                .map(BacklogAssignee::getUser)
                .toList();
    }

    // 스프린트를 할당할 때 같은 프로젝트 소속인지 검증
    public void assignSprint(Sprint sprint) {
        if (sprint == null) {
            this.assignedSprint = null;
            return;
        }
        if (this.project == null) {
            throw new IllegalStateException("Backlog.project must be set before assigning a sprint");
        }
        if (!sprint.getProject().getId().equals(this.project.getId())) {
            throw new IllegalArgumentException("Sprint must belong to the same project as the backlog");
        }
        this.assignedSprint = sprint;
    }
}
