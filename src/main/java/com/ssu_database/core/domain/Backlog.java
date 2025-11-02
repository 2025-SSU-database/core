package com.ssu_database.core.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "backlogs")
@Getter @Setter
@NoArgsConstructor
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
}
