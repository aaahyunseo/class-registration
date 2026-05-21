package com.example.classregistration.dto.response.course;

import com.example.classregistration.domain.course.CourseEntity;
import com.example.classregistration.domain.course.type.CourseStatus;
import lombok.Builder;
import lombok.Getter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Builder
public class CourseResponseDto {
    private UUID courseId;
    private String title;
    private String description;
    private int price;
    private int enrollmentLimit;
    private int enrollmentCount;
    private LocalDate startDate;
    private LocalDate endDate;
    private CourseStatus status;
    private String creator;

    public static CourseResponseDto of(CourseEntity course) {
        return CourseResponseDto.builder()
                .courseId(course.getId())
                .title(course.getTitle())
                .description(course.getDescription())
                .price(course.getPrice())
                .enrollmentLimit(course.getEnrollmentLimit())
                .enrollmentCount(course.getEnrollmentCount())
                .startDate(course.getStartDate())
                .endDate(course.getEndDate())
                .status(course.getStatus())
                .creator(course.getCreator().getName())
                .build();
    }
}
