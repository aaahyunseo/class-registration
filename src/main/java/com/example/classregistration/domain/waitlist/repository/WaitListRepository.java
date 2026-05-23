package com.example.classregistration.domain.waitlist.repository;

import com.example.classregistration.domain.course.CourseEntity;
import com.example.classregistration.domain.user.UserEntity;
import com.example.classregistration.domain.waitlist.WaitListEntity;
import com.example.classregistration.domain.waitlist.type.WaitListStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface WaitListRepository extends JpaRepository<WaitListEntity, UUID> {
    Optional<WaitListEntity> findByCourseAndStudent(CourseEntity course, UserEntity student);
    Optional<WaitListEntity> findFirstByCourseAndStatusOrderByCreatedAtAsc(
            CourseEntity course, WaitListStatus status
    );
}
