package com.ssu_database.core.dto.response;

import com.ssu_database.core.domain.WorkspaceMember;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
@Builder
public class WorkspaceMemberResponse {
    private Long memberId;
    private String role;
    private LocalDateTime joinedAt;
    private UserResponse user; // UserResponse.simpleFrom()을 사용할 것

    public static WorkspaceMemberResponse from(WorkspaceMember member) {
        return WorkspaceMemberResponse.builder()
                .memberId(member.getId())
                .role(member.getRole().name())
                .joinedAt(member.getJoinedAt())
                .user(UserResponse.simpleFrom(member.getUser())) //
                .build();
    }
}
