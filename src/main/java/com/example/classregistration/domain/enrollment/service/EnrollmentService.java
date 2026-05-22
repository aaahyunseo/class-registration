package com.example.classregistration.domain.enrollment.service;

import com.example.classregistration.domain.course.CourseEntity;
import com.example.classregistration.domain.course.repository.CourseRepository;
import com.example.classregistration.domain.course.type.CourseStatus;
import com.example.classregistration.domain.enrollment.EnrollmentEntity;
import com.example.classregistration.domain.enrollment.repository.EnrollmentRepository;
import com.example.classregistration.domain.enrollment.type.EnrollmentStatus;
import com.example.classregistration.domain.user.UserEntity;
import com.example.classregistration.dto.response.enrollment.EnrollmentListResponseData;
import com.example.classregistration.exception.ConflictException;
import com.example.classregistration.exception.NotFoundException;
import com.example.classregistration.exception.code.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;

    /**
     * 수강 신청
     * - enrollmentLimit 이상이면 신청 거부 -> 강의 상태 변경 (OPEN -> CLOSED)
     * **/
    @Transactional
    public void enrollCourse(UserEntity user, UUID courseId) {
        CourseEntity course = validateCourse(courseId);

        validateEnrollmentAvailable(course, user);

        EnrollmentEntity enrollment = EnrollmentEntity.builder()
                .course(course)
                .student(user)
                .status(EnrollmentStatus.PENDING)
                .build();

        enrollmentRepository.save(enrollment);

        course.increaseEnrollmentCount();
    }

    /**
     * 수강 강의 결제
     * - 신청 상태 변경 (PENDING -> CONFIRMED)
     * **/
    @Transactional
    public void payEnrollment(UserEntity user, UUID enrollmentId) {
        EnrollmentEntity enrollment = validateEnrollment(enrollmentId, user);
        enrollment.setStatus(EnrollmentStatus.CONFIRMED);
    }

    /**
     * 수강 취소
     * - 신청 상태 변경 (PENDING/CONFIRMED -> CANCELLED)
     * **/
    @Transactional
    public void cancelEnrollment(UserEntity user, UUID enrollmentId) {
        EnrollmentEntity enrollment = validateEnrollment(enrollmentId, user);
        validateCancellationAvailable(enrollment);
        enrollment.setStatus(EnrollmentStatus.CANCELLED);

        CourseEntity course = courseRepository.findByIdWithLock(enrollment.getCourse().getId())
                .orElseThrow(() -> new NotFoundException(ErrorCode.COURSE_NOT_FOUND));
        course.decreaseEnrollmentCount();
    }

    /**
     * 수강 신청 목록 조회
     * **/
    @Transactional(readOnly = true)
    public EnrollmentListResponseData getEnrollmentList(UserEntity user, int page) {
        int pageNumber = Math.max(page, 1);
        Pageable pageable = PageRequest.of(pageNumber - 1, 10, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<EnrollmentEntity> enrollmentList = enrollmentRepository.findAllByStudent(user, pageable);
        return EnrollmentListResponseData.of(enrollmentList);
    }

    public CourseEntity validateCourse(UUID courseId) {
        // 강의 ID가 유효한지 확인 + 동시성 처리
        return courseRepository.findByIdWithLock(courseId).orElseThrow(() -> new NotFoundException(ErrorCode.COURSE_NOT_FOUND));
    }

    public void validateEnrollmentAvailable(CourseEntity course, UserEntity student) {
        // 강의 모집 전인지
        if(course.getStatus() == CourseStatus.DRAFT) throw new ConflictException(ErrorCode.COURSE_DRAFT);

        // 강의 모집 마감인지
        if(course.getStatus() == CourseStatus.CLOSED) throw new ConflictException(ErrorCode.COURSE_CLOSED);

        // 이미 신청한 강의인지
        if(enrollmentRepository.findByCourseAndStudent(course, student).isPresent()) throw new ConflictException(ErrorCode.DUPLICATED_COURSE);

        // 강의 최대 인원 초과 하지 않았는지
        if(course.getEnrollmentCount() >= course.getEnrollmentLimit()) throw new ConflictException(ErrorCode.COURSE_FULL);
    }

    public EnrollmentEntity validateEnrollment(UUID enrollmentId, UserEntity user) {
        // 유저의 수강 신청 내역이 있는지 확인
        return enrollmentRepository.findByIdAndStudent(enrollmentId, user)
                .orElseThrow(() -> new NotFoundException(ErrorCode.ENROLLMENT_NOT_FOUND));
    }

    public void validateCancellationAvailable(EnrollmentEntity enrollment) {
        // 이미 취소한 강의인지 확인
        if(enrollment.getStatus() == EnrollmentStatus.CANCELLED) {
            throw new ConflictException(ErrorCode.ENROLLMENT_ALREADY_CANCELLED);
        }

        // 수강 취소 가능한지 확인 (결제일로부터 7일 이내)
        if(enrollment.getUpdatedAt().plusDays(7).isBefore(LocalDateTime.now())) {
            throw new ConflictException(ErrorCode.CANCEL_PERIOD_EXPIRED);
        }
    }
}
