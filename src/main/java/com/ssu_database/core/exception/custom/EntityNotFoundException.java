package com.ssu_database.core.exception.custom;

import com.ssu_database.core.exception.BusinessException;
import com.ssu_database.core.exception.ErrorCode;

public class EntityNotFoundException extends BusinessException {
    public EntityNotFoundException(ErrorCode errorCode) {
        super(errorCode);
    }

    public EntityNotFoundException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }
}

