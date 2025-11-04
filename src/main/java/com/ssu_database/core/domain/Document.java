package com.ssu_database.core.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "documents")
@Getter @Setter
@NoArgsConstructor
public class Document extends BaseTimeEntity {
    @Id
    @Column(length = 255)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sprint_id", nullable = false)
    private Sprint sprint;

    @Column(columnDefinition = "TEXT")
    private String url;

    private Integer status;

    @OneToMany(mappedBy = "document")
    private List<DocumentParticipant> participants = new ArrayList<>();
}
