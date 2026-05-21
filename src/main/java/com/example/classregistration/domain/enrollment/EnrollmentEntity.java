package com.example.classregistration.domain.enrollment;

import com.example.classregistration.domain.BaseEntity;
import com.example.classregistration.domain.course.CourseEntity;
import com.example.classregistration.domain.enrollment.type.EnrollmentStatus;
import com.example.classregistration.domain.user.UserEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "enrollments")
public class EnrollmentEntity extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private UserEntity student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private CourseEntity course;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private EnrollmentStatus status;

    public void setStatus(EnrollmentStatus status) {
        this.status = status;
    }
}
