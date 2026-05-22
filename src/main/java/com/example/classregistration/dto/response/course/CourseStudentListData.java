package com.example.classregistration.dto.response.course;

import com.example.classregistration.domain.enrollment.EnrollmentEntity;
import lombok.Builder;
import lombok.Getter;

import java.util.List;
import java.util.stream.Collectors;

@Getter
@Builder
public class CourseStudentListData {
    private List<CourseStudentDto> students;

    public static CourseStudentListData of(List<EnrollmentEntity> enrollments) {
        return CourseStudentListData.builder()
                .students(
                        enrollments.stream()
                                .map(CourseStudentDto::of)
                                .collect(Collectors.toList())
                )
                .build();
    }
}
