package com.example.classregistration.exception;

import com.example.classregistration.exception.code.ErrorCode;

public class NotFoundException extends CustomException {
    public NotFoundException(ErrorCode errorCode) {
        super(errorCode);
    }
    public NotFoundException(ErrorCode errorCode, String detail) {
        super(errorCode, detail);
    }
}
