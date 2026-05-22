package com.example.classregistration.domain.enrollment.repository;

import com.example.classregistration.domain.course.CourseEntity;
import com.example.classregistration.domain.enrollment.EnrollmentEntity;
import com.example.classregistration.domain.user.UserEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EnrollmentRepository extends JpaRepository<EnrollmentEntity, UUID> {
    Optional<EnrollmentEntity> findByCourseAndStudent(CourseEntity course, UserEntity student);
    Optional<EnrollmentEntity> findByIdAndStudent(UUID enrollmentId, UserEntity student);

    @Query(
            value = """
                    select e
                    from EnrollmentEntity e
                    join fetch e.course c
                    join fetch c.creator
                    where e.student = :student
                    """,
            countQuery = """
                    select count(e)
                    from EnrollmentEntity e
                    where e.student = :student
                    """
    )
    Page<EnrollmentEntity> findAllByStudentWithCourse(@Param("student") UserEntity student, Pageable pageable);

    @Query("""
        select e
        from EnrollmentEntity e
        join fetch e.student
        where e.course = :course
    """)
    List<EnrollmentEntity> findAllByCourseWithStudent(@Param("course") CourseEntity course);
}
