package com.example.classregistration.exception;

import com.example.classregistration.exception.code.ErrorCode;

public class BadRequestException extends CustomException {
    public BadRequestException(ErrorCode errorCode) { super(errorCode); }
    public BadRequestException(ErrorCode errorCode, String detail) {
        super(errorCode, detail);
    }
}
