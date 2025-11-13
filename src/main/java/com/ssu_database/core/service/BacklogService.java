package com.ssu_database.core.service;

import com.ssu_database.core.dto.request.BacklogAssigneeRequest;
import com.ssu_database.core.dto.request.BacklogCreateRequest;
import com.ssu_database.core.dto.request.BacklogUpdateRequest;
import com.ssu_database.core.dto.response.BacklogResponse;


import java.util.List;

public interface BacklogService {

    /**
     * 특정 스프린트에 새 백로그를 생성합니다.
     */
    BacklogResponse create(String cognitoUserId, String workspaceId, Long projectId, Long sprintId, BacklogCreateRequest request);

    /**
     * 프로젝트 레벨(스프린트 미지정 또는 지정)에서 백로그 생성
     */
    BacklogResponse createForProject(String cognitoUserId, String workspaceId, Long projectId, BacklogCreateRequest request);

    /**
     * 특정 스프린트의 모든 백로그를 조회합니다.
     */
    List<BacklogResponse> findAllBySprint(String cognitoUserId, String workspaceId, Long projectId, Long sprintId);

    /**
     * 특정 백로그를 상세 조회합니다.
     */
    BacklogResponse findById(String cognitoUserId, String workspaceId, Long projectId, Long sprintId, Long backlogId);

    BacklogResponse updateDetails(String cognitoUserId, String workspaceId, Long projectId, Long sprintId, Long backlogId, BacklogUpdateRequest request);

    void delete(String cognitoUserId, String workspaceId, Long projectId, Long sprintId, Long backlogId);

    /**
     * 백로그에 담당자를 추가합니다.
     */
    BacklogResponse addAssignees(String cognitoUserId, String workspaceId, Long projectId, Long sprintId, Long backlogId, BacklogAssigneeRequest request);

    /**
     * 백로그에서 담당자를 제거합니다.
     */
    BacklogResponse removeAssignee(String cognitoUserId, String workspaceId, Long projectId, Long sprintId, Long backlogId, Long userId);

    // === 프로젝트 레벨 백로그 CRUD ===

    /**
     * 프로젝트의 모든 백로그를 조회합니다 (스프린트 할당/미할당 모두 포함).
     */
    List<BacklogResponse> findAllByProject(String cognitoUserId, String workspaceId, Long projectId);

    /**
     * 프로젝트 레벨에서 특정 백로그를 상세 조회합니다.
     */
    BacklogResponse findByIdForProject(String cognitoUserId, String workspaceId, Long projectId, Long backlogId);

    /**
     * 프로젝트 레벨에서 백로그를 수정합니다 (멤버 이상 가능).
     */
    BacklogResponse updateDetailsForProject(String cognitoUserId, String workspaceId, Long projectId, Long backlogId, BacklogUpdateRequest request);

    /**
     * 프로젝트 레벨에서 백로그를 삭제합니다 (ADMIN 이상만 가능).
     */
    void deleteForProject(String cognitoUserId, String workspaceId, Long projectId, Long backlogId);

    /**
     * 프로젝트 레벨에서 백로그에 담당자를 추가합니다 (ADMIN 이상만 가능).
     */
    BacklogResponse addAssigneesForProject(String cognitoUserId, String workspaceId, Long projectId, Long backlogId, BacklogAssigneeRequest request);

    /**
     * 프로젝트 레벨에서 백로그에서 담당자를 제거합니다 (ADMIN 이상만 가능).
     */
    BacklogResponse removeAssigneeForProject(String cognitoUserId, String workspaceId, Long projectId, Long backlogId, Long userId);

}
