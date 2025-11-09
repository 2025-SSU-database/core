package com.ssu_database.core.controller;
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
     * U - 백로그 수정 (제목, 설명, 상태, 우선순위)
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




}
