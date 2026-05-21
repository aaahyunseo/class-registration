package com.example.classregistration.domain.enrollment.repository;

import com.example.classregistration.domain.course.CourseEntity;
import com.example.classregistration.domain.enrollment.EnrollmentEntity;
import com.example.classregistration.domain.user.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface EnrollmentRepository extends JpaRepository<EnrollmentEntity, UUID> {
    Optional<EnrollmentEntity> findByCourseAndStudent(CourseEntity course, UserEntity student);
    Optional<EnrollmentEntity> findByIdAndStudent(UUID enrollmentId, UserEntity student);
}
