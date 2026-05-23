package com.example.classregistration.domain.enrollment.controller;

import com.example.classregistration.authentication.AuthenticatedUser;
import com.example.classregistration.domain.enrollment.service.EnrollmentService;
import com.example.classregistration.domain.enrollment.type.EnrollmentApplyResult;
import com.example.classregistration.domain.user.UserEntity;
import com.example.classregistration.dto.response.ResponseDto;
import com.example.classregistration.dto.response.enrollment.EnrollmentListResponseData;
import com.example.classregistration.dto.response.waitlist.WaitlistResponseData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/enrollments")
public class EnrollmentController {
    private final EnrollmentService enrollmentService;

    @Operation(summary = "수강 신청", description = "강의 ID를 입력해 수강 신청을 진행합니다.")
    @PostMapping
    public ResponseEntity<ResponseDto<Void>> createCourse(@Parameter(hidden = true) @AuthenticatedUser UserEntity user,
                                                          @RequestParam UUID courseId) {
        EnrollmentApplyResult result = enrollmentService.enrollCourse(user, courseId);
        String message = result == EnrollmentApplyResult.WAITLISTED ? "대기열 등록 완료" : "수강 신청 완료";
        return new ResponseEntity<>(ResponseDto.res(HttpStatus.OK, message), HttpStatus.OK);
    }

    @Operation(summary = "수강 강의 결제", description = "수강 신청 ID를 입력해 결제를 진행합니다. (수강 신청 목록을 조회하여 enrollmentId를 입력합니다.)")
    @PostMapping("/{enrollmentId}/payments")
    public ResponseEntity<ResponseDto<Void>> payEnrollment(@Parameter(hidden = true) @AuthenticatedUser UserEntity user,
                                                          @PathVariable UUID enrollmentId) {
        enrollmentService.payEnrollment(user, enrollmentId);
        return new ResponseEntity<>(ResponseDto.res(HttpStatus.OK, "강의 결제 완료"), HttpStatus.OK);
    }

    @Operation(summary = "수강 취소", description = "수강 신청 ID를 입력해 수강 취소를 진행합니다.")
    @DeleteMapping("/{enrollmentId}")
    public ResponseEntity<ResponseDto<Void>> cancelEnrollment(@Parameter(hidden = true) @AuthenticatedUser UserEntity user,
                                                           @PathVariable UUID enrollmentId) {
        enrollmentService.cancelEnrollment(user, enrollmentId);
        return new ResponseEntity<>(ResponseDto.res(HttpStatus.OK, "수강 신청 취소 완료"), HttpStatus.OK);
    }

    @Operation(summary = "수강 신청 목록 조회", description = "수강생의 수강 신청 목록을 조회합니다.")
    @GetMapping("/list")
    public ResponseEntity<ResponseDto<EnrollmentListResponseData>> getEnrollmentList(@Parameter(hidden = true) @AuthenticatedUser UserEntity user,
                                                                                     @RequestParam(defaultValue = "1") int page) {
        EnrollmentListResponseData enrollmentList = enrollmentService.getEnrollmentList(user, page);
        return new ResponseEntity<>(ResponseDto.res(HttpStatus.OK, "수강 신청 목록 조회 완료", enrollmentList), HttpStatus.OK);
    }

    @Operation(summary = "대기열 목록 조회", description = "수강생의 현재 대기열 목록을 조회합니다.")
    @GetMapping("/waitlist")
    public ResponseEntity<ResponseDto<WaitlistResponseData>> getMyWaitlists(@Parameter(hidden = true) @AuthenticatedUser UserEntity user) {
        WaitlistResponseData waitlists = enrollmentService.getMyWaitlists(user);
        return new ResponseEntity<>(ResponseDto.res(HttpStatus.OK, "대기열 목록 조회 완료", waitlists), HttpStatus.OK);
    }
}
