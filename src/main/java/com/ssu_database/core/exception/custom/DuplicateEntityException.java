package com.ssu_database.core.exception.custom;

import com.ssu_database.core.exception.BusinessException;
import com.ssu_database.core.exception.ErrorCode;
// 중복된 엔티티 등 "중복"이 존재할 때 발생하는 예외 클래스
public class DuplicateEntityException extends BusinessException {
    public DuplicateEntityException(ErrorCode errorCode) {
        super(errorCode);
    }

    public DuplicateEntityException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }
}

