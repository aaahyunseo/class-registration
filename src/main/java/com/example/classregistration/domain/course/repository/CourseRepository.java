package com.example.classregistration.domain.course.repository;

import com.example.classregistration.domain.course.CourseEntity;
import com.example.classregistration.domain.course.type.CourseStatus;
import com.example.classregistration.domain.user.UserEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface CourseRepository extends JpaRepository<CourseEntity, UUID> {
    Page<CourseEntity> findAllByStatus(CourseStatus status, Pageable pageable);
    Optional<CourseEntity> findByIdAndCreator(UUID id, UserEntity creator);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from CourseEntity c where c.id = :id")
    Optional<CourseEntity> findByIdWithLock(UUID id);
}
