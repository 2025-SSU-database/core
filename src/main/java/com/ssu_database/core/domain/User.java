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

    // 사용자가 속한 프로젝트 목록
    @OneToMany(mappedBy = "user")
    @Builder.Default
    private List<ProjectMember> projectMembers = new ArrayList<>();

    // 사용자가 제품 책임자인 프로젝트 목록
    @OneToMany(mappedBy = "productOwner")
    @Builder.Default
    private List<Project> ownedProjects = new ArrayList<>();

    // 활동 로그
    @OneToMany(mappedBy = "user")
    @Builder.Default
    private List<ActivityLog> activityLogs = new ArrayList<>();

    // 문서 참가자 목록
    @OneToMany(mappedBy = "user")
    @Builder.Default
    private List<DocumentParticipant> documentParticipants = new ArrayList<>();


    // 백로그 담당자 목록
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BacklogAssignee> assignments = new ArrayList<>();

    // (참고) User에서 백로그 목록을 직접 가져오는 헬퍼 메서드
    public List<Backlog> getAssignedBacklogs() {
        return assignments.stream()
                .map(BacklogAssignee::getBacklog)
                .toList();
    }

}
