package com.ssu_database.core.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor
public class InvitationVerifyResponse {
    private String email;
    private String workspaceId;
    private String workspaceName;
    private Long inviterId;
    private String inviterName;
    private boolean userExists; // 해당 이메일로 가입된 사용자가 있는지 여부
    private boolean isAlreadyMember; // 이미 워크스페이스 멤버인지 여부
}

