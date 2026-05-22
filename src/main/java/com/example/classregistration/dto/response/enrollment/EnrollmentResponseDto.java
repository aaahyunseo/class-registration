package com.example.classregistration.dto.response.enrollment;

import com.example.classregistration.domain.enrollment.EnrollmentEntity;
import com.example.classregistration.domain.enrollment.type.EnrollmentStatus;
import com.example.classregistration.dto.response.course.CourseResponseDto;
import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class EnrollmentResponseDto {
    private UUID enrollmentId;
    private CourseResponseDto course;
    private EnrollmentStatus status;

    public static EnrollmentResponseDto of(EnrollmentEntity enrollment) {
        return EnrollmentResponseDto.builder()
                .enrollmentId(enrollment.getId())
                .course(CourseResponseDto.of(enrollment.getCourse()))
                .status(enrollment.getStatus())
                .build();
    }
}
