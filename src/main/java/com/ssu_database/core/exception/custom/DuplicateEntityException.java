package com.ssu_database.core.exception.custom;

import com.ssu_database.core.exception.BusinessException;
import com.ssu_database.core.exception.ErrorCode;

public class DuplicateEntityException extends BusinessException {
    public DuplicateEntityException(ErrorCode errorCode) {
        super(errorCode);
    }

    public DuplicateEntityException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }
}

