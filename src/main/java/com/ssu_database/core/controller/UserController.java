package com.ssu_database.core.controller;

import com.ssu_database.core.dto.request.UserCreateRequest;
import com.ssu_database.core.dto.request.UserUpdateRequest;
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
            @RequestHeader("X-User-Id") String cognitoUserId,
            @PathVariable String email) {
        return ResponseEntity.ok(userService.findByEmail(email));
    }

    // 이름으로 사용자 조회
    @GetMapping("/name/{name}")
    public ResponseEntity<UserResponse> getUserByName(
            @RequestHeader("X-User-Id") String cognitoUserId,
            @PathVariable String name) {
        return ResponseEntity.ok(userService.findByName(name));
    }

    // 사용자 생성
    @PostMapping
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody UserCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(userService.create(request));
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
