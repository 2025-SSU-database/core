package com.ssu_database.core.service;

import com.ssu_database.core.dto.request.ProjectCreateRequest;
import com.ssu_database.core.dto.request.ProjectUpdateRequest;
import com.ssu_database.core.dto.response.ProjectResponse;

import java.util.List;

public interface ProjectService {

    /**
     * 프로젝트 생성
     * (요청한 유저가 PO를 프로젝트 멤버로 자동 등록)
     */
    ProjectResponse createProject(String cognitoUserId, String workspaceId, ProjectCreateRequest request);

    /**
     * 특정 워크스페이스의 모든 프로젝트 조회
     */
    List<ProjectResponse> getProjectsByWorkspace(String cognitoUserId, String workspaceId);

    /**
     * 특정 프로젝트 상세 조회
     */
    ProjectResponse getProjectById(String cognitoUserId, String workspaceId, Long projectId);

    /**
     * 프로젝트 정보 수정
     */
    ProjectResponse updateProject(String cognitoUserId, String workspaceId, Long projectId, ProjectUpdateRequest request);


    /**
     * 프로젝트 삭제
     */
    void deleteProject(String cognitoUserId, String workspaceId, Long projectId);


}
