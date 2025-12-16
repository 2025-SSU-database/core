package com.ssu_database.core.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.nio.file.FileStore;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sprints")
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@SQLDelete(sql = "UPDATE sprints SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@Where(clause = "deleted_at IS NULL")
public class Sprint extends BaseTimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(nullable = false)
    private String name;

    @Column(name = "sprint_number", nullable = false)
    private Integer sprintNumber;

    @Column(columnDefinition = "TEXT")
    private String goal;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private SprintStatus status = SprintStatus.PLANNED;

    private Byte progress;

    @OneToMany(mappedBy = "assignedSprint")
    private List<Backlog> backlogs = new ArrayList<>();

    @OneToOne(mappedBy = "sprint")
    private SprintReview sprintReview;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "sprint_documents", // 1. 생성될 중간 테이블의 이름
            joinColumns = @JoinColumn(name = "sprint_id"),       // 2. 이 테이블(Sprint)을 참조하는 키
            inverseJoinColumns = @JoinColumn(name = "document_id") // 3. 반대편 테이블(Document)을 참조하는 키
    )
    private List<Document> documents = new ArrayList<>();


    public enum SprintStatus {
        PLANNED, ACTIVE, COMPLETED, ABORTED
    }
}
