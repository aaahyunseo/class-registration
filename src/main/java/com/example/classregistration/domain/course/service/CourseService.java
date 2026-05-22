package com.example.classregistration.domain.course.service;

import com.example.classregistration.domain.course.CourseEntity;
import com.example.classregistration.domain.course.repository.CourseRepository;
import com.example.classregistration.domain.course.type.CourseStatus;
import com.example.classregistration.domain.enrollment.EnrollmentEntity;
import com.example.classregistration.domain.enrollment.repository.EnrollmentRepository;
import com.example.classregistration.domain.user.UserEntity;
import com.example.classregistration.domain.user.type.UserRole;
import com.example.classregistration.dto.request.course.CourseDto;
import com.example.classregistration.dto.response.course.CourseListResponseData;
import com.example.classregistration.dto.response.course.CourseResponseDto;
import com.example.classregistration.dto.response.course.CourseStudentListData;
import com.example.classregistration.exception.ForbiddenException;
import com.example.classregistration.exception.NotFoundException;
import com.example.classregistration.exception.code.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CourseService {
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    /**
     * 강의 등록
     * **/
    public void createCourse(UserEntity user, CourseDto courseDto) {
        validateCreator(user);
        CourseEntity newCourse = CourseEntity.builder()
                .title(courseDto.getTitle())
                .description(courseDto.getDescription())
                .price(courseDto.getPrice())
                .enrollmentLimit(courseDto.getEnrollmentLimit())
                .enrollmentCount(0)
                .startDate(courseDto.getStartDate())
                .endDate(courseDto.getEndDate())
                .status(CourseStatus.DRAFT)
                .creator(user)
                .build();
        courseRepository.save(newCourse);
    }

    /**
     * 강의 오픈
     * **/
    @Transactional
    public void openCourse(UserEntity user, UUID courseId) {
        validateCreator(user);
        CourseEntity course = validateOwnedCourse(courseId, user);
        course.setStatus(CourseStatus.OPEN);
    }

    /**
     * 강의 전체 목록 조회
     * - 페이지네이션 10개씩
     * - 강의 상태에 따라 필터링 (ALL, DRAFT, OPEN, CLOSED)
     * **/
    public CourseListResponseData getCourseList(String filter, int page) {
        Pageable pageable = PageRequest.of(page-1, 10, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<CourseEntity> courses;

        if(filter == null || filter.isBlank() || filter.equalsIgnoreCase("ALL")) {
            courses = courseRepository.findAll(pageable);
        } else {
            CourseStatus status = CourseStatus.valueOf(filter.toUpperCase());
            courses = courseRepository.findAllByStatus(status, pageable);
        }

        return CourseListResponseData.of(courses);
    }

    /**
     * 강의 상세 조회
     * **/
    public CourseResponseDto getCourse(UUID courseId) {
        CourseEntity course = courseRepository.findById(courseId).orElseThrow(() -> new NotFoundException(ErrorCode.COURSE_NOT_FOUND));
        return CourseResponseDto.of(course);
    }

    /**
     * 강의별 수강생 목록 조회
     * **/
    @Transactional(readOnly = true)
    public CourseStudentListData getCourseStudentList(UserEntity user, UUID courseId) {
        validateCreator(user);
        CourseEntity course = validateOwnedCourse(courseId, user);
        List<EnrollmentEntity> enrollments = enrollmentRepository.findAllByCourseWithStudent(course);
        return CourseStudentListData.of(enrollments);
    }

    public void validateCreator(UserEntity user) {
        // 강의 개설이 가능한 CREATOR 인지 확인
        if(user.getRole() != UserRole.CREATOR) throw new ForbiddenException(ErrorCode.NO_ACCESS);
    }

    public CourseEntity validateOwnedCourse(UUID courseId, UserEntity creator) {
        // 강의 오픈이 가능한 강사 본인의 강의 ID 인지 확인
        return courseRepository.findByIdAndCreator(courseId, creator).orElseThrow(() -> new NotFoundException(ErrorCode.COURSE_NOT_FOUND));
    }
}
