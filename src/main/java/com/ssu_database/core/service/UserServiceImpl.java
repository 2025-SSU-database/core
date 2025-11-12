package com.ssu_database.core.service;

import com.ssu_database.core.domain.User;
import com.ssu_database.core.dto.request.UserCreateRequest;
import com.ssu_database.core.dto.request.UserUpdateRequest;
import com.ssu_database.core.dto.response.SubdomainCheckResponse;
import com.ssu_database.core.dto.response.UserResponse;
import com.ssu_database.core.exception.ErrorCode;
import com.ssu_database.core.exception.custom.AccessDeniedException;
import com.ssu_database.core.exception.custom.DuplicateEntityException;
import com.ssu_database.core.exception.custom.EntityNotFoundException;
import com.ssu_database.core.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Override
    public UserResponse findById(Long id) {
        log.debug("사용자 조회 요청: id={}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.USER_NOT_FOUND));
        return UserResponse.simpleFrom(user);
    }

    @Override
    public UserResponse findByEmail(String email) {
        log.debug("이메일로 사용자 조회: email={}", email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.USER_NOT_FOUND));
        return UserResponse.simpleFrom(user);
    }

    @Override
    public UserResponse findByName(String name){
        log.debug("이름으로 사용자 조회: name={}", name);
        User user = userRepository.findByName(name)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.USER_NOT_FOUND));
        return UserResponse.simpleFrom(user);
    }

    @Override
    public SubdomainCheckResponse checkSubdomainAvailability(String subdomain) {
        log.debug("서브도메인 중복 체크: subdomain={}", subdomain);
        boolean exists = userRepository.existsBySubdomain(subdomain);
        if (exists) {
            return SubdomainCheckResponse.unavailable(subdomain);
        }
        return SubdomainCheckResponse.available(subdomain);
    }

    @Override
    @Transactional
    public UserResponse create(UserCreateRequest request) {
        log.info("사용자 생성 요청: email={}", request.getEmail());

        // 이메일 중복 체크
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEntityException(ErrorCode.DUPLICATE_EMAIL);
        }

        // Cognito User ID 중복 체크
        if (userRepository.existsByCognitoUserId(request.getCognitoUserId())) {
            throw new DuplicateEntityException(ErrorCode.DUPLICATE_COGNITO_USER_ID);
        }

        // 서브도메인 중복체크
        if(userRepository.existsBySubdomain(request.getSubdomain())) {
            throw new DuplicateEntityException(ErrorCode.DUPLICATE_SUBDOMAIN);
        }

        User user = User.builder()
                .email(request.getEmail())
                .name(request.getName())
                .subdomain(request.getSubdomain())
                .cognitoUserId(request.getCognitoUserId())
                .avatarUrl(request.getAvatarUrl())
                .preferredLanguage(request.getPreferredLanguage())
                .build();

        User savedUser = userRepository.save(user);
        log.info("사용자 생성 완료: id={}, email={}", savedUser.getId(), savedUser.getEmail());

        return UserResponse.from(savedUser);
    }

    @Override
    @Transactional
    public UserResponse update(String cognitoUserId, Long id, UserUpdateRequest request) {
        log.info("사용자 정보 수정 요청: id={}", id);

        // 기존 사용자 조회
        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.USER_NOT_FOUND));

        // 권한 체크: 본인만 수정 가능
        User requestUser = findByCognitoUserIdInternal(cognitoUserId);

        if (!requestUser.getId().equals(existingUser.getId())) {
            // (나중에 관리자(Admin) 기능이 추가되면, 관리자인지 여부도 여기서 체크합니다)
            log.warn("사용자 정보 수정 권한 거부: cognitoUserId={}가 id={} 수정을 시도함", cognitoUserId, id);
            throw new AccessDeniedException(ErrorCode.ACCESS_DENIED, "본인의 정보만 수정할 수 있습니다.");
        }

        // 이메일 변경 시 중복 체크 (더 안전한 방식)
        if (request.getEmail() != null && !existingUser.getEmail().equals(request.getEmail())) {
            userRepository.findByEmail(request.getEmail())
                    .ifPresent(user -> {
                        if (!user.getId().equals(id)) {
                            throw new DuplicateEntityException(ErrorCode.DUPLICATE_EMAIL);
                        }
                    });
            existingUser.setEmail(request.getEmail());
        }

        // 부분 업데이트 지원 (null이 아닌 값만 업데이트)
        if (request.getName() != null) {
            existingUser.setName(request.getName());
        }
        if (request.getAvatarUrl() != null) {
            existingUser.setAvatarUrl(request.getAvatarUrl());
        }
        if (request.getPreferredLanguage() != null) {
            existingUser.setPreferredLanguage(request.getPreferredLanguage());
        }

        log.info("사용자 정보 수정 완료: id={}", id);

        return UserResponse.simpleFrom(existingUser);
    }

    @Override
    @Transactional
    public void delete(String cognitoUserId, Long id) {
        log.info("사용자 삭제 요청: id={}", id);

        User requestUser = findByCognitoUserIdInternal(cognitoUserId);
        User userToDelete = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(ErrorCode.USER_NOT_FOUND));

        // 권한 체크: 본인만 삭제 가능
        if (!requestUser.getId().equals(userToDelete.getId())) {
            // (관리자 기능 추가 시, 여기서 체크)
            log.warn("사용자 삭제 권한 거부: cognitoUserId={}가 id={} 삭제를 시도함", cognitoUserId, id);
            throw new AccessDeniedException(ErrorCode.ACCESS_DENIED, "본인만 삭제할 수 있습니다.");
        }

        // @SQLDelete에 의해 자동으로 UPDATE users SET deleted_at = ... 실행
        userRepository.delete(userToDelete);

        log.info("사용자 삭제 완료: id={}", id);
    }

    @Override
    @Transactional
    public UserResponse getMyInfo(String cognitoUserId) {
        log.debug("내 정보 조회 요청: userId={}", cognitoUserId);
        User user = findByCognitoUserIdInternal(cognitoUserId);
        return UserResponse.from(user);
    }

    private User findByCognitoUserIdInternal(String cognitoUserId) {
        return userRepository.findByCognitoUserId(cognitoUserId)
                .orElseThrow(() -> {
                    // Gateway에서 토큰을 검증하고 ID를 넘겼는데 DB에 없다면 심각한 데이터 불일치
                    log.error("데이터 불일치: cognitoUserId {}에 해당하는 사용자가 DB에 없습니다.", cognitoUserId);
                    return new EntityNotFoundException(ErrorCode.USER_NOT_FOUND, "사용자 정보를 찾을 수 없습니다.");
                });
    }

}
