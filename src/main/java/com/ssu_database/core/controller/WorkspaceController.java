package com.ssu_database.core.controller;

import com.ssu_database.core.dto.request.WorkspaceCreateRequest;
import com.ssu_database.core.dto.request.WorkspaceInviteRequest;
import com.ssu_database.core.dto.request.WorkspaceMemberUpdateRoleRequest;
import com.ssu_database.core.dto.request.WorkspaceUpdateRequest;
import com.ssu_database.core.dto.response.WorkspaceMemberResponse;
import com.ssu_database.core.dto.response.WorkspaceResponse;
import com.ssu_database.core.service.WorkspaceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/workspaces")
@RequiredArgsConstructor
public class WorkspaceController {

    private final WorkspaceService workspaceService;



    /**
     * 워크스페이스 생성
     * POST /api/workspaces
     *
     *
     * 현재는 임시로 요청 헤더에서 userId를 받음
     */
    @PostMapping
    public ResponseEntity<WorkspaceResponse> createWorkspace(
            Authentication authentication,  // TODO: JWT 토큰에서 추출하도록 변경
            @Valid @RequestBody WorkspaceCreateRequest request) {

        String cognitoUserId = authentication.getName();

        WorkspaceResponse response = workspaceService.create(cognitoUserId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * 워크스페이스 ID로 조회
     * GET /api/workspaces/{workspaceId}
     */
    @GetMapping("/{workspaceId}")
    public ResponseEntity<WorkspaceResponse> getWorkspace(
            @PathVariable String workspaceId) {
        return ResponseEntity.ok(workspaceService.findById(workspaceId));
    }

    /**
     * 사용자가 속한 워크스페이스 목록 조회
     * GET /api/workspaces/my
     *
     *
     */
    @GetMapping("/my")
    public ResponseEntity<List<WorkspaceResponse>> getMyWorkspaces(
            Authentication authentication) {

        String cognitoUserId = authentication.getName();
        return ResponseEntity.ok(workspaceService.getUserWorkspaces(cognitoUserId));
    }

    /**
     * 워크스페이스 삭제 (OWNER만 가능)
     * DELETE /api/workspaces/{workspaceId}
     */
    @DeleteMapping("/{workspaceId}")
    public ResponseEntity<Void> deleteWorkspace(
            @PathVariable String workspaceId,
            Authentication authentication) {

        String cognitoUserId = authentication.getName();

        workspaceService.delete(workspaceId, cognitoUserId);
        return ResponseEntity.noContent().build();
    }

    // 워크스페이스 정보 수정 (이름 변경 등), Owner, Admin 가능
    @PatchMapping("/{workspaceId}")
    public ResponseEntity<WorkspaceResponse> updateWorkspace(
            Authentication authentication,
            @PathVariable String workspaceId,
            @Valid @RequestBody WorkspaceUpdateRequest request) {

        String cognitoUserId = authentication.getName();

        WorkspaceResponse response = workspaceService.updateWorkspace(cognitoUserId, workspaceId, request);
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{workspaceId}/members")
    public ResponseEntity<WorkspaceMemberResponse> inviteMember(
            Authentication authentication,
            @PathVariable String workspaceId,
            @Valid @RequestBody WorkspaceInviteRequest request) {

        String cognitoUserId = authentication.getName();

        WorkspaceMemberResponse response = workspaceService.inviteMember(cognitoUserId, workspaceId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * 워크스페이스 멤버 목록 조회
     * GET /api/workspaces/{workspaceId}/members
     */
    @GetMapping("/{workspaceId}/members")
    public ResponseEntity<List<WorkspaceMemberResponse>> getMembers(
            Authentication authentication,
            @PathVariable String workspaceId) {

        String cognitoUserId = authentication.getName();
        List<WorkspaceMemberResponse> members = workspaceService.getMembers(cognitoUserId, workspaceId);
        return ResponseEntity.ok(members);
    }

    /**
     * 워크스페이스 멤버 삭제
     * DELETE /api/workspaces/{workspaceId}/members/{memberId}
     */
    @DeleteMapping("/{workspaceId}/members/{memberId}")
    public ResponseEntity<Void> removeMember(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long memberId) {

        String cognitoUserId = authentication.getName();
        workspaceService.removeMember(cognitoUserId, workspaceId, memberId);
        return ResponseEntity.noContent().build();
    }

    /**
     * 워크스페이스 멤버 권한 변경 (OWNER만 가능)
     * PATCH /api/workspaces/{workspaceId}/members/{memberId}/role
     */
    @PatchMapping("/{workspaceId}/members/{memberId}/role")
    public ResponseEntity<WorkspaceMemberResponse> updateMemberRole(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long memberId,
            @Valid @RequestBody WorkspaceMemberUpdateRoleRequest request) {

        String cognitoUserId = authentication.getName();

        WorkspaceMemberResponse response = workspaceService.updateMemberRole(cognitoUserId, workspaceId, memberId, request);
        return ResponseEntity.ok(response);
    }
}

