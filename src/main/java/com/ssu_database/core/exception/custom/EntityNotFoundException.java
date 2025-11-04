package com.ssu_database.core.exception.custom;

import com.ssu_database.core.exception.BusinessException;
import com.ssu_database.core.exception.ErrorCode;
// '사용자 찾을 수 없음', '프로젝트를 찾을 수 없음' 등 "없음" 관련 예외를 던질 때 사용
public class EntityNotFoundException extends BusinessException {
    public EntityNotFoundException(ErrorCode errorCode) {
        super(errorCode);
    }

    public EntityNotFoundException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }
}

