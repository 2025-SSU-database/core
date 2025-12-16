package com.ssu_database.core.service;

import com.ssu_database.core.dto.request.WorkspaceCreateRequest;
import com.ssu_database.core.dto.request.WorkspaceInviteRequest;
import com.ssu_database.core.dto.request.WorkspaceMemberUpdateRoleRequest;
import com.ssu_database.core.dto.request.WorkspaceUpdateRequest;
import com.ssu_database.core.dto.response.SubdomainCheckResponse;
import com.ssu_database.core.dto.response.WorkspaceMemberResponse;
import com.ssu_database.core.dto.response.WorkspaceResponse;

import java.util.List;

public interface WorkspaceService {


    /**
     * 워크스페이스 생성
     */
    WorkspaceResponse create(String cognitoUserId, WorkspaceCreateRequest request);

    /**
     * 워크스페이스 ID로 조회
     */
    WorkspaceResponse findById(String workspaceId);

    /**
     * 사용자가 속한 워크스페이스 목록 조회
     */
    List<WorkspaceResponse> getUserWorkspaces(String cognitoUserId);

    /**
     * 워크스페이스 멤버 초대
     */
    WorkspaceMemberResponse inviteMember(String cognitoUserId, String workspaceId, WorkspaceInviteRequest request);

    /**
     * 워크스페이스 삭제
     */
    void delete(String workspaceId, String cognitoUserId);

    /**
     * 워크스페이스 멤버 역할 업데이트
     */
    // (Long requesterId -> String cognitoUserId)
    WorkspaceMemberResponse updateMemberRole(String cognitoUserId, String workspaceId, Long memberId, WorkspaceMemberUpdateRoleRequest request);

    /**
     * 워크스페이스 정보 수정
     */
    WorkspaceResponse updateWorkspace(String cognitoUserId, String workspaceId, WorkspaceUpdateRequest request);

    /**
     * 워크스페이스 멤버 목록 조회
     */
    List<WorkspaceMemberResponse> getMembers(String cognitoUserId, String workspaceId);

    /**
     * 워크스페이스 멤버 삭제
     */
    void removeMember(String cognitoUserId, String workspaceId, Long memberId);
}