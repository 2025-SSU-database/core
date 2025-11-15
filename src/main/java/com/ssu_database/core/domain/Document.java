package com.ssu_database.core.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;


import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "documents")
@Getter @Setter
@NoArgsConstructor
@SQLDelete(sql = "UPDATE documents SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@Where(clause = "deleted_at IS NULL") //
public class Document extends BaseTimeEntity {

    public enum DocumentType {
        MEETING,
        DAILY_SCRUM
    }

    @Id
    private String id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String url; // S3 URL (백업/버전 관리용)

    @Column(columnDefinition = "LONGTEXT")
    private String content; // 문서 내용 (실시간 협업용, DB에 저장)

    private Integer status;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false)
    private DocumentType documentType;


    @OneToMany(mappedBy = "document")
    private List<DocumentParticipant> participants = new ArrayList<>();
    
    @OneToMany(mappedBy = "document")
    private List<DocumentProject> documentProjects = new ArrayList<>();

    @PrePersist
    public void generateId() {
        if (this.id == null) {
            this.id = UUID.randomUUID().toString();
        }
    }
}
