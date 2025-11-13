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

    @Column(columnDefinition = "TEXT")
    private String url; // S3 URL (백업/버전 관리용)

    @Column(columnDefinition = "LONGTEXT")
    private String content; // 문서 내용 (실시간 협업용, DB에 저장)

    private Integer status;

    @OneToMany(mappedBy = "document")
    private List<DocumentParticipant> participants = new ArrayList<>();
    
    @OneToMany(mappedBy = "document")
    private List<DocumentProject> documentProjects = new ArrayList<>();
}
