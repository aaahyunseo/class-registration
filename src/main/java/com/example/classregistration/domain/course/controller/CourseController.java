package com.example.classregistration.domain.course.controller;

import com.example.classregistration.authentication.AuthenticatedUser;
import com.example.classregistration.domain.course.service.CourseService;
import com.example.classregistration.domain.user.UserEntity;
import com.example.classregistration.dto.request.course.CourseDto;
import com.example.classregistration.dto.response.ResponseDto;
import com.example.classregistration.dto.response.course.CourseListResponseData;
import com.example.classregistration.dto.response.course.CourseResponseDto;
import com.example.classregistration.dto.response.course.CourseStudentListData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/courses")
public class CourseController {
    private final CourseService courseService;

    @Operation(summary = "강의 등록", description = "강의 제목, 강의 설명, 강의 가격, 강의 정원, 강의 시작일, 강의 종료일, 강의 상태를 입력 받아 강의를 등록합니다.")
    @PostMapping
    public ResponseEntity<ResponseDto<Void>> createCourse(@Parameter(hidden = true) @AuthenticatedUser UserEntity user,
                                                          @Valid @RequestBody CourseDto courseDto ) {
        courseService.createCourse(user, courseDto);
        return new ResponseEntity<>(ResponseDto.res(HttpStatus.OK, "강의 등록 완료"), HttpStatus.OK);
    }

    @Operation(summary = "강의 오픈", description = "강의 상태를 DRAFT에서 OPEN으로 변경합니다. (강의 전체 조회에서 해당 강의 ID를 찾아 입력해주세요.)")
    @PatchMapping("/{courseId}/open")
    public ResponseEntity<ResponseDto<Void>> openCourse(@Parameter(hidden = true) @AuthenticatedUser UserEntity user
                                                        , @PathVariable UUID courseId) {
        courseService.openCourse(user, courseId);
        return new ResponseEntity<>(ResponseDto.res(HttpStatus.OK, "강의 오픈 완료"), HttpStatus.OK);
    }

    @Operation(summary = "강의 전체 조회", description = "강의 상태에 따라 필터링(ALL, DRAFT, OPEN, CLOSED, FULL)하여 전체 강의를 10개씩 조회합니다.")
    @GetMapping
    public ResponseEntity<ResponseDto<CourseListResponseData>> getCourseList(@RequestParam(defaultValue = "ALL") String filter,
                                                                             @RequestParam(defaultValue = "1") int page) {
        CourseListResponseData courseListResponseData = courseService.getCourseList(filter, page);
        return new ResponseEntity<>(ResponseDto.res(HttpStatus.OK, filter + " : 강의 전체 조회 완료", courseListResponseData), HttpStatus.OK);
    }

    @Operation(summary = "강의 상세 조회", description = "강의ID로 강의 제목, 강의 설명, 강의 가격, 강의 정원, 강의 현재 신청 인원, 강의 시작일, 강의 종료일, 강사, 강의 상태를 조회합니다.")
    @GetMapping("/{courseId}")
    public ResponseEntity<ResponseDto<CourseResponseDto>> getCourse(@PathVariable UUID courseId) {
        CourseResponseDto courseResponseDto  = courseService.getCourse(courseId);
        return new ResponseEntity<>(ResponseDto.res(HttpStatus.OK,  "강의 상세 조회 완료", courseResponseDto), HttpStatus.OK);
    }

    @Operation(summary = "강의별 수강생 목록 조회", description = "강의ID로 해당 강의를 신청한 수강생 목록과 신청 상태를 조회합니다.")
    @GetMapping("/{courseId}/students")
    public ResponseEntity<ResponseDto<CourseStudentListData>> getCourseStudentList(@Parameter(hidden = true) @AuthenticatedUser UserEntity user,
                                                                                   @PathVariable UUID courseId) {
        CourseStudentListData courseStudentListData = courseService.getCourseStudentList(user, courseId);
        return new ResponseEntity<>(ResponseDto.res(HttpStatus.OK, "강의별 수강생 목록 조회 완료", courseStudentListData), HttpStatus.OK);
    }
}
