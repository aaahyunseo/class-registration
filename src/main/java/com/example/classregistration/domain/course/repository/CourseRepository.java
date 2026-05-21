package com.example.classregistration.domain.course.repository;

import com.example.classregistration.domain.course.CourseEntity;
import com.example.classregistration.domain.course.type.CourseStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface CourseRepository extends JpaRepository<CourseEntity, UUID> {
    Page<CourseEntity> findAllByStatus(CourseStatus status, Pageable pageable);
}
