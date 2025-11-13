package com.ssu_database.core.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;


import java.util.ArrayList;
import java.util.List;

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
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String url;

    private Integer status;

    @Enumerated(EnumType.STRING)
    @Column(name = "document_type", nullable = false)
    private DocumentType documentType;


    @OneToMany(mappedBy = "document")
    private List<DocumentParticipant> participants = new ArrayList<>();



}
