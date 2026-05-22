package com.example.classregistration.dto.response.enrollment;

import com.example.classregistration.domain.enrollment.EnrollmentEntity;
import lombok.Builder;
import lombok.Getter;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.stream.Collectors;

@Getter
@Builder
public class EnrollmentListResponseData {
    private List<EnrollmentResponseDto> enrollmentList;

    public static EnrollmentListResponseData of(Page<EnrollmentEntity> enrollments) {
        return EnrollmentListResponseData.builder()
                .enrollmentList(
                        enrollments.stream()
                                .map(EnrollmentResponseDto::of)
                                .collect(Collectors.toList()))
                .build();
    }
}
