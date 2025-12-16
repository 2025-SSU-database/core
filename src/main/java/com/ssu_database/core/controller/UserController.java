package com.ssu_database.core.controller;

import com.ssu_database.core.dto.request.UserCreateRequest;
import com.ssu_database.core.dto.request.UserUpdateRequest;
import com.ssu_database.core.dto.response.SubdomainCheckResponse;
import com.ssu_database.core.dto.response.UserResponse;
import com.ssu_database.core.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    //본인 정보 조회
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMyInfo(
            Authentication authentication) {

        String cognitoUserId = authentication.getName();

        return ResponseEntity.ok(userService.getMyInfo(cognitoUserId));
    }
    // 사용자 ID로 조회
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(
            Authentication authentication,
            @PathVariable Long id) {

        String cognitoUserId = authentication.getName();

        return ResponseEntity.ok(userService.findById(id));
    }

    // e-mail로 사용자 조회
    @GetMapping("/email/{email}")
    public ResponseEntity<UserResponse> getUserByEmail(
            Authentication authentication,
            @PathVariable String email) {
        String cognitoUserId = authentication.getName();
        return ResponseEntity.ok(userService.findByEmail(email));
    }

    // 이름으로 사용자 조회
    @GetMapping("/name/{name}")
    public ResponseEntity<UserResponse> getUserByName(
            Authentication authentication,
            @PathVariable String name) {
        String cognitoUserId = authentication.getName();
        return ResponseEntity.ok(userService.findByName(name));
    }

    /**
     * 서브도메인 중복 체크
     * GET /api/workspaces/check-subdomain?subdomain=myworkspace
     */
    @GetMapping("/check-subdomain")
    public ResponseEntity<SubdomainCheckResponse> checkSubdomain(
            @RequestParam String subdomain) {
        return ResponseEntity.ok(userService.checkSubdomainAvailability(subdomain));
    }

    // 사용자 생성
    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            Authentication authentication,
            @Valid @RequestBody UserCreateRequest request) {

        String cognitoUserId = authentication.getName();

        // 요청 본문에서 받은 데이터와 헤더의 cognitoUserId를 결합하여 새로운 요청 객체 생성
        UserCreateRequest updatedRequest = UserCreateRequest.builder()
                .email(request.getEmail())
                .name(request.getName())
                .subdomain(request.getSubdomain())
                .cognitoUserId(cognitoUserId)  // 헤더에서 추출한 값으로 덮어쓰기
                .avatarUrl(request.getAvatarUrl())
                .preferredLanguage(request.getPreferredLanguage())
                .build();

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.create(updatedRequest));
    }

    // 사용자 정보 수정
    @PatchMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            Authentication authentication,
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request) {

        String cognitoUserId = authentication.getName();

        return ResponseEntity.ok(userService.update(cognitoUserId, id, request));
    }

    // 사용자 삭제
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            Authentication authentication,
            @PathVariable Long id) {

        String cognitoUserId = authentication.getName();

        userService.delete(cognitoUserId, id);
        return ResponseEntity.noContent().build();
    }
}
