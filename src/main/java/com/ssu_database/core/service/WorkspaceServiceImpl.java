package com.ssu_database.core.service;

import com.ssu_database.core.domain.User;
import com.ssu_database.core.domain.Workspace;
import com.ssu_database.core.domain.WorkspaceMember;
import com.ssu_database.core.dto.request.WorkspaceCreateRequest;
import com.ssu_database.core.dto.response.SubdomainCheckResponse;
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
}

