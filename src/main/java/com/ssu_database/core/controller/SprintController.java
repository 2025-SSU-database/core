package com.ssu_database.core.controller;

import com.ssu_database.core.dto.request.SprintCreateRequest;
import com.ssu_database.core.dto.request.SprintUpdateRequest;
import com.ssu_database.core.dto.response.SprintResponse;
import com.ssu_database.core.service.SprintService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/workspaces/{workspaceId}/projects/{projectId}/sprints")
@RequiredArgsConstructor
public class SprintController {

    private final SprintService sprintService;

    // 1. 스프린트 생성
    @PostMapping
    public ResponseEntity<SprintResponse> createSprint(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId,
            @Valid @RequestBody SprintCreateRequest request) {

        String cognitoUserId = authentication.getName();

        SprintResponse response = sprintService.create(cognitoUserId, workspaceId, projectId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 2. 해당 프로젝트의 모든 스프린트 조회
    @GetMapping
    public ResponseEntity<List<SprintResponse>> getSprintsByProject(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId) {

        String cognitoUserId = authentication.getName();

        List<SprintResponse> responses = sprintService.findAllByProject(cognitoUserId,workspaceId, projectId);
        return ResponseEntity.ok(responses);
    }

    // 3. 특정 스프린트 상세 조회
    @GetMapping("/{sprintId}")
    public ResponseEntity<SprintResponse> getSprintById(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long sprintId) {

        String cognitoUserId = authentication.getName();

        SprintResponse response = sprintService.findById(cognitoUserId,workspaceId, projectId, sprintId);
        return ResponseEntity.ok(response);
    }

    // 4. 특정 스프린트 수정
    @PatchMapping("/{sprintId}") // 부분 수정이므로 PATCH 사용
    public ResponseEntity<SprintResponse> updateSprint(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long sprintId,
            @Valid @RequestBody SprintUpdateRequest request) {

        String cognitoUserId = authentication.getName();

        SprintResponse response = sprintService.update(cognitoUserId, workspaceId, projectId, sprintId, request);
        return ResponseEntity.ok(response);
    }

    // 5. 특정 스프린트 삭제
    @DeleteMapping("/{sprintId}")
    public ResponseEntity<Void> deleteSprint(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId,
            @PathVariable Long sprintId) {

        String cognitoUserId = authentication.getName();

        sprintService.delete(cognitoUserId, workspaceId, projectId, sprintId);
        return ResponseEntity.noContent().build();
    }
}