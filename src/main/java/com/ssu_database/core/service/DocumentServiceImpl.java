package com.ssu_database.core.service;

import com.ssu_database.core.domain.Document;
import com.ssu_database.core.domain.DocumentParticipant;
import com.ssu_database.core.domain.DocumentProject;
import com.ssu_database.core.domain.Project;
import com.ssu_database.core.domain.User;
import com.ssu_database.core.dto.request.DocumentParticipantCreateRequest;
import com.ssu_database.core.dto.request.DocumentUpdateRequest;
import com.ssu_database.core.dto.response.DocumentResponse;
import com.ssu_database.core.exception.ErrorCode;
import com.ssu_database.core.exception.custom.AccessDeniedException;
import com.ssu_database.core.exception.custom.EntityNotFoundException;
import com.ssu_database.core.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DocumentServiceImpl implements DocumentService {

    private final DocumentRepository documentRepository;
    private final DocumentParticipantRepository documentParticipantRepository;
    private final DocumentProjectRepository documentProjectRepository;
    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final ProjectMemberRepository projectMemberRepository;
    private final S3Service s3Service;

    /**
     * 문서 생성 (서버에서 S3에 빈 파일 생성 후 URL 반환)
     * 실시간 공동작업을 위해 문서 생성 즉시 편집 가능한 상태로 만듭니다.
     */
    @Override
    @Transactional
    public DocumentResponse createDocument(String cognitoUserId, String workspaceId, Long projectId) {
        log.info("문서 생성 요청: projectId={}", projectId);

        // 1. 요청자 조회
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 2. 프로젝트 조회 및 계층 검증
        Project project = findProjectAndCheckHierarchy(workspaceId, projectId);

        // 3. 권한 확인 (프로젝트 멤버인지)
        checkProjectMembership(requestUser, project);

        // 4. 문서 ID 생성
        String documentId = UUID.randomUUID().toString();

        // 5. S3에 빈 문서 파일 생성 및 URL 획득
        String s3Url = s3Service.createEmptyDocument(documentId);

        // 6. 문서 엔티티 생성 (S3 URL 포함, 빈 내용)
        Document document = new Document();
        document.setId(documentId);
        document.setUrl(s3Url); // S3 URL 설정 (백업용)
        document.setContent("{}"); // 빈 JSON 문서 내용
        document.setStatus(0); // 기본 상태

        Document savedDocument = documentRepository.save(document);

        // 7. DocumentProject 관계 생성
        DocumentProject documentProject = DocumentProject.builder()
                .document(savedDocument)
                .project(project)
                .build();
        documentProjectRepository.save(documentProject);

        log.info("문서 생성 완료: documentId={}, projectId={}, s3Url={}", savedDocument.getId(), projectId, s3Url);

        return DocumentResponse.from(savedDocument, projectId);
    }

    /**
     * 문서 조회
     */
    @Override
    public DocumentResponse getDocument(String cognitoUserId, String workspaceId, Long projectId, String documentId) {
        log.debug("문서 상세 조회: documentId={}", documentId);

        // 1. 요청자 조회
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 2. 문서 조회 및 전체 계층 검증
        Document document = findDocumentAndCheckHierarchy(workspaceId, projectId, documentId);

        // 3. 권한 확인 (프로젝트 멤버인지)
        Project project = findProjectAndCheckHierarchy(workspaceId, projectId);
        checkProjectMembership(requestUser, project);

        return DocumentResponse.from(document, projectId);
    }

    /**
     * 프로젝트의 모든 문서 조회
     */
    @Override
    public List<DocumentResponse> getDocumentsByProject(String cognitoUserId, String workspaceId, Long projectId) {
        log.debug("프로젝트 문서 목록 조회: projectId={}", projectId);

        // 1. 요청자 조회
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 2. 프로젝트 조회 및 계층 검증
        Project project = findProjectAndCheckHierarchy(workspaceId, projectId);

        // 3. 권한 확인 (프로젝트 멤버인지)
        checkProjectMembership(requestUser, project);

        // 4. 문서 조회 (DocumentProject를 통해)
        List<DocumentProject> documentProjects = documentProjectRepository.findByProjectId(projectId);
        List<Document> documents = documentProjects.stream()
                .map(DocumentProject::getDocument)
                .collect(Collectors.toList());

        return documents.stream()
                .map(doc -> DocumentResponse.from(doc, projectId))
                .collect(Collectors.toList());
    }

    /**
     * 문서 수정
     */
    @Override
    @Transactional
    public DocumentResponse updateDocument(String cognitoUserId, String workspaceId, Long projectId, String documentId, DocumentUpdateRequest request) {
        log.info("문서 수정 요청: documentId={}", documentId);

        // 1. 요청자 조회
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 2. 문서 조회 및 전체 계층 검증
        Document document = findDocumentAndCheckHierarchy(workspaceId, projectId, documentId);

        // 3. 권한 확인 (프로젝트 멤버인지)
        Project project = findProjectAndCheckHierarchy(workspaceId, projectId);
        checkProjectMembership(requestUser, project);

        // 4. 부분 업데이트 로직
        if (request.getUrl() != null) {
            document.setUrl(request.getUrl());
        }
        if (request.getStatus() != null) {
            document.setStatus(request.getStatus());
        }

        log.info("문서 수정 완료: documentId={}", documentId);

        return DocumentResponse.from(document, projectId);
    }

    /**
     * 문서 삭제
     */
    @Override
    @Transactional
    public void deleteDocument(String cognitoUserId, String workspaceId, Long projectId, String documentId) {
        log.info("문서 삭제 요청: documentId={}", documentId);

        // 1. 요청자 조회
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 2. 문서 조회 및 전체 계층 검증
        Document document = findDocumentAndCheckHierarchy(workspaceId, projectId, documentId);

        // 3. 권한 확인 (프로젝트 멤버인지)
        Project project = findProjectAndCheckHierarchy(workspaceId, projectId);
        checkProjectMembership(requestUser, project);

        // 4. S3에서 문서 파일 삭제
        s3Service.deleteDocument(documentId);

        // 5. 참여자 삭제 (Cascade가 없으므로 수동 삭제)
        List<DocumentParticipant> participants = documentParticipantRepository.findByDocumentId(documentId);
        documentParticipantRepository.deleteAll(participants);

        // 6. DocumentProject 관계 삭제
        List<DocumentProject> documentProjects = documentProjectRepository.findByDocumentId(documentId);
        documentProjectRepository.deleteAll(documentProjects);

        // 7. 문서 삭제
        documentRepository.delete(document);
        log.info("문서 삭제 완료: documentId={}", documentId);
    }

    /**
     * 문서 참여자 등록
     */
    @Override
    @Transactional
    public DocumentResponse addParticipant(String cognitoUserId, String workspaceId, Long projectId, String documentId, DocumentParticipantCreateRequest request) {
        log.info("문서 참여자 등록 요청: documentId={}, userId={}", documentId, request.getUserId());

        // 1. 요청자 조회
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 2. 문서 조회 및 전체 계층 검증
        Document document = findDocumentAndCheckHierarchy(workspaceId, projectId, documentId);

        // 3. 권한 확인 (프로젝트 멤버인지)
        Project project = findProjectAndCheckHierarchy(workspaceId, projectId);
        checkProjectMembership(requestUser, project);

        // 4. 참여자로 추가할 사용자 조회
        User participantUser = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.USER_NOT_FOUND));

        // 5. 이미 참여자인지 확인
        boolean alreadyParticipant = documentParticipantRepository.existsByDocumentIdAndUserId(documentId, request.getUserId());
        if (alreadyParticipant) {
            log.warn("이미 참여자로 등록된 사용자: documentId={}, userId={}", documentId, request.getUserId());
            throw new AccessDeniedException(ErrorCode.DUPLICATE_ENTITY, "이미 참여자로 등록된 사용자입니다.");
        }

        // 6. 참여자 엔티티 생성
        DocumentParticipant participant = DocumentParticipant.builder()
                .document(document)
                .user(participantUser)
                .build();

        documentParticipantRepository.save(participant);
        log.info("문서 참여자 등록 완료: documentId={}, userId={}", documentId, request.getUserId());

        // 7. 업데이트된 문서 반환
        Document updatedDocument = documentRepository.findById(documentId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.DOCUMENT_NOT_FOUND));
        return DocumentResponse.from(updatedDocument, projectId);
    }

    /**
     * 문서 참여자 삭제
     */
    @Override
    @Transactional
    public DocumentResponse removeParticipant(String cognitoUserId, String workspaceId, Long projectId, String documentId, Long userId) {
        log.info("문서 참여자 삭제 요청: documentId={}, userId={}", documentId, userId);

        // 1. 요청자 조회
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 2. 문서 조회 및 전체 계층 검증
        Document document = findDocumentAndCheckHierarchy(workspaceId, projectId, documentId);

        // 3. 권한 확인 (프로젝트 멤버인지)
        Project project = findProjectAndCheckHierarchy(workspaceId, projectId);
        checkProjectMembership(requestUser, project);

        // 4. 참여자 조회
        DocumentParticipant participant = documentParticipantRepository.findByDocumentIdAndUserId(documentId, userId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.DOCUMENT_ACCESS_DENIED, "참여자를 찾을 수 없습니다."));

        // 5. 참여자 삭제
        documentParticipantRepository.delete(participant);
        log.info("문서 참여자 삭제 완료: documentId={}, userId={}", documentId, userId);

        // 6. 업데이트된 문서 반환
        Document updatedDocument = documentRepository.findById(documentId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.DOCUMENT_NOT_FOUND));
        return DocumentResponse.from(updatedDocument, projectId);
    }

    /**
     * 문서 내용 업데이트 (실시간 공동작업용)
     * 프론트엔드에서 문서 내용을 변경할 때 사용합니다.
     * 나중에 WebSocket을 통해 실시간 동기화를 구현할 수 있습니다.
     */
    @Override
    @Transactional
    public DocumentResponse updateContent(String cognitoUserId, String workspaceId, Long projectId, String documentId, String content) {
        log.info("문서 내용 업데이트 요청: documentId={}", documentId);

        // 1. 요청자 조회
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 2. 문서 조회 및 전체 계층 검증
        Document document = findDocumentAndCheckHierarchy(workspaceId, projectId, documentId);

        // 3. 권한 확인 (프로젝트 멤버인지)
        Project project = findProjectAndCheckHierarchy(workspaceId, projectId);
        checkProjectMembership(requestUser, project);

        // 4. 문서 내용 업데이트
        document.setContent(content);

        // 5. S3에 백업 (비동기로 처리하는 것이 좋음)
        // TODO: 비동기로 S3에 백업 업로드
        // s3Service.uploadDocument(documentId, content);

        log.info("문서 내용 업데이트 완료: documentId={}", documentId);

        return DocumentResponse.from(document, projectId);
    }

    //----------헬퍼 메서드-----------

    /**
     * 사용자 조회 메서드
     */
    private User findByCognitoUserIdInternal(String cognitoUserId) {
        return userRepository.findByCognitoUserId(cognitoUserId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.USER_NOT_FOUND, "사용자 정보를 찾을 수 없습니다."));
    }

    /**
     * 프로젝트를 조회하면서, 요청된 workspaceId와 일치하는지 검증
     */
    private Project findProjectAndCheckHierarchy(String workspaceId, Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.PROJECT_NOT_FOUND));

        if (!project.getWorkspace().getId().equals(workspaceId)) {
            log.warn("워크스페이스 ID 불일치: requestedWorkspaceId={}, actualWorkspaceId={}",
                    workspaceId, project.getWorkspace().getId());
            throw new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND);
        }
        return project;
    }

    /**
     * 요청자가 해당 프로젝트의 멤버인지 검증
     */
    private void checkProjectMembership(User user, Project project) {
        if (!projectMemberRepository.existsByUserAndProjectAndLeftAtIsNull(user, project)) {
            throw new AccessDeniedException(ErrorCode.ACCESS_DENIED, "이 프로젝트의 멤버가 아닙니다.");
        }
    }

    /**
     * 문서를 조회하면서, 요청된 workspaceId/projectId와 일치하는지 검증
     */
    private Document findDocumentAndCheckHierarchy(String workspaceId, Long projectId, String documentId) {
        // 1. 문서 ID로 조회
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.DOCUMENT_NOT_FOUND));

        // 2. DocumentProject 관계 확인
        DocumentProject documentProject = documentProjectRepository.findByDocumentIdAndProjectId(documentId, projectId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.DOCUMENT_NOT_FOUND, "문서가 해당 프로젝트에 연결되어 있지 않습니다."));

        // 3. 프로젝트 ID 검증
        if (!documentProject.getProject().getId().equals(projectId)) {
            log.warn("프로젝트 ID 불일치: documentId={}는 projectId={} 소속이 아님 (요청: {})",
                    documentId, documentProject.getProject().getId(), projectId);
            throw new EntityNotFoundException(ErrorCode.PROJECT_NOT_FOUND);
        }

        // 4. 워크스페이스 ID 검증
        if (!documentProject.getProject().getWorkspace().getId().equals(workspaceId)) {
            log.warn("워크스페이스 ID 불일치: documentId={}는 workspaceId={} 소속이 아님 (요청: {})",
                    documentId, documentProject.getProject().getWorkspace().getId(), workspaceId);
            throw new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND);
        }

        return document;
    }
}
