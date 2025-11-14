package com.ssu_database.core.service;

import com.ssu_database.core.dto.request.BacklogAssigneeRequest;
import com.ssu_database.core.dto.request.BacklogCreateRequest;
import com.ssu_database.core.dto.request.BacklogUpdateRequest;
import com.ssu_database.core.dto.response.BacklogResponse;

import java.util.List;

/**
 * 백로그 서비스 인터페이스
 * 프로젝트 레벨에서만 백로그를 관리합니다.
 * 스프린트별 필터링은 쿼리 파라미터로 처리 가능합니다.
 */
public interface BacklogService {

    /**
     * 프로젝트에 백로그를 생성합니다.
     * sprintId를 지정하면 해당 스프린트에 할당, null이면 프로젝트 백로그로 생성
     */
    BacklogResponse create(String cognitoUserId, String workspaceId, Long projectId, BacklogCreateRequest request);

    /**
     * 프로젝트의 모든 백로그를 조회합니다 (스프린트 할당/미할당 모두 포함).
     * 필요시 sprintId 파라미터로 필터링 가능
     */
    List<BacklogResponse> findAll(String cognitoUserId, String workspaceId, Long projectId, Long sprintId);

    /**
     * 특정 백로그를 상세 조회합니다.
     */
    BacklogResponse findById(String cognitoUserId, String workspaceId, Long projectId, Long backlogId);

    /**
     * 백로그를 수정합니다 (멤버 이상 가능).
     * 제목, 설명, 우선순위, 상태 수정 및 스프린트 할당/해제 가능
     */
    BacklogResponse update(String cognitoUserId, String workspaceId, Long projectId, Long backlogId, BacklogUpdateRequest request);

    /**
     * 백로그를 삭제합니다 (ADMIN 이상만 가능).
     */
    void delete(String cognitoUserId, String workspaceId, Long projectId, Long backlogId);

    /**
     * 백로그에 담당자를 추가합니다 (ADMIN 이상만 가능).
     */
    BacklogResponse addAssignees(String cognitoUserId, String workspaceId, Long projectId, Long backlogId, BacklogAssigneeRequest request);

    /**
     * 백로그에서 담당자를 제거합니다 (ADMIN 이상만 가능).
     */
    BacklogResponse removeAssignee(String cognitoUserId, String workspaceId, Long projectId, Long backlogId, Long userId);

}
