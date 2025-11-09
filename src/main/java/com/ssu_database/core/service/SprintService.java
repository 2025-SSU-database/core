package com.ssu_database.core.service;

import com.ssu_database.core.dto.request.SprintCreateRequest;
import com.ssu_database.core.dto.request.SprintUpdateRequest;
import com.ssu_database.core.dto.response.SprintResponse;

import java.util.List;

public interface SprintService {
    /**
     * 특정 프로젝트에 새 스프린트를 생성합니다.
     */
    SprintResponse create(String cognitoUserId,String workspaceId, Long projectId, SprintCreateRequest request);

    /**
     * 특정 프로젝트의 모든 스프린트를 조회합니다.
     */
    List<SprintResponse> findAllByProject(String cognitoUserId, String workspaceId, Long projectId);

    /**
     * 특정 스프린트의 상세 정보를 조회합니다.
     * (projectId는 해당 프로젝트에 속한 스프린트가 맞는지 권한 확인용)
     */
    SprintResponse findById(String cognitoUserId, String workspaceId, Long projectId, Long sprintId);

    /**
     * 특정 스프린트의 정보를 수정합니다.
     */
    SprintResponse update(String cognitoUserId, String workspaceId, Long projectId, Long sprintId, SprintUpdateRequest request);

    /**
     * 특정 스프린트를 삭제합니다.
     */
    void delete(String cognitoUserId, String workspaceId, Long projectId, Long sprintId);
}
