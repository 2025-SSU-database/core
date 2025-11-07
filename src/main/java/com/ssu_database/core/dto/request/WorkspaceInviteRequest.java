package com.ssu_database.core.dto.request;

import com.ssu_database.core.domain.WorkspaceMember;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class WorkspaceInviteRequest {

    @NotBlank(message = "초대할 사용자의 이메일은 필수입니다.")
    @Email(message = "올바른 이메일 형식이 아닙니다.")
    private String email;

    @NotNull(message = "역할은 필수입니다.")
    private WorkspaceMember.WorkspaceRole role;

}
