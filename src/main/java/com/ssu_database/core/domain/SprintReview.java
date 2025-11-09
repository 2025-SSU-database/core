package com.ssu_database.core.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "sprint_reviews")
@Getter @Setter
@NoArgsConstructor
public class SprintReview extends BaseTimeEntity {
    @Id
    @Column(length = 255)
    private String id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sprint_id", nullable = false)
    private Sprint sprint;

    @Column(columnDefinition = "TEXT")
    private String url;
}
