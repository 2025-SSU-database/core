package com.ssu_database.core.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.util.List;
import java.util.ArrayList;

@Entity
@Table(name = "users",
    uniqueConstraints = @UniqueConstraint(columnNames = "subdomain")
)
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Where(clause = "deleted_at IS NULL")
@SQLDelete(sql = "UPDATE users SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
public class User extends BaseTimeEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cognito_user_id", nullable = false, unique = true)
    private String cognitoUserId;

    @Column(nullable = false, unique = true, length = 100)
    private String subdomain;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String name;

    @Column(name = "avatar_url", length = 500)
    private String avatarUrl;

    @Column(name = "preferred_language", length = 10)
    private String preferredLanguage;

    @OneToMany(mappedBy = "user")
    @Builder.Default
    private List<WorkspaceMember> workspaceMembers = new ArrayList<>();

    @OneToMany(mappedBy = "user")
    @Builder.Default
    private List<ProjectMember> projectMembers = new ArrayList<>();

    @OneToMany(mappedBy = "productOwner")
    @Builder.Default
    private List<Project> ownedProjects = new ArrayList<>();

    @OneToMany(mappedBy = "uploadedBy")
    @Builder.Default
    private List<ProjectDocument> uploadedDocuments = new ArrayList<>();

    @OneToMany(mappedBy = "user")
    @Builder.Default
    private List<ActivityLog> activityLogs = new ArrayList<>();

    @OneToMany(mappedBy = "user")
    @Builder.Default
    private List<DocumentParticipant> documentParticipants = new ArrayList<>();

}
