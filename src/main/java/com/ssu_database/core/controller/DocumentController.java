package com.ssu_database.core.controller;

import com.ssu_database.core.dto.request.DocumentContentUpdateRequest;
import com.ssu_database.core.dto.request.DocumentParticipantCreateRequest;
import com.ssu_database.core.dto.request.DocumentUpdateRequest;
import com.ssu_database.core.dto.response.DocumentResponse;
import com.ssu_database.core.service.DocumentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/workspaces/{workspaceId}/projects/{projectId}/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    /**
     * C - 문서 생성 (서버에서 S3에 빈 파일 생성 후 URL 반환)
     * 실시간 공동작업을 위해 문서 생성 즉시 편집 가능한 상태로 만듭니다.
     * POST /api/workspaces/{workspaceId}/projects/{projectId}/documents
     */
    @PostMapping
    public ResponseEntity<DocumentResponse> createDocument(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId) {

        String cognitoUserId = authentication.getName();

        DocumentResponse response = documentService.createDocument(cognitoUserId, workspaceId, projectId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * R - 프로젝트의 모든 문서 조회
     * GET /api/workspaces/{workspaceId}/projects/{projectId}/documents
     */
    @GetMapping
    public ResponseEntity<List<DocumentResponse>> getDocumentsByProject(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId) {

        String cognitoUserId = authentication.getName();

        List<DocumentResponse> response = documentService.getDocumentsByProject(cognitoUserId, workspaceId, projectId);
        return ResponseEntity.ok(response);
    }

    /**
     * D - 문서 삭제
     * DELETE /api/workspaces/{workspaceId}/projects/{projectId}/documents/{documentId}
     */
    @DeleteMapping("/{documentId}")
    public ResponseEntity<Void> deleteDocument(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId,
            @PathVariable String documentId) {

        String cognitoUserId = authentication.getName();

        documentService.deleteDocument(cognitoUserId, workspaceId, projectId, documentId);
        return ResponseEntity.noContent().build();
    }

    /**
     * 문서 참여자 등록
     * POST /api/workspaces/{workspaceId}/projects/{projectId}/documents/{documentId}/participants
     */
    @PostMapping("/{documentId}/participants")
    public ResponseEntity<DocumentResponse> addParticipant(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId,
            @PathVariable String documentId,
            @Valid @RequestBody DocumentParticipantCreateRequest request) {

        String cognitoUserId = authentication.getName();

        DocumentResponse response = documentService.addParticipant(cognitoUserId, workspaceId, projectId, documentId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * 문서 참여자 삭제
     * DELETE /api/workspaces/{workspaceId}/projects/{projectId}/documents/{documentId}/participants/{userId}
     */
    @DeleteMapping("/{documentId}/participants/{userId}")
    public ResponseEntity<DocumentResponse> removeParticipant(
            Authentication authentication,
            @PathVariable String workspaceId,
            @PathVariable Long projectId,
            @PathVariable String documentId,
            @PathVariable Long userId) {

        String cognitoUserId = authentication.getName();

        DocumentResponse response = documentService.removeParticipant(cognitoUserId, workspaceId, projectId, documentId, userId);
        return ResponseEntity.ok(response);
    }
}
