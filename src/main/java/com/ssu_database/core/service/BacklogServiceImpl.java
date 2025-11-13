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
    // private final ProjectMemberRepository projectMemberRepository; // 제거: 워크스페이스 역할 기반으로 변경
    private final WorkspaceMemberRepository workspaceMemberRepository;
    private final ProjectRepository projectRepository;
    private final BacklogAsigneeRepository backlogAsigneeRepository; // 담당자 관리용
    private final EntityManager entityManager; // 영속성 컨텍스트 관리용

    @Override
    @Transactional
    public BacklogResponse create(String cognitoUserId, String workspaceId, Long projectId, Long sprintId, BacklogCreateRequest request) {
        log.info("백로그 생성 요청: sprintId={}, title={}", sprintId, request.getTitle());

        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        Sprint sprint = findSprintAndCheckHierarchy(workspaceId, projectId, sprintId);
        Project project = sprint.getProject();

        checkProjectMembership(requestUser, project);

        Backlog backlog = Backlog.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(request.getPriority())
                .assignedSprint(sprint)
                .project(project)
                .createdBy(requestUser)
                .status(Backlog.BacklogStatus.TODO)
                .build();

        Backlog savedBacklog = backlogRepository.save(backlog);
        log.info("백로그 생성 완료: backlogId={}, sprintId={}", savedBacklog.getId(), sprintId);

        return BacklogResponse.from(savedBacklog);
    }

    @Override
    @Transactional
    public BacklogResponse createForProject(String cognitoUserId, String workspaceId, Long projectId, BacklogCreateRequest request) {
        log.info("프로젝트 레벨 백로그 생성 요청: workspaceId={}, projectId={}, title={}", workspaceId, projectId, request.getTitle());

        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.PROJECT_NOT_FOUND));
        if (!project.getWorkspace().getId().equals(workspaceId)) {
            throw new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND);
        }

        checkProjectMembership(requestUser, project);

        Backlog backlog = Backlog.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .priority(request.getPriority())
                .project(project)
                .createdBy(requestUser)
                .status(Backlog.BacklogStatus.TODO)
                .build();

        if (request.getSprintId() != null) {
            Sprint sprint = sprintRepository.findById(request.getSprintId())
                    .orElseThrow(() -> new EntityNotFoundException(ErrorCode.SPRINT_NOT_FOUND));
            if (!sprint.getProject().getId().equals(projectId)) {
                throw new BusinessException(ErrorCode.INVALID_INPUT_VALUE, "지정된 스프린트가 해당 프로젝트에 속하지 않습니다.");
            }
            backlog.assignSprint(sprint);
        }

        Backlog saved = backlogRepository.save(backlog);
        log.info("프로젝트 레벨 백로그 생성 완료: backlogId={}, projectId={}", saved.getId(), projectId);
        return BacklogResponse.from(saved);
    }

    @Override
    public List<BacklogResponse> findAllBySprint(String cognitoUserId, String workspaceId, Long projectId, Long sprintId) {
        log.debug("스프린트 백로그 목록 조회: sprintId={}", sprintId);

        User requestUser = findByCognitoUserIdInternal(cognitoUserId);
        Sprint sprint = findSprintAndCheckHierarchy(workspaceId, projectId, sprintId);
        checkProjectMembership(requestUser, sprint.getProject());

        List<Backlog> backlogs = backlogRepository.findAllByAssignedSprintId(sprintId);
        return backlogs.stream().map(BacklogResponse::from).collect(Collectors.toList());
    }

    @Override
    public BacklogResponse findById(String cognitoUserId, String workspaceId, Long projectId, Long sprintId, Long backlogId) {
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);
        Backlog backlog = findBacklogAndCheckHierarchy(workspaceId, projectId, sprintId, backlogId);
        checkProjectMembership(requestUser, backlog.getProject());
        return BacklogResponse.from(backlog);
    }

    @Override
    @Transactional
    public BacklogResponse updateDetails(String cognitoUserId, String workspaceId, Long projectId, Long sprintId, Long backlogId, BacklogUpdateRequest request) {
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);
        Backlog backlog = findBacklogAndCheckHierarchy(workspaceId, projectId, sprintId, backlogId);
        checkProjectMembership(requestUser, backlog.getProject());

        if (request.getTitle() != null) backlog.setTitle(request.getTitle());
        if (request.getDescription() != null) backlog.setDescription(request.getDescription());
        if (request.getPriority() != null) backlog.setPriority(request.getPriority());
        if (request.getStatus() != null) backlog.setStatus(request.getStatus());

        // 스프린트 할당/해제 로직 (스프린트 레벨에서도 지원)
        if (request.getSprintId() != null) {
            if (request.getSprintId() == 0) {
                // sprintId가 0이면 스프린트 할당 해제
                backlog.assignSprint(null);
                log.info("백로그 스프린트 할당 해제: backlogId={}", backlogId);
            } else {
                // 다른 스프린트로 이동
                Sprint sprint = sprintRepository.findById(request.getSprintId())
                        .orElseThrow(() -> new EntityNotFoundException(ErrorCode.SPRINT_NOT_FOUND));

                // 같은 프로젝트의 스프린트인지 검증
                if (!sprint.getProject().getId().equals(projectId)) {
                    throw new BusinessException(ErrorCode.INVALID_INPUT_VALUE, "해당 프로젝트의 스프린트만 할당할 수 있습니다.");
                }

                backlog.assignSprint(sprint);
                log.info("백로그 스프린트 재할당: backlogId={}, 기존 sprintId={}, 새 sprintId={}",
                        backlogId, sprintId, request.getSprintId());
            }
        }

        return BacklogResponse.from(backlog);
    }

    @Override
    @Transactional
    public void delete(String cognitoUserId, String workspaceId, Long projectId, Long sprintId, Long backlogId) {
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);
        Backlog backlog = findBacklogAndCheckHierarchy(workspaceId, projectId, sprintId, backlogId);
        checkProjectMembership(requestUser, backlog.getProject());

        Backlog.BacklogStatus status = backlog.getStatus();
        if (status == Backlog.BacklogStatus.IN_PROGRESS || status == Backlog.BacklogStatus.IN_REVIEW) {
            throw new BusinessException(ErrorCode.BACKLOG_CANNOT_DELETE_ACTIVE, "진행 중이거나 리뷰 중인 백로그는 삭제할 수 없습니다.");
        }

        backlogRepository.delete(backlog);
    }

    // helper methods
    private User findByCognitoUserIdInternal(String cognitoUserId) {
        return userRepository.findByCognitoUserId(cognitoUserId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.USER_NOT_FOUND, "사용자 정보를 찾을 수 없습니다."));
    }

    private Sprint findSprintAndCheckHierarchy(String workspaceId, Long projectId, Long sprintId) {
        Sprint sprint = sprintRepository.findById(sprintId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.SPRINT_NOT_FOUND));
        Project project = sprint.getProject();
        if (!project.getId().equals(projectId)) {
            throw new EntityNotFoundException(ErrorCode.PROJECT_NOT_FOUND);
        }
        if (!project.getWorkspace().getId().equals(workspaceId)) {
            throw new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND);
        }
        return sprint;
    }

    private void checkProjectMembership(User user, Project project) {
        // 워크스페이스 역할 검증: MEMBER 이상
        checkWorkspaceRole(user, project.getWorkspace().getId(), WorkspaceMember.WorkspaceRole.MEMBER);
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

    private Backlog findBacklogAndCheckHierarchy(String workspaceId, Long projectId, Long sprintId, Long backlogId) {
        Backlog backlog = backlogRepository.findById(backlogId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.BACKLOG_NOT_FOUND));

        if (backlog.getAssignedSprint() == null || !backlog.getAssignedSprint().getId().equals(sprintId)) {
            throw new EntityNotFoundException(ErrorCode.SPRINT_NOT_FOUND);
        }

        if (!backlog.getProject().getId().equals(projectId)) {
            throw new EntityNotFoundException(ErrorCode.PROJECT_NOT_FOUND);
        }

        if (!backlog.getProject().getWorkspace().getId().equals(workspaceId)) {
            throw new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND);
        }

        return backlog;
    }

    /**
     * 백로그에 담당자 추가 (ADMIN 이상만 가능)
     */
    @Override
    @Transactional
    public BacklogResponse addAssignees(String cognitoUserId, String workspaceId, Long projectId, Long sprintId, Long backlogId, BacklogAssigneeRequest request) {
        log.info("백로그 담당자 추가 요청: backlogId={}, userIds={}", backlogId, request.getUserIds());

        User requestUser = findByCognitoUserIdInternal(cognitoUserId);
        Backlog backlog = findBacklogAndCheckHierarchy(workspaceId, projectId, sprintId, backlogId);

        // 권한 검증: ADMIN 이상만 담당자 추가 가능
        checkWorkspaceRole(requestUser, workspaceId, WorkspaceMember.WorkspaceRole.ADMIN);

        // 담당자로 추가할 사용자들을 조회하고 워크스페이스 멤버인지 검증
        for (Long userId : request.getUserIds()) {
            User assignee = userRepository.findById(userId)
                    .orElseThrow(() -> new EntityNotFoundException(ErrorCode.USER_NOT_FOUND, "사용자를 찾을 수 없습니다: " + userId));

            // 워크스페이스 멤버인지 확인
            if (!workspaceMemberRepository.existsByUserIdAndWorkspaceId(assignee.getId(), workspaceId)) {
                throw new BusinessException(ErrorCode.ACCESS_DENIED, "워크스페이스 멤버만 담당자로 추가할 수 있습니다: " + userId);
            }

            // 이미 담당자인지 확인
            if (backlogAsigneeRepository.existsByBacklogAndUser(backlog, assignee)) {
                log.warn("이미 담당자로 등록됨: userId={}", userId);
                continue;
            }

            // 담당자 추가
            BacklogAssignee backlogAssignee = new BacklogAssignee(assignee, backlog);
            backlogAsigneeRepository.save(backlogAssignee);
            log.info("담당자 추가 완료: backlogId={}, userId={}", backlogId, userId);
        }

        // 업데이트된 백로그 반환
        Backlog updatedBacklog = backlogRepository.findById(backlogId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.BACKLOG_NOT_FOUND));
        return BacklogResponse.from(updatedBacklog);
    }

    /**
     * 백로그에서 담당자 제거 (ADMIN 이상만 가능)
     */
    @Override
    @Transactional
    public BacklogResponse removeAssignee(String cognitoUserId, String workspaceId, Long projectId, Long sprintId, Long backlogId, Long userId) {
        log.info("백로그 담당자 제거 요청: backlogId={}, userId={}", backlogId, userId);

        User requestUser = findByCognitoUserIdInternal(cognitoUserId);
        Backlog backlog = findBacklogAndCheckHierarchy(workspaceId, projectId, sprintId, backlogId);

        // 권한 검증: ADMIN 이상만 담당자 제거 가능
        checkWorkspaceRole(requestUser, workspaceId, WorkspaceMember.WorkspaceRole.ADMIN);

        // 제거할 사용자 조회
        User assignee = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.USER_NOT_FOUND, "사용자를 찾을 수 없습니다: " + userId));

        // 담당자 관계 조회
        BacklogAssignee backlogAssignee = backlogAsigneeRepository.findByBacklogAndUser(backlog, assignee)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.BACKLOG_NOT_FOUND, "해당 사용자는 백로그의 담당자가 아닙니다."));

        // 담당자 제거
        backlogAsigneeRepository.delete(backlogAssignee);
        log.info("담당자 제거 완료: backlogId={}, userId={}", backlogId, userId);

        // 영속성 컨텍스트 새로고침으로 최신 상태 반영
        entityManager.flush();
        entityManager.refresh(backlog);

        return BacklogResponse.from(backlog);
    }

    // === 프로젝트 레벨 백로그 CRUD ===

    @Override
    public List<BacklogResponse> findAllByProject(String cognitoUserId, String workspaceId, Long projectId) {
        log.debug("프로젝트 백로그 목록 조회: projectId={}", projectId);

        User requestUser = findByCognitoUserIdInternal(cognitoUserId);
        Project project = findProjectAndCheckHierarchy(workspaceId, projectId);

        // 멤버 이상이면 조회 가능
        checkProjectMembership(requestUser, project);

        List<Backlog> backlogs = backlogRepository.findAllByProjectId(projectId);
        return backlogs.stream().map(BacklogResponse::from).collect(Collectors.toList());
    }

    @Override
    public BacklogResponse findByIdForProject(String cognitoUserId, String workspaceId, Long projectId, Long backlogId) {
        log.debug("프로젝트 레벨 백로그 상세 조회: projectId={}, backlogId={}", projectId, backlogId);

        User requestUser = findByCognitoUserIdInternal(cognitoUserId);
        Backlog backlog = findBacklogAndCheckProjectHierarchy(workspaceId, projectId, backlogId);

        // 멤버 이상이면 조회 가능
        checkProjectMembership(requestUser, backlog.getProject());

        return BacklogResponse.from(backlog);
    }

    @Override
    @Transactional
    public BacklogResponse updateDetailsForProject(String cognitoUserId, String workspaceId, Long projectId, Long backlogId, BacklogUpdateRequest request) {
        log.info("프로젝트 레벨 백로그 수정 요청: projectId={}, backlogId={}", projectId, backlogId);

        User requestUser = findByCognitoUserIdInternal(cognitoUserId);
        Backlog backlog = findBacklogAndCheckProjectHierarchy(workspaceId, projectId, backlogId);

        // 멤버 이상이면 수정 가능
        checkProjectMembership(requestUser, backlog.getProject());

        if (request.getTitle() != null) backlog.setTitle(request.getTitle());
        if (request.getDescription() != null) backlog.setDescription(request.getDescription());
        if (request.getPriority() != null) backlog.setPriority(request.getPriority());
        if (request.getStatus() != null) backlog.setStatus(request.getStatus());

        // 스프린트 할당/해제 로직
        if (request.getSprintId() != null) {
            if (request.getSprintId() == 0) {
                // sprintId가 0이면 스프린트 할당 해제
                backlog.assignSprint(null);
                log.info("백로그 스프린트 할당 해제: backlogId={}", backlogId);
            } else {
                // 스프린트 할당
                Sprint sprint = sprintRepository.findById(request.getSprintId())
                        .orElseThrow(() -> new EntityNotFoundException(ErrorCode.SPRINT_NOT_FOUND));

                // 같은 프로젝트의 스프린트인지 검증 (assignSprint 메서드 내부에서도 검증하지만 명시적으로)
                if (!sprint.getProject().getId().equals(projectId)) {
                    throw new BusinessException(ErrorCode.INVALID_INPUT_VALUE, "해당 프로젝트의 스프린트만 할당할 수 있습니다.");
                }

                backlog.assignSprint(sprint);
                log.info("백로그 스프린트 할당: backlogId={}, sprintId={}", backlogId, request.getSprintId());
            }
        }

        log.info("프로젝트 레벨 백로그 수정 완료: backlogId={}", backlogId);
        return BacklogResponse.from(backlog);
    }

    @Override
    @Transactional
    public void deleteForProject(String cognitoUserId, String workspaceId, Long projectId, Long backlogId) {
        log.info("프로젝트 레벨 백로그 삭제 요청: projectId={}, backlogId={}", projectId, backlogId);

        User requestUser = findByCognitoUserIdInternal(cognitoUserId);
        Backlog backlog = findBacklogAndCheckProjectHierarchy(workspaceId, projectId, backlogId);

        // ADMIN 이상만 삭제 가능
        checkWorkspaceRole(requestUser, workspaceId, WorkspaceMember.WorkspaceRole.ADMIN);

        Backlog.BacklogStatus status = backlog.getStatus();
        if (status == Backlog.BacklogStatus.IN_PROGRESS || status == Backlog.BacklogStatus.IN_REVIEW) {
            throw new BusinessException(ErrorCode.BACKLOG_CANNOT_DELETE_ACTIVE, "진행 중이거나 리뷰 중인 백로그는 삭제할 수 없습니다.");
        }

        backlogRepository.delete(backlog);
        log.info("프로젝트 레벨 백로그 삭제 완료: backlogId={}", backlogId);
    }

    // === 추가 헬퍼 메서드 ===

    /**
     * 프로젝트를 조회하고 워크스페이스 계층 구조 검증
     */
    private Project findProjectAndCheckHierarchy(String workspaceId, Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.PROJECT_NOT_FOUND));

        if (!project.getWorkspace().getId().equals(workspaceId)) {
            throw new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND);
        }

        return project;
    }

    /**
     * 백로그를 조회하고 프로젝트 계층 구조 검증 (스프린트 검증 없이)
     */
    private Backlog findBacklogAndCheckProjectHierarchy(String workspaceId, Long projectId, Long backlogId) {
        Backlog backlog = backlogRepository.findById(backlogId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.BACKLOG_NOT_FOUND));

        if (!backlog.getProject().getId().equals(projectId)) {
            throw new EntityNotFoundException(ErrorCode.PROJECT_NOT_FOUND);
        }

        if (!backlog.getProject().getWorkspace().getId().equals(workspaceId)) {
            throw new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND);
        }

        return backlog;
    }

    // === 프로젝트 레벨 백로그 담당자 관리 ===

    @Override
    @Transactional
    public BacklogResponse addAssigneesForProject(String cognitoUserId, String workspaceId, Long projectId, Long backlogId, BacklogAssigneeRequest request) {
        log.info("프로젝트 레벨 백로그 담당자 추가 요청: projectId={}, backlogId={}, userIds={}", projectId, backlogId, request.getUserIds());

        User requestUser = findByCognitoUserIdInternal(cognitoUserId);
        Backlog backlog = findBacklogAndCheckProjectHierarchy(workspaceId, projectId, backlogId);

        // 권한 검증: ADMIN 이상만 담당자 추가 가능
        checkWorkspaceRole(requestUser, workspaceId, WorkspaceMember.WorkspaceRole.ADMIN);

        // 담당자로 추가할 사용자들을 조회하고 워크스페이스 멤버인지 검증
        for (Long userId : request.getUserIds()) {
            User assignee = userRepository.findById(userId)
                    .orElseThrow(() -> new EntityNotFoundException(ErrorCode.USER_NOT_FOUND, "사용자를 찾을 수 없습니다: " + userId));

            // 워크스페이스 멤버인지 확인
            if (!workspaceMemberRepository.existsByUserIdAndWorkspaceId(assignee.getId(), workspaceId)) {
                throw new BusinessException(ErrorCode.ACCESS_DENIED, "워크스페이스 멤버만 담당자로 추가할 수 있습니다: " + userId);
            }

            // 이미 담당자인지 확인
            if (backlogAsigneeRepository.existsByBacklogAndUser(backlog, assignee)) {
                log.warn("이미 담당자로 등록됨: userId={}", userId);
                continue;
            }

            // 담당자 추가
            BacklogAssignee backlogAssignee = new BacklogAssignee(assignee, backlog);
            backlogAsigneeRepository.save(backlogAssignee);
            log.info("프로젝트 레벨 담당자 추가 완료: backlogId={}, userId={}", backlogId, userId);
        }

        // 업데이트된 백로그 반환
        Backlog updatedBacklog = backlogRepository.findById(backlogId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.BACKLOG_NOT_FOUND));
        return BacklogResponse.from(updatedBacklog);
    }

    @Override
    @Transactional
    public BacklogResponse removeAssigneeForProject(String cognitoUserId, String workspaceId, Long projectId, Long backlogId, Long userId) {
        log.info("프로젝트 레벨 백로그 담당자 제거 요청: projectId={}, backlogId={}, userId={}", projectId, backlogId, userId);

        User requestUser = findByCognitoUserIdInternal(cognitoUserId);
        Backlog backlog = findBacklogAndCheckProjectHierarchy(workspaceId, projectId, backlogId);

        // 권한 검증: ADMIN 이상만 담당자 제거 가능
        checkWorkspaceRole(requestUser, workspaceId, WorkspaceMember.WorkspaceRole.ADMIN);

        // 제거할 사용자 조회
        User assignee = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.USER_NOT_FOUND, "사용자를 찾을 수 없습니다: " + userId));

        // 담당자 관계 조회
        BacklogAssignee backlogAssignee = backlogAsigneeRepository.findByBacklogAndUser(backlog, assignee)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.BACKLOG_NOT_FOUND, "해당 사용자는 백로그의 담당자가 아닙니다."));

        // 담당자 제거
        backlogAsigneeRepository.delete(backlogAssignee);
        log.info("프로젝트 레벨 담당자 제거 완료: backlogId={}, userId={}", backlogId, userId);

        // 영속성 컨텍스트 새로고침으로 최신 상태 반영
        entityManager.flush();
        entityManager.refresh(backlog);

        return BacklogResponse.from(backlog);
    }
}

