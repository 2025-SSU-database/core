package com.ssu_database.core.service;

import com.ssu_database.core.domain.Backlog;
import com.ssu_database.core.domain.Project;
import com.ssu_database.core.domain.Sprint;
import com.ssu_database.core.domain.User;
import com.ssu_database.core.dto.request.BacklogCreateRequest;
import com.ssu_database.core.dto.request.BacklogUpdateRequest;
import com.ssu_database.core.dto.response.BacklogResponse;
import com.ssu_database.core.exception.BusinessException;
import com.ssu_database.core.exception.ErrorCode;
import com.ssu_database.core.exception.custom.AccessDeniedException;
import com.ssu_database.core.exception.custom.EntityNotFoundException;
import com.ssu_database.core.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BacklogServiceImpl implements BacklogService {

    private final BacklogRepository backlogRepository;
    private final UserRepository userRepository;
    private final SprintRepository sprintRepository;
    private final ProjectMemberRepository projectMemberRepository;

    @Override
    @Transactional
    public BacklogResponse create(String cognitoUserId, String workspaceId, Long projectId, Long sprintId, BacklogCreateRequest request) {
        log.info("백로그 생성 요청: sprintId={}, title={}", sprintId, request.getTitle());

        // 1. 요청자 조회
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 2. 스프린트 조회 및 계층 검증 (workspaceId, projectId, sprintId가 유효하고 연결되어 있는지)
        Sprint sprint = findSprintAndCheckHierarchy(workspaceId, projectId, sprintId);
        Project project = sprint.getProject(); //

        // 3. 권한 확인 (프로젝트 멤버인지)
        checkProjectMembership(requestUser, project);

        // 4. 백로그 엔티티 생성
        Backlog backlog = Backlog.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(request.getPriority())
                .assignedSprint(sprint)     // (nullable = false)
                .project(project)           // (nullable = false)
                .createdBy(requestUser)     // (nullable = false)
                .status(Backlog.BacklogStatus.TODO) // (기본값)
                .build();

        Backlog savedBacklog = backlogRepository.save(backlog);
        log.info("백로그 생성 완료: backlogId={}, sprintId={}", savedBacklog.getId(), sprintId);

        return BacklogResponse.from(savedBacklog);
    }

    /**
        특정 스프린트의 모든 백로그 조회
     */
    @Override
    public List<BacklogResponse> findAllBySprint(String cognitoUserId, String workspaceId, Long projectId, Long sprintId) {
        log.debug("스프린트 백로그 목록 조회: sprintId={}", sprintId);

        // 1. 요청자 조회
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 2. 스프린트 조회 및 계층 검증
        Sprint sprint = findSprintAndCheckHierarchy(workspaceId, projectId, sprintId);

        // 3. 권한 확인 (프로젝트 멤버인지)
        checkProjectMembership(requestUser, sprint.getProject());

        // 4. 백로그 조회
        List<Backlog> backlogs = backlogRepository.findAllByAssignedSprintId(sprintId); //

        return backlogs.stream()
                .map(BacklogResponse::from)
                .collect(Collectors.toList());
    }

    /**
     * 특정 백로그 상세 조회
     */
    @Override
    public BacklogResponse findById(String cognitoUserId, String workspaceId, Long projectId, Long sprintId, Long backlogId) {
        log.debug("백로그 상세 조회: backlogId={}", backlogId);

        // 1. 요청자 조회
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 2. 백로그 조회 및 전체 계층 검증 (workspace, project, sprint)
        Backlog backlog = findBacklogAndCheckHierarchy(workspaceId, projectId, sprintId, backlogId);

        // 3. 권한 확인 (프로젝트 멤버인지)
        checkProjectMembership(requestUser, backlog.getProject()); //

        return BacklogResponse.from(backlog);
    }

    /**
     * 백로그 상세 정보 수정 (이름, 설명, 우선순위, 상태)
     */
    @Override
    @Transactional
    public BacklogResponse updateDetails(String cognitoUserId, String workspaceId, Long projectId, Long sprintId, Long backlogId, BacklogUpdateRequest request) {
        log.info("백로그 수정 요청: backlogId={}", backlogId);

        // 1. 요청자 조회
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 2. 백로그 조회 및 전체 계층 검증 (헬퍼 메소드 재사용)
        Backlog backlog = findBacklogAndCheckHierarchy(workspaceId, projectId, sprintId, backlogId);

        // 3. 권한 확인 (프로젝트 멤버인지)
        checkProjectMembership(requestUser, backlog.getProject());

        // 4. 부분 업데이트 로직
        if (request.getTitle() != null) {
            backlog.setTitle(request.getTitle());
        }
        if (request.getDescription() != null) {
            backlog.setDescription(request.getDescription());
        }
        if (request.getPriority() != null) {
            backlog.setPriority(request.getPriority());
        }
        if (request.getStatus() != null) {
            backlog.setStatus(request.getStatus());
        }

        // @Transactional에 의해 자동 저장 (Dirty Checking)
        log.info("백로그 수정 완료: backlogId={}", backlogId);

        return BacklogResponse.from(backlog);
    }

    /**
     * 백로그 삭제
     */
    @Override
    @Transactional
    public void delete(String cognitoUserId, String workspaceId, Long projectId, Long sprintId, Long backlogId) {
        log.info("백로그 삭제 요청: backlogId={}", backlogId);

        // 1. 요청자 조회
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 2. 백로그 조회 및 전체 계층 검증 (헬퍼 메소드 재사용)
        Backlog backlog = findBacklogAndCheckHierarchy(workspaceId, projectId, sprintId, backlogId);

        // 3. 권한 확인 (프로젝트 멤버인지)
        checkProjectMembership(requestUser, backlog.getProject());

        // 4. 비즈니스 규칙: 진행 중(IN_PROGRESS, IN_REVIEW)인 백로그는 삭제 불가
        Backlog.BacklogStatus status = backlog.getStatus(); //
        if (status == Backlog.BacklogStatus.IN_PROGRESS || status == Backlog.BacklogStatus.IN_REVIEW) {
            //  ErrorCode.java에 BACKLOG_IS_IN_PROGRESS (S006) 같은 코드가 필요할 수 있습니다.
            throw new BusinessException(ErrorCode.BACKLOG_CANNOT_DELETE_ACTIVE, "진행 중이거나 리뷰 중인 백로그는 삭제할 수 없습니다.");
        }

        // 5. 삭제
        backlogRepository.delete(backlog); //
        log.info("백로그 삭제 완료: backlogId={}", backlogId);
    }


    //----------헬퍼 메서드-----------
    
    // 사용자 조회 메서드
    private User findByCognitoUserIdInternal(String cognitoUserId) {
        return userRepository.findByCognitoUserId(cognitoUserId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.USER_NOT_FOUND, "사용자 정보를 찾을 수 없습니다."));
    }

    /**
     * (SprintServiceImpl에서 가져옴)
     * 스프린트를 조회하면서, 요청된 workspaceId 및 projectId와 일치하는지 검증
     */
    private Sprint findSprintAndCheckHierarchy(String workspaceId, Long projectId, Long sprintId) {

        // 스프린트 조회
        Sprint sprint = sprintRepository.findById(sprintId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.SPRINT_NOT_FOUND));

        Project project = sprint.getProject(); //

        if (!project.getId().equals(projectId)) {
            log.warn("프로젝트 ID 불일치: requestedProjectId={}, actualProjectId={}",
                    projectId, project.getId());
            throw new EntityNotFoundException(ErrorCode.PROJECT_NOT_FOUND); // 404로 응답
        }

        if (!project.getWorkspace().getId().equals(workspaceId)) { //
            log.warn("워크스페이스 ID 불일치: requestedWorkspaceId={}, actualWorkspaceId={}",
                    workspaceId, project.getWorkspace().getId());
            throw new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND); // 404로 응답
        }
        return sprint;
    }

    /**
     * (SprintServiceImpl에서 가져옴)
     * 요청자가 해당 프로젝트의 멤버인지 검증
     */
    private void checkProjectMembership(User user, Project project) {
        // (ProjectMemberRepository에 existsByUserAndProjectAndLeftAtIsNull 필요)
        if (!projectMemberRepository.existsByUserAndProjectAndLeftAtIsNull(user, project)) {
            throw new AccessDeniedException(ErrorCode.ACCESS_DENIED, "이 프로젝트의 멤버가 아닙니다.");
        }
    }

    /**

     * 백로그를 조회하면서, 요청된 workspaceId/projectId/sprintId와 일치하는지 검증
     */
    private Backlog findBacklogAndCheckHierarchy(String workspaceId, Long projectId, Long sprintId, Long backlogId) {

        // 1. 백로그 ID로 조회
        Backlog backlog = backlogRepository.findById(backlogId) //
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.BACKLOG_NOT_FOUND)); //

        // 2. 스프린트 ID 검증
        if (!backlog.getAssignedSprint().getId().equals(sprintId)) { //
            log.warn("스프린트 ID 불일치: backlogId={}는 sprintId={} 소속이 아님 (요청: {})",
                    backlogId, backlog.getAssignedSprint().getId(), sprintId);
            throw new EntityNotFoundException(ErrorCode.SPRINT_NOT_FOUND);
        }

        // 3. 프로젝트 ID 검증
        if (!backlog.getProject().getId().equals(projectId)) { //
            log.warn("프로젝트 ID 불일치: backlogId={}는 projectId={} 소속이 아님 (요청: {})",
                    backlogId, backlog.getProject().getId(), projectId);
            throw new EntityNotFoundException(ErrorCode.PROJECT_NOT_FOUND);
        }

        // 4. 워크스페이스 ID 검증
        if (!backlog.getProject().getWorkspace().getId().equals(workspaceId)) { //
            log.warn("워크스페이스 ID 불일치: backlogId={}는 workspaceId={} 소속이 아님 (요청: {})",
                    backlogId, backlog.getProject().getWorkspace().getId(), workspaceId);
            throw new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND);
        }

        return backlog;
    }

}
