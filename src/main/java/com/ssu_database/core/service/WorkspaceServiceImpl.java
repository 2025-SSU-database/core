package com.ssu_database.core.service;

import com.ssu_database.core.domain.User;
import com.ssu_database.core.domain.Workspace;
import com.ssu_database.core.domain.WorkspaceMember;
import com.ssu_database.core.dto.request.WorkspaceCreateRequest;
import com.ssu_database.core.dto.request.WorkspaceInviteRequest;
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
import java.util.Optional;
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
    @Transactional
    public WorkspaceResponse create(String cognitoUserId, WorkspaceCreateRequest request) {
        log.info("워크스페이스 생성 요청: cognitoUserId={}", cognitoUserId);

        //cognitoUserId로 User 조회
        User user = findByCognitoUserIdInternal(cognitoUserId);

        Workspace workspace = Workspace.builder()
                .id(UUID.randomUUID().toString())
                .name(request.getName())
                .build();

        Workspace savedWorkspace = workspaceRepository.save(workspace);
        log.info("워크스페이스 생성 완료: workspaceId={}", savedWorkspace.getId());

        WorkspaceMember member = WorkspaceMember.builder()
                .user(user) // 조회한 user 객체 사용
                .workspace(savedWorkspace)
                .role(WorkspaceMember.WorkspaceRole.OWNER)
                .joinedAt(LocalDateTime.now())
                .build();

        workspaceMemberRepository.save(member);
        log.info("워크스페이스 소유자 등록 완료: userId={}, workspaceId={}, role=OWNER",
                user.getId(), savedWorkspace.getId());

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
    public List<WorkspaceResponse> getUserWorkspaces(String cognitoUserId) {
        log.debug("사용자 워크스페이스 목록 조회: cognitoUserId={}", cognitoUserId);

        // cognitoUserId로 User 조회
        User user = findByCognitoUserIdInternal(cognitoUserId);

        // user.getId() 사용
        List<WorkspaceMember> members = workspaceMemberRepository.findByUserId(user.getId());

        return members.stream()
                .filter(member -> member.getLeftAt() == null)
                .map(member -> WorkspaceResponse.from(member.getWorkspace(), member.getRole()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void delete(String workspaceId, String cognitoUserId) {
        log.info("워크스페이스 삭제 요청: workspaceId={}, cognitoUserId={}", workspaceId, cognitoUserId);

        // cognitoUserId로 User 조회
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        // requestUser.getId() 사용
        WorkspaceMember member = workspaceMemberRepository.findByUserIdAndWorkspaceId(requestUser.getId(), workspaceId)
                .orElseThrow(() -> new AccessDeniedException(ErrorCode.WORKSPACE_ACCESS_DENIED));

        if (member.getRole() != WorkspaceMember.WorkspaceRole.OWNER) {
            throw new AccessDeniedException(ErrorCode.WORKSPACE_ACCESS_DENIED);
        }

        workspaceRepository.delete(workspace);
        log.info("워크스페이스 삭제 완료: workspaceId={}", workspaceId);
    }

    @Override
    @Transactional
    public WorkspaceMemberResponse updateMemberRole(String cognitoUserId, String workspaceId, Long memberId, WorkspaceMemberUpdateRoleRequest request) {
        log.info("워크스페이스 멤버 역할 변경 요청: cognitoUserId={}, workspaceId={}, targetMemberId={}", cognitoUserId, workspaceId, memberId);

        // 1. 요청자 조회
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 2. 대상 멤버 존재 확인 (권한 검증 전에 먼저!)
        WorkspaceMember targetMember = workspaceMemberRepository.findById(memberId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_MEMBER_NOT_FOUND));

        // 3. 대상 멤버가 이 워크스페이스 소속이 맞는지 확인
        if (!targetMember.getWorkspace().getId().equals(workspaceId)) {
            log.warn("멤버 역할 변경 실패: 대상 멤버(memberId={})가 해당 워크스페이스(workspaceId={}) 소속이 아님", memberId, workspaceId);
            throw new EntityNotFoundException(ErrorCode.WORKSPACE_MEMBER_NOT_FOUND, "대상이 이 워크스페이스의 멤버가 아닙니다.");
        }

        // 4. 요청자가 OWNER인지 확인 (대상 멤버가 존재할 때만)
        WorkspaceMember requester = workspaceMemberRepository.findByUserIdAndWorkspaceId(requestUser.getId(), workspaceId)
                .orElseThrow(() -> new AccessDeniedException(ErrorCode.WORKSPACE_ACCESS_DENIED));

        if (requester.getRole() != WorkspaceMember.WorkspaceRole.OWNER) {
            log.warn("멤버 역할 변경 권한 거부: 요청자(userId={})가 OWNER가 아님", requestUser.getId());
            throw new AccessDeniedException(ErrorCode.WORKSPACE_ACCESS_DENIED, "워크스페이스 OWNER만 역할을 변경할 수 있습니다.");
        }

        // 5. OWNER의 역할은 변경할 수 없음
        if (targetMember.getRole() == WorkspaceMember.WorkspaceRole.OWNER) {
            throw new AccessDeniedException(ErrorCode.ACCESS_DENIED, "워크스페이스 OWNER의 역할은 변경할 수 없습니다.");
        }

        // 6. OWNER로 역할을 변경하려는 시도 방지
        if (request.getRole() == WorkspaceMember.WorkspaceRole.OWNER) {
            log.warn("멤버 역할 변경 실패: OWNER로 역할 변경 시도 - memberId={}", memberId);
            throw new AccessDeniedException(ErrorCode.ACCESS_DENIED, "멤버를 OWNER로 변경할 수 없습니다. 워크스페이스에는 한 명의 OWNER만 존재할 수 있습니다.");
        }

        // 7. 역할 변경 (Dirty Checking으로 자동 UPDATE)
        targetMember.setRole(request.getRole());
        log.info("멤버 역할 변경 완료: targetMemberId={}가 {}로 변경됨", memberId, request.getRole().name());

        return WorkspaceMemberResponse.from(targetMember);
    }

    @Override
    @Transactional
    public WorkspaceResponse updateWorkspace(String cognitoUserId, String workspaceId, WorkspaceUpdateRequest request) {
        log.info("워크스페이스 수정 요청: cognitoUserId={}, workspaceId={}", cognitoUserId, workspaceId);

        // cognitoUserId로 요청자 조회
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 워크스페이스 조회
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        // 권한 검사 (요청자가 ADMIN 또는 OWNER인지 확인)
        WorkspaceMember member = workspaceMemberRepository.findByUserIdAndWorkspaceId(requestUser.getId(), workspaceId)
                .orElseThrow(() -> new AccessDeniedException(ErrorCode.WORKSPACE_ACCESS_DENIED));

        if (member.getRole() == WorkspaceMember.WorkspaceRole.MEMBER) {
            log.warn("워크스페이스 수정 권한 거부: userId={}는 MEMBER임", requestUser.getId());
            throw new AccessDeniedException(ErrorCode.WORKSPACE_ACCESS_DENIED, "워크스페이스 관리자(Admin) 또는 소유자(Owner)만 수정할 수 있습니다.");
        }

        // 4. 엔티티 내부 메소드를 호출하여 이름 변경
        // Workspace.java에 'updateName(String name)' 메소드가 있어야 합니다.
        workspace.updateName(request.getName());

        // 5. @Transactional에 의해 Dirty Checking으로 자동 UPDATE
        log.info("워크스페이스 이름 수정 완료: workspaceId={}", workspaceId);

        return WorkspaceResponse.from(workspace, member.getRole());
    }

    // --- inviteMember 메소드는 이미 cognitoUserId를 사용하므로 수정 없음 ---
    @Override
    @Transactional
    public WorkspaceMemberResponse inviteMember(String cognitoUserId, String workspaceId, WorkspaceInviteRequest request) {

        log.info("워크스페이스 멤버 초대 요청: workspaceId={}, targetEmail={}", workspaceId, request.getEmail());

        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        User targetUser = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.USER_NOT_FOUND, "초대할 사용자를 이메일로 찾을 수 없습니다."));

        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        WorkspaceMember requesterMembership = workspaceMemberRepository.findByUserIdAndWorkspaceId(requestUser.getId(), workspaceId)
                .orElseThrow(() -> new AccessDeniedException(ErrorCode.WORKSPACE_ACCESS_DENIED));

        if (requesterMembership.getRole() == WorkspaceMember.WorkspaceRole.MEMBER) {
            log.warn("멤버 초대 권한 거부: userId={}는 MEMBER임", requestUser.getId());
            throw new AccessDeniedException(ErrorCode.WORKSPACE_ACCESS_DENIED, "워크스페이스 관리자(Admin) 또는 소유자(Owner)만 멤버를 초대할 수 있습니다.");
        }

        Optional<WorkspaceMember> targetMembershipOpt = workspaceMemberRepository.findByUserIdAndWorkspaceId(targetUser.getId(), workspaceId);

        WorkspaceMember targetMembership;

        if (targetMembershipOpt.isPresent()) {
            targetMembership = targetMembershipOpt.get();
            if (targetMembership.getLeftAt() == null) {
                log.warn("멤버 초대 실패: userId={}는 이미 워크스페이스 멤버임", targetUser.getId());
                // ErrorCode.java에 DUPLICATE_ENTITY가 있어야 합니다.
                throw new DuplicateEntityException(ErrorCode.DUPLICATE_ENTITY, "이미 워크스페이스에 속한 멤버입니다.");
            }
            log.info("기존 멤버 재초대: userId={}", targetUser.getId());
            targetMembership.setRole(request.getRole());
            targetMembership.setJoinedAt(LocalDateTime.now());
            targetMembership.setLeftAt(null);
        } else {
            log.info("신규 멤버 초대: userId={}", targetUser.getId());
            targetMembership = WorkspaceMember.builder()
                    .user(targetUser)
                    .workspace(workspace)
                    .role(request.getRole())
                    .joinedAt(LocalDateTime.now())
                    .build();
        }

        WorkspaceMember savedMember = workspaceMemberRepository.save(targetMembership);

        log.info("멤버 초대/등록 완료: memberId={}", savedMember.getId());

        return WorkspaceMemberResponse.from(savedMember);
    }

    @Override
    public List<WorkspaceMemberResponse> getMembers(String cognitoUserId, String workspaceId) {
        log.info("워크스페이스 멤버 목록 조회 요청: cognitoUserId={}, workspaceId={}", cognitoUserId, workspaceId);

        // 1. 요청자 검증
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 2. 워크스페이스 검증
        workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        // 3. 요청자가 워크스페이스 멤버인지 확인
        workspaceMemberRepository
                .findByUserIdAndWorkspaceId(requestUser.getId(), workspaceId)
                .orElseThrow(() -> {
                    log.warn("워크스페이스 멤버가 아닌 사용자의 멤버 목록 조회 시도: userId={}, workspaceId={}",
                            requestUser.getId(), workspaceId);
                    return new EntityNotFoundException(ErrorCode.WORKSPACE_MEMBER_NOT_FOUND);
                });

        // 4. 워크스페이스의 모든 멤버 조회 (leftAt이 null인 멤버만)
        List<WorkspaceMember> members = workspaceMemberRepository.findByWorkspaceId(workspaceId)
                .stream()
                .filter(member -> member.getLeftAt() == null)
                .collect(Collectors.toList());

        log.info("워크스페이스 멤버 목록 조회 성공: workspaceId={}, memberCount={}", workspaceId, members.size());

        return members.stream()
                .map(WorkspaceMemberResponse::from)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void removeMember(String cognitoUserId, String workspaceId, Long memberId) {
        log.info("워크스페이스 멤버 삭제 요청: cognitoUserId={}, workspaceId={}, memberId={}",
                cognitoUserId, workspaceId, memberId);

        // 1. 요청자 검증
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        // 2. 워크스페이스 검증
        workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        // 3. 삭제 대상 멤버 조회
        WorkspaceMember targetMember = workspaceMemberRepository.findById(memberId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_MEMBER_NOT_FOUND));

        // 4. 대상 멤버가 해당 워크스페이스 소속인지 확인
        if (!targetMember.getWorkspace().getId().equals(workspaceId)) {
            log.warn("멤버 삭제 실패: 대상 멤버(memberId={})가 해당 워크스페이스(workspaceId={}) 소속이 아님",
                    memberId, workspaceId);
            throw new EntityNotFoundException(ErrorCode.WORKSPACE_MEMBER_NOT_FOUND,
                    "대상이 이 워크스페이스의 멤버가 아닙니다.");
        }

        // 5. 요청자 권한 확인 (OWNER 또는 ADMIN만 삭제 가능)
        WorkspaceMember requester = workspaceMemberRepository
                .findByUserIdAndWorkspaceId(requestUser.getId(), workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_MEMBER_NOT_FOUND));

        if (requester.getRole() == WorkspaceMember.WorkspaceRole.MEMBER) {
            log.warn("권한 없는 사용자의 멤버 삭제 시도: userId={}, role={}",
                    requestUser.getId(), requester.getRole());
            throw new AccessDeniedException(ErrorCode.WORKSPACE_PERMISSION_DENIED,
                    "멤버 삭제 권한이 없습니다.");
        }

        // 6. OWNER는 삭제할 수 없음
        if (targetMember.getRole() == WorkspaceMember.WorkspaceRole.OWNER) {
            log.warn("OWNER 삭제 시도: memberId={}", memberId);
            throw new AccessDeniedException(ErrorCode.WORKSPACE_PERMISSION_DENIED,
                    "OWNER는 삭제할 수 없습니다.");
        }

        // 7. 자기 자신은 삭제할 수 없음
        if (targetMember.getUser().getId().equals(requestUser.getId())) {
            log.warn("자기 자신 삭제 시도: userId={}", requestUser.getId());
            throw new AccessDeniedException(ErrorCode.WORKSPACE_PERMISSION_DENIED,
                    "자기 자신은 삭제할 수 없습니다.");
        }

        // 8. 멤버 삭제 (leftAt 설정)
        targetMember.setLeftAt(LocalDateTime.now());
        workspaceMemberRepository.save(targetMember);

        log.info("워크스페이스 멤버 삭제 완료: memberId={}, workspaceId={}", memberId, workspaceId);
    }

    // --- 헬퍼 메소드 ---
    private User findByCognitoUserIdInternal(String cognitoUserId) {
        return userRepository.findByCognitoUserId(cognitoUserId)
                .orElseThrow(() -> {
                    log.error("데이터 불일치: cognitoUserId {}에 해당하는 사용자가 DB에 없습니다.", cognitoUserId);
                    return new EntityNotFoundException(ErrorCode.USER_NOT_FOUND, "사용자 정보를 찾을 수 없습니다.");
                });
    }
}