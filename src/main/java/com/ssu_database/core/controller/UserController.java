package com.ssu_database.core.controller;

import com.ssu_database.core.dto.request.UserCreateRequest;
import com.ssu_database.core.dto.request.UserUpdateRequest;
import com.ssu_database.core.dto.response.UserResponse;
import com.ssu_database.core.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    //본인 정보 조회
    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMyInfo(
            @RequestHeader("X-User-Id") Long userId) {
        return ResponseEntity.ok(userService.getMyInfo(userId));
    }
    // 사용자 ID로 조회
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUser(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        return ResponseEntity.ok(userService.findById(id));
    }

    // e-mail로 사용자 조회
    @GetMapping("/email/{email}")
    public ResponseEntity<UserResponse> getUserByEmail(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable String email) {
        return ResponseEntity.ok(userService.findByEmail(email));
    }

    // 이름으로 사용자 조회
    @GetMapping("/name/{name}")
    public ResponseEntity<UserResponse> getUserByName(
            @RequestHeader("X-User-Id") Long userId,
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
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request) {
        return ResponseEntity.ok(userService.update(userId, id, request));
    }

    // 사용자 삭제
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long id) {
        userService.delete(userId, id);
        return ResponseEntity.noContent().build();
    }
}
