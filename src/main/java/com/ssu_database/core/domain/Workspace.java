package com.ssu_database.core.domain;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.Where;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "workspaces",
        uniqueConstraints = @UniqueConstraint(columnNames = "subdomain"))
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@SQLDelete(sql = "UPDATE workspaces SET deleted_at = CURRENT_TIMESTAMP WHERE id = ?")
@Where(clause = "deleted_at IS NULL")
public class Workspace extends BaseTimeEntity {
    @Id
    @Column(length = 255)
    private String id;

    @Column(nullable = false, unique = true, length = 100)
    private String subdomain;

    @Column(nullable = false)
    private String name;

    @OneToMany(mappedBy = "workspace")
    private List<WorkspaceMember> members = new ArrayList<>();

    @OneToMany(mappedBy = "workspace")
    private List<Project> projects = new ArrayList<>();

    @OneToMany(mappedBy = "workspace")
    private List<ActivityLog> activityLogs = new ArrayList<>();

    public void updateName(String name) {
        if (name != null && !name.isBlank()) {
            this.name = name;
        }
    }
}
