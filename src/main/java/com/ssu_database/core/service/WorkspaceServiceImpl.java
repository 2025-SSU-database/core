package com.ssu_database.core.service;

import com.ssu_database.core.domain.User;
import com.ssu_database.core.domain.Workspace;
import com.ssu_database.core.domain.WorkspaceMember;
import com.ssu_database.core.dto.request.WorkspaceCreateRequest;
import com.ssu_database.core.dto.request.WorkspaceMemberUpdateRoleRequest;
import com.ssu_database.core.dto.request.WorkspaceUpdateRequest;
import com.ssu_database.core.dto.response.SubdomainCheckResponse;
import com.ssu_database.core.dto.response.WorkspaceMemberResponse;
import com.ssu_database.core.dto.response.WorkspaceResponse;
import com.ssu_database.core.exception.ErrorCode;
import com.ssu_database.core.exception.custom.AccessDeniedException;
import com.ssu_database.core.exception.custom.DuplicateEntityException;
import com.ssu_database.core.exception.custom.EntityNotFoundException;
import com.ssu_database.core.repository.UserRepository;
import com.ssu_database.core.repository.WorkspaceMemberRepository;
import com.ssu_database.core.repository.WorkspaceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class WorkspaceServiceImpl implements WorkspaceService {

    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository workspaceMemberRepository;
    private final UserRepository userRepository;

    @Override
    public SubdomainCheckResponse checkSubdomainAvailability(String subdomain) {
        log.debug("서브도메인 중복 체크: subdomain={}", subdomain);

        boolean exists = workspaceRepository.existsBySubdomain(subdomain);

        if (exists) {
            return SubdomainCheckResponse.unavailable(subdomain);
        }

        return SubdomainCheckResponse.available(subdomain);
    }

    @Override
    @Transactional
    public WorkspaceResponse create(Long userId, WorkspaceCreateRequest request) {
        log.info("워크스페이스 생성 요청: userId={}, subdomain={}", userId, request.getSubdomain());

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.USER_NOT_FOUND));

        if (workspaceRepository.existsBySubdomain(request.getSubdomain())) {
            throw new DuplicateEntityException(ErrorCode.DUPLICATE_SUBDOMAIN);
        }

        Workspace workspace = Workspace.builder()
                .id(UUID.randomUUID().toString())
                .name(request.getName())
                .subdomain(request.getSubdomain())
                .build();

        Workspace savedWorkspace = workspaceRepository.save(workspace);
        log.info("워크스페이스 생성 완료: workspaceId={}, subdomain={}",
                savedWorkspace.getId(), savedWorkspace.getSubdomain());

        WorkspaceMember member = WorkspaceMember.builder()
                .user(user)
                .workspace(savedWorkspace)
                .role(WorkspaceMember.WorkspaceRole.OWNER)
                .joinedAt(LocalDateTime.now())
                .build();

        workspaceMemberRepository.save(member);
        log.info("워크스페이스 소유자 등록 완료: userId={}, workspaceId={}, role=OWNER",
                userId, savedWorkspace.getId());

        return WorkspaceResponse.from(savedWorkspace, WorkspaceMember.WorkspaceRole.OWNER);
    }

    @Override
    public WorkspaceResponse findById(String workspaceId) {
        log.debug("워크스페이스 조회: workspaceId={}", workspaceId);

        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        return WorkspaceResponse.from(workspace);
    }

    @Override
    public WorkspaceResponse findBySubdomain(String subdomain) {
        log.debug("서브도메인으로 워크스페이스 조회: subdomain={}", subdomain);

        Workspace workspace = workspaceRepository.findBySubdomain(subdomain)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        return WorkspaceResponse.from(workspace);
    }

    @Override
    public List<WorkspaceResponse> getUserWorkspaces(Long userId) {
        log.debug("사용자 워크스페이스 목록 조회: userId={}", userId);

        if (!userRepository.existsById(userId)) {
            throw new EntityNotFoundException(ErrorCode.USER_NOT_FOUND);
        }

        List<WorkspaceMember> members = workspaceMemberRepository.findByUserId(userId);

        return members.stream()
                .filter(member -> member.getLeftAt() == null)
                .map(member -> WorkspaceResponse.from(member.getWorkspace(), member.getRole()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void delete(String workspaceId, Long userId) {
        log.info("워크스페이스 삭제 요청: workspaceId={}, userId={}", workspaceId, userId);

        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        WorkspaceMember member = workspaceMemberRepository.findByUserIdAndWorkspaceId(userId, workspaceId)
                .orElseThrow(() -> new AccessDeniedException(ErrorCode.WORKSPACE_ACCESS_DENIED));

        if (member.getRole() != WorkspaceMember.WorkspaceRole.OWNER) {
            throw new AccessDeniedException(ErrorCode.WORKSPACE_ACCESS_DENIED);
        }

        workspaceRepository.delete(workspace);

        log.info("워크스페이스 삭제 완료: workspaceId={}", workspaceId);
    }

    @Override
    @Transactional
    public WorkspaceMemberResponse updateMemberRole(Long requesterId, String workspaceId, Long memberId, WorkspaceMemberUpdateRoleRequest request) {
        log.info("워크스페이스 멤버 역할 변경 요청: requesterId={}, workspaceId={}, targetMemberId={}", requesterId, workspaceId, memberId);

        // 1. 요청자가 OWNER인지 확인
        WorkspaceMember requester = workspaceMemberRepository.findByUserIdAndWorkspaceId(requesterId, workspaceId)
                .orElseThrow(() -> new AccessDeniedException(ErrorCode.WORKSPACE_ACCESS_DENIED));

        if (requester.getRole() != WorkspaceMember.WorkspaceRole.OWNER) {
            log.warn("멤버 역할 변경 권한 거부: 요청자(userId={})가 OWNER가 아님", requesterId);
            throw new AccessDeniedException(ErrorCode.WORKSPACE_ACCESS_DENIED, "워크스페이스 OWNER만 역할을 변경할 수 있습니다.");
        }

        // 2. 역할을 변경할 대상 멤버 조회
        WorkspaceMember targetMember = workspaceMemberRepository.findById(memberId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_MEMBER_NOT_FOUND));

        // 3. (중요) 대상 멤버가 이 워크스페이스 소속이 맞는지 확인
        if (!targetMember.getWorkspace().getId().equals(workspaceId)) {
            log.warn("멤버 역할 변경 실패: 대상 멤버(memberId={})가 해당 워크스페이스(workspaceId={}) 소속이 아님", memberId, workspaceId);
            throw new AccessDeniedException(ErrorCode.WORKSPACE_ACCESS_DENIED, "대상이 이 워크스페이스의 멤버가 아닙니다.");
        }

        // 4. (중요) OWNER의 역할은 변경할 수 없음
        if (targetMember.getRole() == WorkspaceMember.WorkspaceRole.OWNER) {
            throw new AccessDeniedException(ErrorCode.ACCESS_DENIED, "워크스페이스 OWNER의 역할은 변경할 수 없습니다.");
        }

        // 5. 역할 변경 (Dirty Checking으로 자동 UPDATE)
        targetMember.setRole(request.getRole());
        log.info("멤버 역할 변경 완료: targetMemberId={}가 {}로 변경됨", memberId, request.getRole().name());

        return WorkspaceMemberResponse.from(targetMember);
    }

    @Override
    @Transactional
    public WorkspaceResponse updateWorkspace(Long userId, String workspaceId, WorkspaceUpdateRequest request) {
        log.info("워크스페이스 수정 요청: userId={}, workspaceId={}", userId, workspaceId);

        // 1. 워크스페이스 조회
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        // 2. 권한 검사 (요청자가 ADMIN 또는 OWNER인지 확인)
        WorkspaceMember member = workspaceMemberRepository.findByUserIdAndWorkspaceId(userId, workspaceId)
                .orElseThrow(() -> new AccessDeniedException(ErrorCode.WORKSPACE_ACCESS_DENIED));

        if (member.getRole() == WorkspaceMember.WorkspaceRole.MEMBER) {
            log.warn("워크스페이스 수정 권한 거부: userId={}는 MEMBER임", userId);
            throw new AccessDeniedException(ErrorCode.WORKSPACE_ACCESS_DENIED, "워크스페이스 관리자(Admin) 또는 소유자(Owner)만 수정할 수 있습니다.");
        }

        // 3. 엔티티 내부 메소드를 호출하여 이름 변경
        workspace.updateName(request.getName());

        // 4. @Transactional에 의해 Dirty Checking으로 자동 UPDATE
        log.info("워크스페이스 이름 수정 완료: workspaceId={}", workspaceId);

        return WorkspaceResponse.from(workspace, member.getRole());
    }
}

