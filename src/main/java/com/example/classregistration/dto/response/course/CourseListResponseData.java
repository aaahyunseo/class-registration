package com.example.classregistration.dto.response.course;

import com.example.classregistration.domain.course.CourseEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.stream.Collectors;

@Getter
@Builder
@AllArgsConstructor
public class CourseListResponseData {
    private List<CourseResponseDto> courseList;

    public static CourseListResponseData of(Page<CourseEntity> courses) {
        return CourseListResponseData.builder()
                .courseList(
                        courses.stream()
                                .map(CourseResponseDto::of)
                                .collect(Collectors.toList()))
                .build();
    }
}
