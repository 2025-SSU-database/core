package com.ssu_database.core.service;

import com.ssu_database.core.dto.request.DocumentParticipantCreateRequest;
import com.ssu_database.core.dto.request.DocumentUpdateRequest;
import com.ssu_database.core.dto.response.DocumentResponse;

import java.util.List;

public interface DocumentService {
    /**
     * 문서 생성 (빈 문서 생성, S3 URL은 업데이트 시 설정)
     */
    DocumentResponse createDocument(String cognitoUserId, String workspaceId, Long projectId);

    /**
     * 문서 조회
     */
    DocumentResponse getDocument(String cognitoUserId, String workspaceId, Long projectId, String documentId);

    /**
     * 프로젝트의 모든 문서 조회
     */
    List<DocumentResponse> getDocumentsByProject(String cognitoUserId, String workspaceId, Long projectId);

    /**
     * 문서 수정
     */
    DocumentResponse updateDocument(String cognitoUserId, String workspaceId, Long projectId, String documentId, DocumentUpdateRequest request);

    /**
     * 문서 삭제
     */
    void deleteDocument(String cognitoUserId, String workspaceId, Long projectId, String documentId);

    /**
     * 문서 참여자 등록
     */
    DocumentResponse addParticipant(String cognitoUserId, String workspaceId, Long projectId, String documentId, DocumentParticipantCreateRequest request);

    /**
     * 문서 참여자 삭제
     */
    DocumentResponse removeParticipant(String cognitoUserId, String workspaceId, Long projectId, String documentId, Long userId);

    /**
     * 문서 내용 업데이트 (실시간 공동작업용)
     */
    DocumentResponse updateContent(String cognitoUserId, String workspaceId, Long projectId, String documentId, String content);
}