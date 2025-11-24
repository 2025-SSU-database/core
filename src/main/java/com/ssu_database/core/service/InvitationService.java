package com.ssu_database.core.service;

import com.ssu_database.core.domain.User;
import com.ssu_database.core.domain.Workspace;
import com.ssu_database.core.domain.WorkspaceMember;
import com.ssu_database.core.dto.InvitationData;
import com.ssu_database.core.dto.response.InvitationVerifyResponse;
import com.ssu_database.core.exception.BusinessException;
import com.ssu_database.core.exception.ErrorCode;
import com.ssu_database.core.exception.custom.EntityNotFoundException;
import com.ssu_database.core.repository.UserRepository;
import com.ssu_database.core.repository.WorkspaceMemberRepository;
import com.ssu_database.core.repository.WorkspaceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InvitationService {

    private static final String INVITATION_KEY_PREFIX = "invitation:";
    private static final long INVITATION_TTL_HOURS = 24;

    private final RedisTemplate<String, Object> redisTemplate;
    private final UserRepository userRepository;
    private final WorkspaceRepository workspaceRepository;
    private final WorkspaceMemberRepository workspaceMemberRepository;
    private final EmailService emailService;

    /**
     * 워크스페이스 초대 전송
     */
    @Transactional
    public String sendInvitation(String inviterCognitoId, String workspaceId, String targetEmail) {
        log.info("초대 전송 시작: inviterCognitoId={}, workspaceId={}, targetEmail={}",
                inviterCognitoId, workspaceId, targetEmail);

        // 1. 초대자 검증
        User inviter = userRepository.findByCognitoUserId(inviterCognitoId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.USER_NOT_FOUND));
        log.info("초대자 확인: userId={}", inviter.getId());

        // 2. 워크스페이스 검증
        Workspace workspace = workspaceRepository.findById(workspaceId)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));
        log.info("워크스페이스 확인: workspaceId={}, workspaceName={}", workspace.getId(), workspace.getName());

        // 3. 초대자의 워크스페이스 멤버십 및 권한 검증
        WorkspaceMember inviterMembership = workspaceMemberRepository
                .findByUserIdAndWorkspaceId(inviter.getId(), workspaceId)
                .orElseThrow(() -> {
                    log.warn("워크스페이스 멤버가 아닌 사용자의 초대 시도: userId={}, workspaceId={}",
                            inviter.getId(), workspaceId);
                    return new BusinessException(ErrorCode.WORKSPACE_MEMBER_NOT_FOUND);
                });

        // 4. 초대 권한 검증 (ADMIN 또는 OWNER만 초대 가능)
        if (inviterMembership.getRole() == WorkspaceMember.WorkspaceRole.MEMBER) {
            log.warn("권한 없는 사용자의 초대 시도: userId={}, role={}",
                    inviter.getId(), inviterMembership.getRole());
            throw new BusinessException(ErrorCode.WORKSPACE_PERMISSION_DENIED);
        }
        log.info("초대자 권한 확인: role={}", inviterMembership.getRole());

        // 5. 초대 코드 생성
        String inviteCode = UUID.randomUUID().toString();
        log.info("초대 코드 생성: {}", inviteCode);

        // 6. Redis에 초대 정보 저장
        InvitationData invitationData = new InvitationData(
                targetEmail,
                workspaceId,
                inviter.getId()
        );

        String redisKey = INVITATION_KEY_PREFIX + inviteCode;
        redisTemplate.opsForValue().set(redisKey, invitationData, INVITATION_TTL_HOURS, TimeUnit.HOURS);
        log.info("Redis에 초대 정보 저장 완료: key={}, TTL={}시간", redisKey, INVITATION_TTL_HOURS);

        // 7. 이메일 전송 (비동기)
        emailService.sendInviteEmail(targetEmail, inviteCode, workspace.getName());

        log.info("초대 전송 완료: inviteCode={}", inviteCode);
        return inviteCode;
    }

    /**
     * 초대 코드 검증
     * 비회원도 호출 가능하며, 사용자 존재 여부를 함께 반환
     */
    public InvitationVerifyResponse verifyCode(String code) {
        log.info("초대 코드 검증: code={}", code);

        // 1. Redis에서 초대 정보 조회
        String redisKey = INVITATION_KEY_PREFIX + code;
        InvitationData data = (InvitationData) redisTemplate.opsForValue().get(redisKey);

        if (data == null) {
            log.warn("유효하지 않은 초대 코드: {}", code);
            throw new EntityNotFoundException(ErrorCode.INVITATION_NOT_FOUND);
        }

        // 2. 워크스페이스 정보 조회
        Workspace workspace = workspaceRepository.findById(data.getWorkspaceId())
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        // 3. 초대자 정보 조회
        User inviter = userRepository.findById(data.getInviterId())
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.USER_NOT_FOUND));

        // 4. 해당 이메일로 가입된 사용자가 있는지 확인
        boolean userExists = userRepository.findByEmail(data.getEmail()).isPresent();

        // 5. 이미 워크스페이스 멤버인지 확인 (사용자가 존재하는 경우에만)
        boolean isAlreadyMember = false;
        if (userExists) {
            User existingUser = userRepository.findByEmail(data.getEmail()).get();
            isAlreadyMember = workspaceMemberRepository.existsByUserIdAndWorkspaceId(
                    existingUser.getId(),
                    data.getWorkspaceId()
            );
        }

        log.info("초대 코드 검증 성공: email={}, workspaceId={}, userExists={}, isAlreadyMember={}",
                data.getEmail(), data.getWorkspaceId(), userExists, isAlreadyMember);

        return InvitationVerifyResponse.builder()
                .email(data.getEmail())
                .workspaceId(data.getWorkspaceId())
                .workspaceName(workspace.getName())
                .inviterId(data.getInviterId())
                .inviterName(inviter.getName())
                .userExists(userExists)
                .isAlreadyMember(isAlreadyMember)
                .build();
    }

    /**
     * 초대 수락
     */
    @Transactional
    public void acceptInvitation(String acceptingUserCognitoId, String code) {
        log.info("초대 수락 시작: acceptingUserCognitoId={}, code={}", acceptingUserCognitoId, code);

        // 1. Redis에서 초대 정보 조회
        String redisKey = INVITATION_KEY_PREFIX + code;
        InvitationData invitationData = (InvitationData) redisTemplate.opsForValue().get(redisKey);

        if (invitationData == null) {
            log.warn("유효하지 않은 초대 코드: {}", code);
            throw new EntityNotFoundException(ErrorCode.INVITATION_NOT_FOUND);
        }

        // 2. 수락하는 사용자 조회
        User acceptingUser = userRepository.findByCognitoUserId(acceptingUserCognitoId)
                .orElseThrow(() -> {
                    log.warn("사용자를 찾을 수 없음. 회원가입이 필요합니다: cognitoUserId={}", acceptingUserCognitoId);
                    return new EntityNotFoundException(ErrorCode.USER_NOT_FOUND);
                });
        log.info("수락 사용자 확인: userId={}, email={}", acceptingUser.getId(), acceptingUser.getEmail());

        // 3. 이메일 일치 검증
        // 초대받은 이메일과 현재 로그인한 사용자의 이메일이 일치하는지 확인
        if (!acceptingUser.getEmail().equalsIgnoreCase(invitationData.getEmail())) {
            log.warn("이메일 불일치: 초대받은 이메일={}, 로그인 이메일={}",
                    invitationData.getEmail(), acceptingUser.getEmail());
            throw new BusinessException(ErrorCode.INVITATION_EMAIL_MISMATCH);
        }

        // 4. 이미 멤버인지 확인
        boolean isAlreadyMember = workspaceMemberRepository.existsByUserIdAndWorkspaceId(
                acceptingUser.getId(),
                invitationData.getWorkspaceId()
        );

        if (isAlreadyMember) {
            log.warn("이미 워크스페이스 멤버: userId={}, workspaceId={}",
                    acceptingUser.getId(), invitationData.getWorkspaceId());
            throw new BusinessException(ErrorCode.INVITATION_ALREADY_MEMBER);
        }

        // 5. 워크스페이스 조회
        Workspace workspace = workspaceRepository.findById(invitationData.getWorkspaceId())
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.WORKSPACE_NOT_FOUND));

        // 6. WorkspaceMember 생성 및 저장
        WorkspaceMember newMember = WorkspaceMember.builder()
                .user(acceptingUser)
                .workspace(workspace)
                .role(WorkspaceMember.WorkspaceRole.MEMBER)
                .joinedAt(LocalDateTime.now())
                .build();

        workspaceMemberRepository.save(newMember);
        log.info("워크스페이스 멤버 추가 완료: userId={}, workspaceId={}, role={}",
                acceptingUser.getId(), workspace.getId(), newMember.getRole());

        // 7. Redis에서 초대 정보 삭제
        redisTemplate.delete(redisKey);
        log.info("초대 코드 삭제 완료: {}", redisKey);

        log.info("초대 수락 완료: userId={}, workspaceId={}", acceptingUser.getId(), workspace.getId());
    }
}

