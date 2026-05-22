package com.example.classregistration.dto.response.course;

import com.example.classregistration.domain.enrollment.EnrollmentEntity;
import com.example.classregistration.domain.enrollment.type.EnrollmentStatus;
import com.example.classregistration.dto.response.user.UserResponseDto;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CourseStudentDto {
    private UserResponseDto userInfo;
    private EnrollmentStatus enrollmentStatus;

    public static CourseStudentDto of(EnrollmentEntity enrollment) {
        return CourseStudentDto.builder()
                .userInfo(UserResponseDto.of(enrollment.getStudent()))
                .enrollmentStatus(enrollment.getStatus())
                .build();
    }
}
