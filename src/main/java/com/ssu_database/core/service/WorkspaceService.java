package com.ssu_database.core.service;

import com.ssu_database.core.dto.request.WorkspaceCreateRequest;
import com.ssu_database.core.dto.request.WorkspaceMemberUpdateRoleRequest;
import com.ssu_database.core.dto.request.WorkspaceUpdateRequest;
import com.ssu_database.core.dto.response.SubdomainCheckResponse;
import com.ssu_database.core.dto.response.WorkspaceMemberResponse;
import com.ssu_database.core.dto.response.WorkspaceResponse;

import java.util.List;

public interface WorkspaceService {

    /**
     * 서브도메인 중복 체크
     */
    SubdomainCheckResponse checkSubdomainAvailability(String subdomain);

    /**
     * 워크스페이스 생성 (사용자 자동으로 OWNER로 등록)
     */
    WorkspaceResponse create(Long userId, WorkspaceCreateRequest request);

    /**
     * 워크스페이스 ID로 조회
     */
    WorkspaceResponse findById(String workspaceId);

    /**
     * 서브도메인으로 워크스페이스 조회
     */
    WorkspaceResponse findBySubdomain(String subdomain);

    /**
     * 사용자가 속한 워크스페이스 목록 조회
     */
    List<WorkspaceResponse> getUserWorkspaces(Long userId);

    /**
     * 워크스페이스 삭제
     */
    void delete(String workspaceId, Long userId);

    /**
     * 워크스페이스 멤버 역할 업데이트 member-> Admin
     */
    WorkspaceMemberResponse updateMemberRole(Long requesterId, String workspaceId, Long memberId, WorkspaceMemberUpdateRoleRequest request);

    WorkspaceResponse updateWorkspace(Long userId, String workspaceId, WorkspaceUpdateRequest request);
}

