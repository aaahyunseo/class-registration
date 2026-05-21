package com.example.classregistration.dto.request.course;

import com.example.classregistration.domain.course.type.CourseStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDate;

@Getter
@AllArgsConstructor
public class CourseDto {
    @NotBlank(message = "등록할 강의 제목을 작성해주세요.")
    @Schema(description = "강의 제목", example = "백엔드 강의 1")
    private String title;

    @NotBlank(message = "등록할 강의의 설명을 작성해주세요.")
    @Schema(description = "강의 설명", example = "Spring Boot 기반 백엔드 개발 강의입니다.")
    private String description;

    @NotNull(message = "강의 가격을 입력해주세요.")
    @Min(value = 0, message = "가격은 0 이상이어야 합니다.")
    @Schema(description = "강의 가격", example = "50000")
    private int price;

    @NotNull(message = "강의 정원을 입력해주세요.")
    @Schema(description = "강의 정원", example = "30")
    private int enrollmentLimit;

    @NotNull(message = "강의 시작일을 입력해주세요.")
    @Schema(description = "강의 시작일", example = "2026-06-01")
    private LocalDate startDate;

    @NotNull(message = "강의 종료일을 입력해주세요.")
    @Schema(description = "강의 종료일", example = "2026-06-22")
    private LocalDate endDate;

    @NotNull(message = "강의 상태를 입력해주세요.")
    @Schema(description = "강의 상태 (DRAFT 또는 OPEN)", example = "OPEN")
    private CourseStatus status;
}
