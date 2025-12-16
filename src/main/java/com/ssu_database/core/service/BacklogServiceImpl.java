package com.ssu_database.core.service;

import com.ssu_database.core.domain.Backlog;
import com.ssu_database.core.domain.BacklogAssignee;
import com.ssu_database.core.domain.Project;
import com.ssu_database.core.domain.Sprint;
import com.ssu_database.core.domain.User;
import com.ssu_database.core.domain.WorkspaceMember;
import com.ssu_database.core.dto.request.BacklogAssigneeRequest;
import com.ssu_database.core.dto.request.BacklogCreateRequest;
import com.ssu_database.core.dto.request.BacklogUpdateRequest;
import com.ssu_database.core.dto.response.BacklogResponse;
import com.ssu_database.core.exception.BusinessException;
import com.ssu_database.core.exception.ErrorCode;
import com.ssu_database.core.exception.custom.AccessDeniedException;
import com.ssu_database.core.exception.custom.EntityNotFoundException;
import com.ssu_database.core.repository.BacklogAsigneeRepository;
import com.ssu_database.core.repository.BacklogRepository;
import com.ssu_database.core.repository.WorkspaceMemberRepository;
import com.ssu_database.core.repository.WorkspaceRepository;
import com.ssu_database.core.repository.ProjectRepository;
import com.ssu_database.core.repository.SprintRepository;
import com.ssu_database.core.repository.UserRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@Primary
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BacklogServiceImpl implements BacklogService {

    private final BacklogRepository backlogRepository;
    private final UserRepository userRepository;
    private final SprintRepository sprintRepository;
    private final WorkspaceMemberRepository workspaceMemberRepository;
    private final WorkspaceRepository workspaceRepository;
    private final ProjectRepository projectRepository;
    private final BacklogAsigneeRepository backlogAsigneeRepository;
    private final EntityManager entityManager;

    @Override
    @Transactional
    public BacklogResponse create(String cognitoUserId, String workspaceId, Long projectId, BacklogCreateRequest request) {
        log.info("백로그 생성 요청: projectId={}, title={}, sprintId={}", projectId, request.getTitle(), request.getSprintId());

        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 워크스페이스 존재 여부 확인
        workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        Project project = findProjectAndCheckHierarchy(workspaceId, projectId);
        checkProjectMembership(requestUser, project);

        Backlog backlog = Backlog.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(request.getPriority())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .project(project)
                .createdBy(requestUser)
                .status(Backlog.BacklogStatus.TODO)
                .build();

        // 스프린트 할당 (선택적)
        if (request.getSprintId() != null) {
            Sprint sprint = sprintRepository.findById(request.getSprintId())
                    .orElseThrow(() -> new EntityNotFoundException(ErrorCode.SPRINT_NOT_FOUND));
            if (!sprint.getProject().getId().equals(projectId)) {
                throw new BusinessException(ErrorCode.INVALID_INPUT_VALUE, "지정된 스프린트가 해당 프로젝트에 속하지 않습니다.");
            }
            backlog.assignSprint(sprint);
        }

        Backlog saved = backlogRepository.save(backlog);
        log.info("백로그 생성 완료: backlogId={}, projectId={}, sprintId={}", saved.getId(), projectId, request.getSprintId());
        return BacklogResponse.from(saved);
    }

    @Override
    public List<BacklogResponse> findAll(String cognitoUserId, String workspaceId, Long projectId, Long sprintId) {
        log.debug("백로그 목록 조회: projectId={}, sprintId={}", projectId, sprintId);

        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 워크스페이스 존재 여부 확인
        workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        Project project = findProjectAndCheckHierarchy(workspaceId, projectId);
        checkProjectMembership(requestUser, project);

        List<Backlog> backlogs;
        if (sprintId != null) {
            // 스프린트 필터링
            Sprint sprint = sprintRepository.findById(sprintId)
                    .orElseThrow(() -> new EntityNotFoundException(ErrorCode.SPRINT_NOT_FOUND));
            if (!sprint.getProject().getId().equals(projectId)) {
                throw new EntityNotFoundException(ErrorCode.SPRINT_NOT_FOUND);
            }
            backlogs = backlogRepository.findAllByAssignedSprintId(sprintId);
            log.debug("스프린트 {} 백로그 조회: {} 건", sprintId, backlogs.size());
        } else {
            // 프로젝트 전체 백로그 조회
            backlogs = backlogRepository.findAllByProjectId(projectId);
            log.debug("프로젝트 {} 전체 백로그 조회: {} 건", projectId, backlogs.size());
        }

        return backlogs.stream().map(BacklogResponse::from).collect(Collectors.toList());
    }

    @Override
    public BacklogResponse findById(String cognitoUserId, String workspaceId, Long projectId, Long backlogId) {
        log.debug("백로그 상세 조회: projectId={}, backlogId={}", projectId, backlogId);

        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 워크스페이스 존재 여부 확인
        workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        Backlog backlog = findBacklogAndCheckProjectHierarchy(workspaceId, projectId, backlogId);
        checkProjectMembership(requestUser, backlog.getProject());

        return BacklogResponse.from(backlog);
    }

    @Override
    @Transactional
    public BacklogResponse update(String cognitoUserId, String workspaceId, Long projectId, Long backlogId, BacklogUpdateRequest request) {
        log.info("백로그 수정 요청: projectId={}, backlogId={}", projectId, backlogId);

        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 워크스페이스 존재 여부 확인
        workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        Backlog backlog = findBacklogAndCheckProjectHierarchy(workspaceId, projectId, backlogId);
        checkProjectMembership(requestUser, backlog.getProject());

        if (request.getTitle() != null) backlog.setTitle(request.getTitle());
        if (request.getDescription() != null) backlog.setDescription(request.getDescription());
        if (request.getPriority() != null) backlog.setPriority(request.getPriority());
        if (request.getStatus() != null) backlog.setStatus(request.getStatus());
        if (request.getStartDate() != null) backlog.setStartDate(request.getStartDate());
        if (request.getEndDate() != null) backlog.setEndDate(request.getEndDate());

        // 스프린트 할당/해제 로직
        if (request.getSprintId() != null) {
            if (request.getSprintId() == 0) {
                backlog.assignSprint(null);
                log.info("백로그 스프린트 할당 해제: backlogId={}", backlogId);
            } else {
                Sprint sprint = sprintRepository.findById(request.getSprintId())
                        .orElseThrow(() -> new EntityNotFoundException(ErrorCode.SPRINT_NOT_FOUND));

                if (!sprint.getProject().getId().equals(projectId)) {
                    throw new BusinessException(ErrorCode.INVALID_INPUT_VALUE, "해당 프로젝트의 스프린트만 할당할 수 있습니다.");
                }

                backlog.assignSprint(sprint);
                log.info("백로그 스프린트 할당: backlogId={}, sprintId={}", backlogId, request.getSprintId());
            }
        }

        log.info("백로그 수정 완료: backlogId={}", backlogId);
        return BacklogResponse.from(backlog);
    }

    @Override
    @Transactional
    public void delete(String cognitoUserId, String workspaceId, Long projectId, Long backlogId) {
        log.info("백로그 삭제 요청: projectId={}, backlogId={}", projectId, backlogId);

        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 워크스페이스 존재 여부 확인
        workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        Backlog backlog = findBacklogAndCheckProjectHierarchy(workspaceId, projectId, backlogId);

        // ADMIN 이상만 삭제 가능
        checkWorkspaceRole(requestUser, workspaceId, WorkspaceMember.WorkspaceRole.ADMIN);

        Backlog.BacklogStatus status = backlog.getStatus();
        if (status == Backlog.BacklogStatus.IN_PROGRESS || status == Backlog.BacklogStatus.IN_REVIEW) {
            throw new BusinessException(ErrorCode.BACKLOG_CANNOT_DELETE_ACTIVE, "진행 중이거나 리뷰 중인 백로그는 삭제할 수 없습니다.");
        }

        backlogRepository.delete(backlog);
        log.info("백로그 삭제 완료: backlogId={}", backlogId);
    }

    @Override
    @Transactional
    public BacklogResponse addAssignees(String cognitoUserId, String workspaceId, Long projectId, Long backlogId, BacklogAssigneeRequest request) {
        log.info("백로그 담당자 추가 요청: projectId={}, backlogId={}, userIds={}", projectId, backlogId, request.getUserIds());

        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 워크스페이스 존재 여부 확인
        workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        Backlog backlog = findBacklogAndCheckProjectHierarchy(workspaceId, projectId, backlogId);

        // 권한 검증: ADMIN 이상만 담당자 추가 가능
        checkWorkspaceRole(requestUser, workspaceId, WorkspaceMember.WorkspaceRole.ADMIN);

        for (Long userId : request.getUserIds()) {
            User assignee = userRepository.findById(userId)
                    .orElseThrow(() -> new EntityNotFoundException(ErrorCode.USER_NOT_FOUND, "사용자를 찾을 수 없습니다: " + userId));

            if (!workspaceMemberRepository.existsByUserIdAndWorkspaceId(assignee.getId(), workspaceId)) {
                throw new BusinessException(ErrorCode.ACCESS_DENIED, "워크스페이스 멤버만 담당자로 추가할 수 있습니다: " + userId);
            }

            if (backlogAsigneeRepository.existsByBacklogAndUser(backlog, assignee)) {
                log.warn("이미 담당자로 등록됨: userId={}", userId);
                continue;
            }

            BacklogAssignee backlogAssignee = new BacklogAssignee(assignee, backlog);
            backlogAsigneeRepository.save(backlogAssignee);
            log.info("담당자 추가 완료: backlogId={}, userId={}", backlogId, userId);
        }

        Backlog updatedBacklog = backlogRepository.findById(backlogId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.BACKLOG_NOT_FOUND));
        return BacklogResponse.from(updatedBacklog);
    }

    @Override
    @Transactional
    public BacklogResponse removeAssignee(String cognitoUserId, String workspaceId, Long projectId, Long backlogId, Long userId) {
        log.info("백로그 담당자 제거 요청: projectId={}, backlogId={}, userId={}", projectId, backlogId, userId);

        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 워크스페이스 존재 여부 확인
        workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        Backlog backlog = findBacklogAndCheckProjectHierarchy(workspaceId, projectId, backlogId);

        // 권한 검증: ADMIN 이상만 담당자 제거 가능
        checkWorkspaceRole(requestUser, workspaceId, WorkspaceMember.WorkspaceRole.ADMIN);

        User assignee = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.USER_NOT_FOUND, "사용자를 찾을 수 없습니다: " + userId));

        BacklogAssignee backlogAssignee = backlogAsigneeRepository.findByBacklogAndUser(backlog, assignee)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.BACKLOG_NOT_FOUND, "해당 사용자는 백로그의 담당자가 아닙니다."));

        backlogAsigneeRepository.delete(backlogAssignee);
        log.info("담당자 제거 완료: backlogId={}, userId={}", backlogId, userId);

        entityManager.flush();
        entityManager.refresh(backlog);

        return BacklogResponse.from(backlog);
    }

    // === 헬퍼 메서드 ===

    private User findByCognitoUserIdInternal(String cognitoUserId) {
        return userRepository.findByCognitoUserId(cognitoUserId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.USER_NOT_FOUND, "사용자 정보를 찾을 수 없습니다."));
    }

    private Project findProjectAndCheckHierarchy(String workspaceId, Long projectId) {
        // 1. 워크스페이스 존재 확인
        workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        // 2. 프로젝트 존재 확인
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.PROJECT_NOT_FOUND));

        // 3. 계층 구조 검증
        if (!project.getWorkspace().getId().equals(workspaceId)) {
            throw new EntityNotFoundException(ErrorCode.PROJECT_NOT_FOUND);
        }

        return project;
    }

    private Backlog findBacklogAndCheckProjectHierarchy(String workspaceId, Long projectId, Long backlogId) {
        // 1. 워크스페이스 존재 확인
        workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        // 2. 프로젝트 존재 확인
        projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.PROJECT_NOT_FOUND));

        // 3. 백로그 존재 확인
        Backlog backlog = backlogRepository.findById(backlogId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.BACKLOG_NOT_FOUND));

        // 4. 계층 구조 검증
        if (!backlog.getProject().getId().equals(projectId)) {
            throw new EntityNotFoundException(ErrorCode.BACKLOG_NOT_FOUND);
        }

        if (!backlog.getProject().getWorkspace().getId().equals(workspaceId)) {
            throw new EntityNotFoundException(ErrorCode.BACKLOG_NOT_FOUND);
        }

        return backlog;
    }

    private void checkProjectMembership(User user, Project project) {
        checkWorkspaceRole(user, project.getWorkspace().getId(), WorkspaceMember.WorkspaceRole.MEMBER);
    }

    private void checkWorkspaceRole(User user, String workspaceId, WorkspaceMember.WorkspaceRole requiredRole) {
        WorkspaceMember member = workspaceMemberRepository.findByUserIdAndWorkspaceId(user.getId(), workspaceId)
                .orElseThrow(() -> new AccessDeniedException(ErrorCode.WORKSPACE_ACCESS_DENIED, "워크스페이스 멤버가 아닙니다."));

        // 역할 계층: OWNER(0) > ADMIN(1) > MEMBER(2)
        if (member.getRole().ordinal() > requiredRole.ordinal()) {
            throw new AccessDeniedException(ErrorCode.ACCESS_DENIED, "필요한 권한이 없습니다. (요구 역할: " + requiredRole + ")");
        }
    }
}

