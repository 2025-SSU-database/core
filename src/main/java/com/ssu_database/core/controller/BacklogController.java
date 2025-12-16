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

/**
 * 백로그 컨트롤러
 * 프로젝트 레벨에서 백로그를 관리합니다.
 * 스프린트별 필터링은 쿼리 파라미터로 지원합니다.
 */
@RestController
@RequestMapping("/workspaces/{workspaceId}/projects/{projectId}/backlogs")
@RequiredArgsConstructor
public class BacklogController {

    private final BacklogService backlogService;

    /**
     * 백로그 생성
     * 요청 본문에 sprintId를 포함하면 해당 스프린트에 할당, 없으면 프로젝트 백로그로 생성
     * 권한: MEMBER 이상
     */
    @PostMapping
    public ResponseEntity<BacklogResponse> createBacklog(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId,
            @Valid @RequestBody BacklogCreateRequest request
    ) {
        String cognitoUserId = authentication.getName();
        BacklogResponse response = backlogService.create(cognitoUserId, workspaceId, projectId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * 백로그 목록 조회
     * 쿼리 파라미터 sprintId로 특정 스프린트의 백로그만 필터링 가능
     * 권한: MEMBER 이상
     */
    @GetMapping
    public ResponseEntity<List<BacklogResponse>> getAllBacklogs(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId,
            @RequestParam(required = false) Long sprintId
    ) {
        String cognitoUserId = authentication.getName();
        List<BacklogResponse> response = backlogService.findAll(cognitoUserId, workspaceId, projectId, sprintId);
        return ResponseEntity.ok(response);
    }

    /**
     * 백로그 상세 조회
     * 권한: MEMBER 이상
     */
    @GetMapping("/{backlogId}")
    public ResponseEntity<BacklogResponse> getBacklogById(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long backlogId
    ) {
        String cognitoUserId = authentication.getName();
        BacklogResponse response = backlogService.findById(cognitoUserId, workspaceId, projectId, backlogId);
        return ResponseEntity.ok(response);
    }

    /**
     * 백로그 수정
     * 제목, 설명, 우선순위, 상태 수정 및 스프린트 할당/해제 가능
     * - sprintId: 양수 → 해당 스프린트에 할당
     * - sprintId: 0 → 스프린트 할당 해제 (프로젝트 백로그로)
     * - sprintId: null → 스프린트 변경 안 함
     * 권한: MEMBER 이상
     */
    @PatchMapping("/{backlogId}")
    public ResponseEntity<BacklogResponse> updateBacklog(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long backlogId,
            @Valid @RequestBody BacklogUpdateRequest request
    ) {
        String cognitoUserId = authentication.getName();
        BacklogResponse response = backlogService.update(cognitoUserId, workspaceId, projectId, backlogId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * 백로그 삭제
     * 권한: ADMIN 이상
     */
    @DeleteMapping("/{backlogId}")
    public ResponseEntity<Void> deleteBacklog(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long backlogId
    ) {
        String cognitoUserId = authentication.getName();
        backlogService.delete(cognitoUserId, workspaceId, projectId, backlogId);
        return ResponseEntity.noContent().build();
    }

    /**
     * 백로그에 담당자 추가
     * 권한: ADMIN 이상
     */
    @PostMapping("/{backlogId}/assignees")
    public ResponseEntity<BacklogResponse> addAssignees(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long backlogId,
            @Valid @RequestBody BacklogAssigneeRequest request
    ) {
        String cognitoUserId = authentication.getName();
        BacklogResponse response = backlogService.addAssignees(cognitoUserId, workspaceId, projectId, backlogId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * 백로그에서 담당자 제거
     * 권한: ADMIN 이상
     */
    @DeleteMapping("/{backlogId}/assignees/{userId}")
    public ResponseEntity<BacklogResponse> removeAssignee(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long backlogId,
            @PathVariable Long userId
    ) {
        String cognitoUserId = authentication.getName();
        BacklogResponse response = backlogService.removeAssignee(cognitoUserId, workspaceId, projectId, backlogId, userId);
        return ResponseEntity.ok(response);
    }
}



