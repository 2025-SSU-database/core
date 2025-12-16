package com.ssu_database.core.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InvitationData implements Serializable {
    private static final long serialVersionUID = 1L;

    private String email;         // 초대 대상자 이메일
    private String workspaceId;   // 초대할 워크스페이스 ID
    private Long inviterId;       // 초대한 사용자 ID
}

