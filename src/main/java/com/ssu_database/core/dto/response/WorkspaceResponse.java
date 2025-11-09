package com.ssu_database.core.dto.response;

import com.ssu_database.core.domain.Workspace;
import com.ssu_database.core.domain.WorkspaceMember;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkspaceResponse {

    private String id;
    private String name;
    private String subdomain;
    private String role;  // 현재 사용자의 워크스페이스 내 역할
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public static WorkspaceResponse from(Workspace workspace) {
        return WorkspaceResponse.builder()
                .id(workspace.getId())
                .name(workspace.getName())
                .subdomain(workspace.getSubdomain())
                .createdAt(workspace.getCreatedAt())
                .updatedAt(workspace.getUpdatedAt())
                .build();
    }

    public static WorkspaceResponse from(Workspace workspace, WorkspaceMember.WorkspaceRole role) {
        return WorkspaceResponse.builder()
                .id(workspace.getId())
                .name(workspace.getName())
                .subdomain(workspace.getSubdomain())
                .role(role != null ? role.name() : null)
                .createdAt(workspace.getCreatedAt())
                .updatedAt(workspace.getUpdatedAt())
                .build();
    }
}

