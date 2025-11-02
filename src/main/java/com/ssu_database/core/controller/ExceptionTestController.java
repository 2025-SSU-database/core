package com.ssu_database.core.controller;

import com.ssu_database.core.exception.ErrorCode;
import com.ssu_database.core.exception.custom.EntityNotFoundException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/test")
public class ExceptionTestController {

    /**
     * 예외 처리 테스트 - EntityNotFoundException
     */
    @GetMapping("/exception/not-found")
    public ResponseEntity<Void> testNotFoundException() {
        throw new EntityNotFoundException(ErrorCode.USER_NOT_FOUND);
    }

    /**
     * 예외 처리 테스트 - 타입 불일치
     * 사용법: GET /api/test/exception/type/abc (숫자가 아닌 값 전달)
     */
    @GetMapping("/exception/type/{id}")
    public ResponseEntity<Map<String, Object>> testTypeMismatch(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        response.put("id", id);
        response.put("message", "정상 처리");
        return ResponseEntity.ok(response);
    }

    /**
     * 정상 응답 테스트
     */
    @GetMapping("/success")
    public ResponseEntity<Map<String, String>> testSuccess() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "예외 처리 구조가 정상적으로 적용되었습니다!");
        return ResponseEntity.ok(response);
    }
}

