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
@RequestMapping("/workspaces/{workspaceId}/projects/{projectId}/sprints/{sprintId}/backlogs")
@RequiredArgsConstructor
public class BacklogController {

    private final BacklogService backlogService;

    @PostMapping
    public ResponseEntity<BacklogResponse> createBacklog(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long sprintId,
            @Valid @RequestBody BacklogCreateRequest request) {

        String cognitoUserId = authentication.getName();

        BacklogResponse response = backlogService.create(cognitoUserId, workspaceId, projectId, sprintId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<BacklogResponse>> getBacklogsBySprint(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long sprintId) {

        String cognitoUserId = authentication.getName();
        List<BacklogResponse> response = backlogService.findAllBySprint(cognitoUserId, workspaceId, projectId, sprintId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{backlogId}")
    public ResponseEntity<BacklogResponse> getBacklogById(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long sprintId,
            @PathVariable Long backlogId) {

        String cognitoUserId = authentication.getName();

        BacklogResponse response = backlogService.findById(cognitoUserId, workspaceId, projectId, sprintId, backlogId);
        return ResponseEntity.ok(response);
    }

    /**
     * 백로그 수정 (제목, 설명, 상태, 우선순위, 스프린트 재할당)
     * - 멤버 이상 가능
     * - 스프린트 재할당/해제 가능:
     *   * sprintId: 양수 → 다른 스프린트로 이동
     *   * sprintId: 0 → 스프린트 할당 해제 (프로젝트 백로그로)
     *   * sprintId: null → 스프린트 변경 안 함
     */
    @PatchMapping("/{backlogId}")
    public ResponseEntity<BacklogResponse> updateBacklogDetails(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long sprintId,
            @PathVariable Long backlogId,
            @RequestBody BacklogUpdateRequest request) {

        String cognitoUserId = authentication.getName();

        BacklogResponse response = backlogService.updateDetails(cognitoUserId, workspaceId, projectId, sprintId, backlogId, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{backlogId}")
    public ResponseEntity<Void> deleteBacklog(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long sprintId,
            @PathVariable Long backlogId) {

        String cognitoUserId = authentication.getName();

        backlogService.delete(cognitoUserId, workspaceId, projectId, sprintId, backlogId);
        return ResponseEntity.noContent().build();
    }

    /**
     * 백로그에 담당자 추가
     */
    @PostMapping("/{backlogId}/assignees")
    public ResponseEntity<BacklogResponse> addAssignees(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long sprintId,
            @PathVariable Long backlogId,
            @Valid @RequestBody BacklogAssigneeRequest request) {

        String cognitoUserId = authentication.getName();
        BacklogResponse response = backlogService.addAssignees(cognitoUserId, workspaceId, projectId, sprintId, backlogId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * 백로그에서 담당자 제거
     */
    @DeleteMapping("/{backlogId}/assignees/{userId}")
    public ResponseEntity<BacklogResponse> removeAssignee(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long sprintId,
            @PathVariable Long backlogId,
            @PathVariable Long userId) {

        String cognitoUserId = authentication.getName();
        BacklogResponse response = backlogService.removeAssignee(cognitoUserId, workspaceId, projectId, sprintId, backlogId, userId);
        return ResponseEntity.ok(response);
    }

}
