package com.ssu_database.core.service;

import com.ssu_database.core.dto.request.ProjectCreateRequest;
import com.ssu_database.core.dto.request.ProjectUpdateRequest;
import com.ssu_database.core.dto.response.ProjectResponse;
import com.ssu_database.core.domain.*;
import com.ssu_database.core.exception.ErrorCode;
import com.ssu_database.core.exception.custom.AccessDeniedException;
import com.ssu_database.core.exception.custom.EntityNotFoundException;
import com.ssu_database.core.repository.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProjectServiceImpl implements ProjectService {

    private final ProjectRepository projectRepository; //
    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository workspaceMemberRepository;
    private final UserRepository userRepository;
    private final ProjectMemberRepository projectMemberRepository; //
    private final JobRepository jobRepository;
    private final SprintRepository sprintRepository;
    private final BacklogRepository backlogRepository;


    /**
     * C - 프로젝트 생성
     */
    @Override
    @Transactional
    public ProjectResponse createProject(String cognitoUserId, String workspaceId, ProjectCreateRequest request) {
        log.info("프로젝트 생성 요청: cognitoUserId={}, workspaceId={}, projectName={}", cognitoUserId, workspaceId, request.getName());

        // cognitoUserId로 요청자(User) 조회
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 워크스페이스 접근 권한 확인
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        // requestUser.getId() 사용
        WorkspaceMember member = workspaceMemberRepository.findByUserIdAndWorkspaceId(requestUser.getId(), workspaceId)
                .orElseThrow(() -> new AccessDeniedException(ErrorCode.WORKSPACE_ACCESS_DENIED));

        // 멤버의 역할(Role) 확인
        if (member.getRole() == WorkspaceMember.WorkspaceRole.MEMBER) {
            log.warn("프로젝트 생성 권한 거부: userId={}는 MEMBER임", requestUser.getId());
            throw new AccessDeniedException(ErrorCode.PROJECT_ACCESS_DENIED, "프로젝트 생성 권한이 없습니다.");
        }

        // PO를 요청자(requestUser) 자신으로 고정 (DB 재조회 불필요)
        User productOwner = requestUser;

        //프로젝트 엔티티 생성
        Project project = Project.builder() //
                .name(request.getName())
                .description(request.getDescription())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .status(Project.ProjectStatus.IN_PROGRESS)
                .workspace(workspace)
                .productOwner(productOwner)
                .build();

        Project savedProject = projectRepository.save(project);
        log.info("프로젝트 생성 완료: projectId={}", savedProject.getId());

        // 6. PO 직무를 찾아서 설정
        Job poJob = jobRepository.findByName("PO") //
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.JOB_NOT_FOUND, "PO 직무가 DB에 존재하지 않습니다."));

        ProjectMember poMember = ProjectMember.builder() //
                .project(savedProject)
                .user(productOwner)
                .jobRole(poJob)
                .joinedAt(LocalDateTime.now())
                .build();

        projectMemberRepository.save(poMember);
        log.info("프로젝트 PO 멤버 등록 완료: projectId={}, poUserId={}", savedProject.getId(), productOwner.getId());

        return ProjectResponse.from(savedProject); //
    }

    /**
     * R - 특정 워크스페이스의 모든 프로젝트 조회
     */
    @Override
    public List<ProjectResponse> getProjectsByWorkspace(String cognitoUserId, String workspaceId) {
        log.debug("워크스페이스 프로젝트 목록 조회: cognitoUserId={}, workspaceId={}", cognitoUserId, workspaceId);

        // cognitoUserId로 요청자(User) 조회
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // requestUser 객체 전달
        checkWorkspaceAccess(requestUser, workspaceId);

        List<Project> projects = projectRepository.findByWorkspaceId(workspaceId);
        return projects.stream()
                .map(ProjectResponse::from) //
                .collect(Collectors.toList());
    }

    /**
     * R - 특정 프로젝트 상세 조회
     */
    @Override
    public ProjectResponse getProjectById(String cognitoUserId, String workspaceId, Long projectId) {
        log.debug("프로젝트 상세 조회: cognitoUserId={}, workspaceId={}, projectId={}", cognitoUserId, workspaceId, projectId);

        // cognitoUserId로 요청자(User) 조회
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // requestUser 객체 전달
        checkWorkspaceAccess(requestUser, workspaceId);

        Project project = getProjectAndCheckOwnership(workspaceId, projectId);
        return ProjectResponse.from(project); //
    }

    /**
     * U - 프로젝트 정보 수정
     */
    @Override
    @Transactional
    public ProjectResponse updateProject(String cognitoUserId, String workspaceId, Long projectId, ProjectUpdateRequest request) {
        log.info("프로젝트 수정 요청: cognitoUserId={}, workspaceId={}, projectId={}", cognitoUserId, workspaceId, projectId);

        // cognitoUserId로 요청자(User) 조회
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        //requestUser 객체 전달
        checkWorkspaceAccess(requestUser, workspaceId);
        Project project = getProjectAndCheckOwnership(workspaceId, projectId);

        // 수정 권한 확인: ADMIN 이상이거나 PO여야 함
        // requestUser.getId() 사용
        boolean isAdmin = workspaceMemberRepository.findByUserIdAndWorkspaceId(requestUser.getId(), workspaceId)
                .map(member -> member.getRole() != WorkspaceMember.WorkspaceRole.MEMBER)
                .orElse(false);
        // requestUser.getId() 사용
        boolean isPO = project.getProductOwner().getId().equals(requestUser.getId());

        if (!isAdmin && !isPO) {
            log.warn("프로젝트 수정 권한 거부: userId={}는 ADMIN 또는 PO가 아님", requestUser.getId());
            throw new AccessDeniedException(ErrorCode.PROJECT_ACCESS_DENIED);
        }

        project.updateDetails(
                request.getName(),
                request.getDescription(),
                request.getStartDate(),
                request.getEndDate(),
                request.getStatus()
        );

        log.info("프로젝트 수정 완료: projectId={}", project.getId());
        return ProjectResponse.from(project); //
    }

    /**
     * D - 프로젝트 삭제
     */
    @Override
    @Transactional
    public void deleteProject(String cognitoUserId, String workspaceId, Long projectId) {
        log.info("프로젝트 삭제 요청: cognitoUserId={}, workspaceId={}, projectId={}", cognitoUserId, workspaceId, projectId);

        // cognitoUserId로 요청자(User) 조회
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 워크스페이스에 멤버인지 확인
        // requestUser.getId() 사용
        WorkspaceMember member = workspaceMemberRepository.findByUserIdAndWorkspaceId(requestUser.getId(), workspaceId)
                .orElseThrow(() -> new AccessDeniedException(ErrorCode.WORKSPACE_ACCESS_DENIED));

        // 멤버인데, Owner가 아니면 프로젝트 삭제 거부(권한 없음)
        if (member.getRole() == WorkspaceMember.WorkspaceRole.MEMBER) {
            log.warn("프로젝트 삭제 권한 거부: userId={}는 MEMBER임", requestUser.getId());
            throw new AccessDeniedException(ErrorCode.PROJECT_ACCESS_DENIED, "프로젝트 삭제 권한이 없습니다.");
        }

        Project project = getProjectAndCheckOwnership(workspaceId, projectId);

        log.info("자식 엔티티 Soft Delete 시작: projectId={}", projectId);

        // 2-1. 백로그 Soft Delete
        List<Backlog> backlogs = backlogRepository.findAllByProjectId(projectId); // (Repository에 이 메소드 추가 필요)
        backlogs.forEach(backlog -> {
            // (Backlog의 @SQLDelete가 동작함)
            backlogRepository.delete(backlog);
        });

        // 2-2. 스프린트 Soft Delete
        List<Sprint> sprints = sprintRepository.findAllByProjectId(projectId); //
        sprints.forEach(sprint -> {
            // (Sprint의 @SQLDelete가 동작함)
            sprintRepository.delete(sprint);
        });

        // 2-3. 프로젝트 멤버 Soft Delete (ProjectMember에도 @SQLDelete 적용 필요)
        List<ProjectMember> members = projectMemberRepository.findAllByProjectId(projectId); // (Repository에 이 메소드 추가 필요)
        members.forEach(pm -> {
            projectMemberRepository.delete(pm);
        });

        projectRepository.delete(project);
        log.info("프로젝트 삭제 완료: projectId={}", projectId);
    }

    // --- 공통 헬퍼 메소드 ---

    // (UserServiceImpl에서 가져옴)
    private User findByCognitoUserIdInternal(String cognitoUserId) {
        return userRepository.findByCognitoUserId(cognitoUserId) //
                .orElseThrow(() -> {
                    log.error("데이터 불일치: cognitoUserId {}에 해당하는 사용자가 DB에 없습니다.", cognitoUserId);
                    return new EntityNotFoundException(ErrorCode.USER_NOT_FOUND, "사용자 정보를 찾을 수 없습니다.");
                });
    }


    // 워크스페이스 접근 권한 확인
    private Workspace checkWorkspaceAccess(User user, String workspaceId) {
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        //user.getId() 사용
        if (!workspaceMemberRepository.existsByUserIdAndWorkspaceId(user.getId(), workspaceId)) {
            log.warn("워크스페이스 접근 거부: userId={}, workspaceId={}", user.getId(), workspaceId);
            throw new AccessDeniedException(ErrorCode.WORKSPACE_ACCESS_DENIED);
        }
        return workspace;
    }

    // 프로젝트 조회 및 워크스페이스 소유권 확인
    private Project getProjectAndCheckOwnership(String workspaceId, Long projectId) {
        Project project = projectRepository.findById(projectId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.PROJECT_NOT_FOUND));
        if (!project.getWorkspace().getId().equals(workspaceId)) { //
            log.warn("프로젝트 접근 거부: 워크스페이스 불일치. requestedWsId={}, projectWsId={}", workspaceId, project.getWorkspace().getId());
            throw new AccessDeniedException(ErrorCode.PROJECT_ACCESS_DENIED);
        }
        return project;
    }
}