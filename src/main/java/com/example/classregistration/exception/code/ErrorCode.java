package com.example.classregistration.exception.code;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ErrorCode {

    // BadRequestException

    // UnauthorizedException
    INVALID_TOKEN("4010", "유효하지 않은 토큰입니다."),

    // ForbiddenException
    NO_ACCESS("4030", "접근 권한이 없습니다."),

    // NotFoundException
    COOKIE_NOT_FOUND("4040", "쿠키를 찾을 수 없습니다."),
    USER_NOT_FOUND("4041", "유저를 찾을 수 없습니다."),
    COURSE_NOT_FOUND("4042", "강의를 찾을 수 없습니다."),
    ENROLLMENT_NOT_FOUND("4043", "수강 신청 내역을 찾을 수 없습니다."),

    // ConflictException
    DUPLICATED_EMAIL("4090", "이미 사용중인 이메일입니다."),
    COURSE_CLOSED("4091", "모집 마감된 강의입니다."),
    COURSE_DRAFT("4092", "모집 전인 강의입니다."),
    COURSE_FULL("4093", "모집 인원이 초과하였습니다."),
    DUPLICATED_COURSE("4094", "이미 신청한 강의입니다."),
    CANCEL_PERIOD_EXPIRED("4095", "수강 취소 기간이 지났습니다."),
    ENROLLMENT_ALREADY_CANCELLED("4096", "이미 취소된 수강 신청입니다."),
    DUPLICATED_WAITLIST("4097", "이미 대기 신청된 강의입니다."),

    // ValidationException
    NOT_NULL("9001", "필수값이 누락되었습니다."),
    NOT_BLANK("9002", "필수값이 빈 값이거나 공백으로 되어있습니다."),
    REGEX("9003", "이메일 형식에 맞지 않습니다."),
    LENGTH("9004", "길이가 유효하지 않습니다.");

    private final String code;
    private final String message;

    // DTO의 어노테이션을 통해 발생한 에러코드를 반환
    public static ErrorCode resolveValidationErrorCode(String code) {
        return switch (code) {
            case "NotNull" -> NOT_NULL;
            case "NotBlank" -> NOT_BLANK;
            case "Pattern" -> REGEX;
            case "Length" -> LENGTH;
            default -> throw new IllegalArgumentException("Unexpected value: " + code);
        };
    }
}
