package com.ssu_database.core.exception.custom;

import com.ssu_database.core.exception.BusinessException;
import com.ssu_database.core.exception.ErrorCode;

public class AccessDeniedException extends BusinessException {
    public AccessDeniedException(ErrorCode errorCode) {
        super(errorCode);
    }

    public AccessDeniedException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }
}

