package com.ssu_database.core.dto.request;

import com.ssu_database.core.domain.WorkspaceMember;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class WorkspaceMemberUpdateRoleRequest {
    @NotNull
    private WorkspaceMember.WorkspaceRole role;
}
