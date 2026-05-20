package com.example.classregistration.exception;

import com.example.classregistration.exception.code.ErrorCode;

public class ValidationException extends CustomException {
    public ValidationException(ErrorCode errorCode) {
        super(errorCode);
    }
    public ValidationException(ErrorCode errorCode, String detail) {
        super(errorCode, detail);
    }
}
