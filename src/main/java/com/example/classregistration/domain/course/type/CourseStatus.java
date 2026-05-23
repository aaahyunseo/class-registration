package com.example.classregistration.domain.course.type;

public enum CourseStatus {
    /**
     * DRAFT : 초안 (신청 불가)
     * OPEN : 모집 중 (신청 가능)
     * CLOSED : 모집 마감 (신청 불가)
     * FULL : 모집 인원 초과 (대기열)
     * **/
    DRAFT, OPEN, CLOSED, FULL;
}
