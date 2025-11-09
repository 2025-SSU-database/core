package com.ssu_database.core.exception;

import lombok.Getter;

//비즈니스 로직에서 발생하는 모든 예외의 부모가 되는 클래스
//RuntimeException을 상속받아 언체크 예외(try-catch문 안 써도 됨)로 처리
@Getter
public class BusinessException extends RuntimeException {
    private final ErrorCode errorCode;

    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    public BusinessException(ErrorCode errorCode, String message) {
        super(message);
        this.errorCode = errorCode;
    }
}

