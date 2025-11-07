package com.ssu_database.core.service;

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
     * 특정 스프린트의 모든 백로그를 조회합니다.
     */
    List<BacklogResponse> findAllBySprint(String cognitoUserId, String workspaceId, Long projectId, Long sprintId);

    /**
     * 특정 백로그를 상세 조회합니다.
     */
    BacklogResponse findById(String cognitoUserId, String workspaceId, Long projectId, Long sprintId, Long backlogId);

    BacklogResponse updateDetails(String cognitoUserId, String workspaceId, Long projectId, Long sprintId, Long backlogId, BacklogUpdateRequest request);

    void delete(String cognitoUserId, String workspaceId, Long projectId, Long sprintId, Long backlogId);

}
