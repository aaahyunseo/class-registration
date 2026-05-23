package com.example.classregistration.domain.waitlist.repository;

import com.example.classregistration.domain.course.CourseEntity;
import com.example.classregistration.domain.user.UserEntity;
import com.example.classregistration.domain.waitlist.WaitListEntity;
import com.example.classregistration.domain.waitlist.type.WaitlistStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WaitListRepository extends JpaRepository<WaitListEntity, UUID> {
    Optional<WaitListEntity> findByCourseAndStudent(CourseEntity course, UserEntity student);
    Optional<WaitListEntity> findFirstByCourseAndStatusOrderByCreatedAtAsc(
            CourseEntity course, WaitlistStatus status
    );

    @Query("""
        select w
        from WaitListEntity w
        join fetch w.course
        where w.student = :student
          and w.status = :status
        order by w.createdAt asc
    """)
    List<WaitListEntity> findAllByStudentAndStatusWithCourse(
            @Param("student") UserEntity student,
            @Param("status") WaitlistStatus status
    );

    long countByCourseAndStatusAndCreatedAtLessThanEqual(
            CourseEntity course,
            WaitlistStatus status,
            LocalDateTime createdAt
    );
}
