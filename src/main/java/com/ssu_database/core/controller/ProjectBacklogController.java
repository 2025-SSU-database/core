package com.ssu_database.core.controller;

import com.ssu_database.core.dto.request.BacklogAssigneeRequest;
import com.ssu_database.core.dto.request.BacklogCreateRequest;
import com.ssu_database.core.dto.request.BacklogUpdateRequest;
import com.ssu_database.core.dto.response.BacklogResponse;
import com.ssu_database.core.service.BacklogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/workspaces/{workspaceId}/projects/{projectId}/backlogs")
@RequiredArgsConstructor
public class ProjectBacklogController {

    private final BacklogService backlogService;

    /**
     * 프로젝트 레벨에서 백로그 생성
     */
    @PostMapping
    public ResponseEntity<BacklogResponse> createBacklogForProject(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId,
            @Valid @RequestBody BacklogCreateRequest request
    ) {
        String cognitoUserId = authentication.getName();
        BacklogResponse response = backlogService.createForProject(cognitoUserId, workspaceId, projectId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * 프로젝트의 모든 백로그 조회 (멤버 이상 가능)
     */
    @GetMapping
    public ResponseEntity<List<BacklogResponse>> getAllBacklogsForProject(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId
    ) {
        String cognitoUserId = authentication.getName();
        List<BacklogResponse> response = backlogService.findAllByProject(cognitoUserId, workspaceId, projectId);
        return ResponseEntity.ok(response);
    }

    /**
     * 프로젝트 레벨에서 특정 백로그 상세 조회 (멤버 이상 가능)
     */
    @GetMapping("/{backlogId}")
    public ResponseEntity<BacklogResponse> getBacklogByIdForProject(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long backlogId
    ) {
        String cognitoUserId = authentication.getName();
        BacklogResponse response = backlogService.findByIdForProject(cognitoUserId, workspaceId, projectId, backlogId);
        return ResponseEntity.ok(response);
    }

    /**
     * 프로젝트 레벨에서 백로그 수정 (멤버 이상 가능)
     * - 제목, 설명, 우선순위, 상태 수정
     * - 스프린트 할당/해제 가능:
     *   * sprintId: 양수 → 해당 스프린트에 할당
     *   * sprintId: 0 → 스프린트 할당 해제 (프로젝트 백로그로)
     *   * sprintId: null → 스프린트 변경 안 함
     */
    @PatchMapping("/{backlogId}")
    public ResponseEntity<BacklogResponse> updateBacklogForProject(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long backlogId,
            @Valid @RequestBody BacklogUpdateRequest request
    ) {
        String cognitoUserId = authentication.getName();
        BacklogResponse response = backlogService.updateDetailsForProject(cognitoUserId, workspaceId, projectId, backlogId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * 프로젝트 레벨에서 백로그 삭제 (ADMIN 이상만 가능)
     */
    @DeleteMapping("/{backlogId}")
    public ResponseEntity<Void> deleteBacklogForProject(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long backlogId
    ) {
        String cognitoUserId = authentication.getName();
        backlogService.deleteForProject(cognitoUserId, workspaceId, projectId, backlogId);
        return ResponseEntity.noContent().build();
    }

    /**
     * 프로젝트 레벨에서 백로그에 담당자 추가 (ADMIN 이상만 가능)
     */
    @PostMapping("/{backlogId}/assignees")
    public ResponseEntity<BacklogResponse> addAssigneesForProject(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long backlogId,
            @Valid @RequestBody BacklogAssigneeRequest request
    ) {
        String cognitoUserId = authentication.getName();
        BacklogResponse response = backlogService.addAssigneesForProject(cognitoUserId, workspaceId, projectId, backlogId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * 프로젝트 레벨에서 백로그에서 담당자 제거 (ADMIN 이상만 가능)
     */
    @DeleteMapping("/{backlogId}/assignees/{userId}")
    public ResponseEntity<BacklogResponse> removeAssigneeForProject(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long backlogId,
            @PathVariable Long userId
    ) {
        String cognitoUserId = authentication.getName();
        BacklogResponse response = backlogService.removeAssigneeForProject(cognitoUserId, workspaceId, projectId, backlogId, userId);
        return ResponseEntity.ok(response);
    }
}

