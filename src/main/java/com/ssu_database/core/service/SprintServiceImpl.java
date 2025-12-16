package com.ssu_database.core.service;

import com.ssu_database.core.domain.Project;
import com.ssu_database.core.domain.Sprint;
import com.ssu_database.core.domain.User;
import com.ssu_database.core.domain.WorkspaceMember;
import com.ssu_database.core.dto.request.SprintCreateRequest;
import com.ssu_database.core.dto.request.SprintUpdateRequest;
import com.ssu_database.core.dto.response.SprintResponse;
import com.ssu_database.core.exception.ErrorCode;
import com.ssu_database.core.exception.custom.AccessDeniedException;
import com.ssu_database.core.exception.BusinessException;
import com.ssu_database.core.exception.custom.EntityNotFoundException;
import com.ssu_database.core.repository.ProjectRepository;
import com.ssu_database.core.repository.SprintRepository;
import com.ssu_database.core.repository.UserRepository;
import com.ssu_database.core.repository.WorkspaceRepository;
import com.ssu_database.core.repository.WorkspaceMemberRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SprintServiceImpl implements SprintService {

    private final SprintRepository sprintRepository;
    private final ProjectRepository projectRepository;
    private final UserRepository userRepository;
    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository workspaceMemberRepository;

    // TODO: (Backlog 파일 필요) BacklogRepository 주입

    @Override
    @Transactional
    public SprintResponse create(String cognitoUserId, String workspaceId, Long projectId, SprintCreateRequest request) {
        log.info("스프린트 생성 요청: workspaceId={}, projectId={}, name={}", workspaceId, projectId, request.getName());

        // 요청한 사용자 조회
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 워크스페이스 존재 여부 확인
        workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        // 헬퍼 메소드에서 workspaceId 검증 및 PO 권한 확인
        Project project = checkAdminOrPoPermission(requestUser, workspaceId, projectId);

        // 스프린트 엔티티 생성
        Sprint sprint = Sprint.builder()
                .name(request.getName())
                .sprintNumber(request.getSprintNumber())
                .goal(request.getGoal())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .project(project) // 헬퍼에서 조회한 Project 사용
                .status(Sprint.SprintStatus.PLANNED)
                .build();

        // 스프린트 저장
        Sprint savedSprint = sprintRepository.save(sprint);
        log.info("스프린트 생성 완료: id={}", savedSprint.getId());
        return SprintResponse.from(savedSprint);
    }

    @Override
    public List<SprintResponse> findAllByProject(String cognitoUserId, String workspaceId, Long projectId) {
        log.debug("프로젝트의 모든 스프린트 조회: workspaceId={}, projectId={}", workspaceId, projectId);

        // 요청한 사용자 조회
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 워크스페이스 존재 여부 확인
        workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        // 프로젝트 검증
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.PROJECT_NOT_FOUND));
        if (!project.getWorkspace().getId().equals(workspaceId)) {
            throw new EntityNotFoundException(ErrorCode.PROJECT_NOT_FOUND);
        }

        // 워크스페이스 역할 검증: MEMBER 이상 조회 가능
        checkWorkspaceRole(requestUser, workspaceId, WorkspaceMember.WorkspaceRole.MEMBER);

        // 해당 프로젝트의 모든 스프린트 조회
        List<Sprint> sprints = sprintRepository.findAllByProjectId(projectId);
        return sprints.stream()
                .map(SprintResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    public SprintResponse findById(String cognitoUserId, String workspaceId, Long projectId, Long sprintId) {
        log.debug("스프린트 상세 조회: workspaceId={}, projectId={}, sprintId={}", workspaceId, projectId, sprintId);

        // 요청한 사용자 조회
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 워크스페이스 존재 여부 확인
        workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        // 헬퍼 메소드에서 workspaceId, projectId 검증 및 Sprint 조회
        Sprint sprint = findByIdAndCheckProject(workspaceId, projectId, sprintId);

        // 워크스페이스 역할 검증: MEMBER 이상 조회 가능
        checkWorkspaceRole(requestUser, workspaceId, WorkspaceMember.WorkspaceRole.MEMBER);

        return SprintResponse.from(sprint);
    }

    @Override
    @Transactional
    public SprintResponse update(String cognitoUserId, String workspaceId, Long projectId, Long sprintId, SprintUpdateRequest request) {
        log.info("스프린트 수정 요청: workspaceId={}, projectId={}, sprintId={}", workspaceId, projectId, sprintId);

        // 요청한 사용자 조회
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 워크스페이스 존재 여부 확인
        workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        // 스프린트 존재 확인 및 계층 구조 검증 (권한 검증 전에 먼저!)
        Sprint existingSprint = findByIdAndCheckProject(workspaceId, projectId, sprintId);

        // 스프린트가 존재할 때만 권한 검증
        checkAdminOrPoPermission(requestUser, workspaceId, projectId);


        // 1. 상태 기반 수정 제한
        if (existingSprint.getStatus() == Sprint.SprintStatus.COMPLETED) {
            throw new BusinessException(ErrorCode.SPRINT_ALREADY_COMPLETED, "완료된 스프린트는 수정할 수 없습니다.");
        }

        // 진행 중인 스프린트는 이름, 목표, 기간 수정 불가
        if (existingSprint.getStatus() == Sprint.SprintStatus.ACTIVE) {
            if (request.getName() != null || request.getGoal() != null ||
                    request.getStartDate() != null || request.getEndDate() != null) {
                throw new BusinessException(ErrorCode.SPRINT_CANNOT_MODIFY_ACTIVE, "진행 중인 스프린트는 이름, 목표, 기간을 수정할 수 없습니다.");
            }
        }

        // 2. 날짜 유효성 검사 (부분 수정을 위해 서비스 로직에서 검증)
        LocalDate newStartDate = (request.getStartDate() != null) ? request.getStartDate() : existingSprint.getStartDate();
        LocalDate newEndDate = (request.getEndDate() != null) ? request.getEndDate() : existingSprint.getEndDate();

        if (newEndDate.isBefore(newStartDate)) {
            throw new BusinessException(ErrorCode.INVALID_DATE_RANGE, "종료일은 시작일 이후여야 합니다.");
        }

        // --- 부분 업데이트 ---
        if (request.getName() != null) existingSprint.setName(request.getName());
        if (request.getGoal() != null) existingSprint.setGoal(request.getGoal());
        if (request.getStartDate() != null) existingSprint.setStartDate(request.getStartDate());
        if (request.getEndDate() != null) existingSprint.setEndDate(request.getEndDate());
        if (request.getStatus() != null) existingSprint.setStatus(request.getStatus());
        if (request.getProgress() != null) existingSprint.setProgress(request.getProgress());

        log.info("스프린트 수정 완료: id={}", existingSprint.getId());
        return SprintResponse.from(existingSprint);
    }

    @Override
    @Transactional
    public void delete(String cognitoUserId, String workspaceId, Long projectId, Long sprintId) {
        log.info("스프린트 삭제 요청: workspaceId={}, projectId={}, sprintId={}", workspaceId, projectId, sprintId);

        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 워크스페이스 존재 여부 확인
        workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        // 스프린트 존재 확인 및 계층 구조 검증 (권한 검증 전에 먼저!)
        Sprint sprint = findByIdAndCheckProject(workspaceId, projectId, sprintId);

        // 스프린트가 존재할 때만 권한 검증
        checkAdminOrPoPermission(requestUser, workspaceId, projectId);

        // 상태 기반 삭제 제한
        if (sprint.getStatus() == Sprint.SprintStatus.ACTIVE) {
            throw new BusinessException(ErrorCode.SPRINT_CANNOT_DELETE_ACTIVE, "진행 중인 스프린트는 삭제할 수 없습니다.");
        }

        if(sprint.getStatus() == Sprint.SprintStatus.COMPLETED) {
            throw new BusinessException(ErrorCode.SPRINT_ALREADY_COMPLETED, "완료된 스프린트는 삭제할 수 없습니다.");
        }

        // TODO: (Backlog 파일 필요) 연관된 Backlog 처리 정책
        // sprint.getBacklogs().forEach(backlog -> backlog.setAssignedSprint(null));

        sprintRepository.delete(sprint);
        log.info("스프린트 삭제 완료: id={}", sprintId);
    }


    // --- 헬퍼 메소드 ---

    // Cognito User ID로 사용자 조회
    private User findByCognitoUserIdInternal(String cognitoUserId) {
        return userRepository.findByCognitoUserId(cognitoUserId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.USER_NOT_FOUND, "사용자 정보를 찾을 수 없습니다."));
    }

    /**
     * 스프린트를 조회하면서, 요청된 workspaceId 및 projectId와 일치하는지 검증
     */
    private Sprint findByIdAndCheckProject(String workspaceId, Long projectId, Long sprintId) {
        // 1. 워크스페이스 존재 확인
        workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        // 2. 프로젝트 존재 확인
        projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.PROJECT_NOT_FOUND));

        // 3. 스프린트 존재 확인
        Sprint sprint = sprintRepository.findById(sprintId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.SPRINT_NOT_FOUND));

        // 4. 요청된 projectId와 스프린트의 projectId가 일치하는지 확인
        if (!sprint.getProject().getId().equals(projectId)) {
            log.warn("프로젝트 ID 불일치: requestedProjectId={}, actualProjectId={}",
                    projectId, sprint.getProject().getId());
            throw new EntityNotFoundException(ErrorCode.SPRINT_NOT_FOUND);
        }

        // 5. 요청된 workspaceId와 스프린트의 (상위) workspaceId가 일치하는지 확인
        if (!sprint.getProject().getWorkspace().getId().equals(workspaceId)) {
            log.warn("워크스페이스 ID 불일치: requestedWorkspaceId={}, actualWorkspaceId={}",
                    workspaceId, sprint.getProject().getWorkspace().getId());
            throw new EntityNotFoundException(ErrorCode.SPRINT_NOT_FOUND); // 404로 응답
        }
        return sprint;
    }

    // 프로젝트에 대한 Admin/Owner 권한 검증 헬퍼 메소드 (워크스페이스 역할 기반)
    private Project checkAdminOrPoPermission(User user, String workspaceId, Long projectId) {
        // 1. 워크스페이스 존재 확인
        workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        // 2. 프로젝트 존재 확인
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.PROJECT_NOT_FOUND));

        // 3. 워크스페이스 소속 검증
        if (!project.getWorkspace().getId().equals(workspaceId)) {
            log.warn("워크스페이스 ID 불일치: requestedWorkspaceId={}, actualWorkspaceId={}",
                    workspaceId, project.getWorkspace().getId());
            throw new EntityNotFoundException(ErrorCode.PROJECT_NOT_FOUND); // 404로 응답
        }

        // 4. 워크스페이스 역할 검증: ADMIN 이상만 스프린트 CRUD 허용
        checkWorkspaceRole(user, workspaceId, WorkspaceMember.WorkspaceRole.ADMIN);

        return project;
    }

    // 워크스페이스 역할 검증 헬퍼
    private void checkWorkspaceRole(User user, String workspaceId, WorkspaceMember.WorkspaceRole requiredRole) {
        WorkspaceMember member = workspaceMemberRepository.findByUserIdAndWorkspaceId(user.getId(), workspaceId)
                .orElseThrow(() -> new AccessDeniedException(ErrorCode.WORKSPACE_ACCESS_DENIED, "워크스페이스 멤버가 아닙니다."));

        // 역할 계층: OWNER(0) > ADMIN(1) > MEMBER(2)
        if (member.getRole().ordinal() > requiredRole.ordinal()) {
            throw new AccessDeniedException(ErrorCode.ACCESS_DENIED, "필요한 권한이 없습니다. (요구 역할: " + requiredRole + ")");
        }
    }


}