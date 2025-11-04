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
    ProjectResponse createProject(Long userId, String workspaceId, ProjectCreateRequest request);

    /**
     * 특정 워크스페이스의 모든 프로젝트 조회
     */
    List<ProjectResponse> getProjectsByWorkspace(Long userId, String workspaceId);

    /**
     * 특정 프로젝트 상세 조회
     */
    ProjectResponse getProjectById(Long userId, String workspaceId, Long projectId);

    /**
     * 프로젝트 정보 수정
     */
    ProjectResponse updateProject(Long userId, String workspaceId, Long projectId, ProjectUpdateRequest request);

    /**
     * 프로젝트 삭제
     */
    void deleteProject(Long userId, String workspaceId, Long projectId);
}
