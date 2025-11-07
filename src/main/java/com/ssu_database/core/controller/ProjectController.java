package com.ssu_database.core.controller;

import com.ssu_database.core.dto.request.ProjectCreateRequest;
import com.ssu_database.core.dto.request.ProjectUpdateRequest;
import com.ssu_database.core.dto.response.ProjectResponse;
import com.ssu_database.core.service.ProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/workspaces/{workspaceId}/projects")
@RequiredArgsConstructor
public class ProjectController {
    private final ProjectService projectService;

    /**
     * C - 프로젝트 생성
     * POST /api/workspaces/{workspaceId}/projects
     */
    @PostMapping
    public ResponseEntity<ProjectResponse> createProject(
            Authentication authentication,
            @PathVariable String workspaceId,
            @Valid @RequestBody ProjectCreateRequest request) {

        String cognitoUserId = authentication.getName();

        ProjectResponse response = projectService.createProject(cognitoUserId, workspaceId, request); //
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * R - 워크스페이스의 모든 프로젝트 조회
     * GET /api/workspaces/{workspaceId}/projects
     */
    @GetMapping
    public ResponseEntity<List<ProjectResponse>> getProjects(
            Authentication authentication,
            @PathVariable String workspaceId) {

        String cognitoUserId = authentication.getName();

        List<ProjectResponse> response = projectService.getProjectsByWorkspace(cognitoUserId, workspaceId); //
        return ResponseEntity.ok(response);
    }

    /**
     * R - 특정 프로젝트 상세 조회
     * GET /api/workspaces/{workspaceId}/projects/{projectId}
     */
    @GetMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> getProject(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId) {

        String cognitoUserId = authentication.getName();

        ProjectResponse response = projectService.getProjectById(cognitoUserId, workspaceId, projectId); //
        return ResponseEntity.ok(response);
    }

    /**
     * U - 프로젝트 정보 수정
     * PUT /api/workspaces/{workspaceId}/projects/{projectId}
     */
    @PatchMapping("/{projectId}")
    public ResponseEntity<ProjectResponse> updateProject(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId,
            @Valid @RequestBody ProjectUpdateRequest request) {

        String cognitoUserId = authentication.getName();

        ProjectResponse response = projectService.updateProject(cognitoUserId, workspaceId, projectId, request); //
        return ResponseEntity.ok(response);
    }

    /**
     * D - 프로젝트 삭제
     * DELETE /api/workspaces/{workspaceId}/projects/{projectId}
     */
    @DeleteMapping("/{projectId}")
    public ResponseEntity<Void> deleteProject(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId) {

        String cognitoUserId = authentication.getName();

        projectService.deleteProject(cognitoUserId, workspaceId, projectId); //
        return ResponseEntity.noContent().build();
    }
}
