package com.example.classregistration.domain.course;

import com.example.classregistration.domain.BaseEntity;
import com.example.classregistration.domain.course.type.CourseStatus;
import com.example.classregistration.domain.enrollment.EnrollmentEntity;
import com.example.classregistration.domain.user.UserEntity;
import com.example.classregistration.domain.waitlist.WaitListEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Entity
@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(name = "courses")
public class CourseEntity extends BaseEntity {
    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private int price;

    @Column(nullable = false)
    private int enrollmentLimit;

    @Column(nullable = false)
    private int enrollmentCount;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private CourseStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id", nullable = false)
    private UserEntity creator;

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<EnrollmentEntity> enrollments;

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WaitListEntity> waitlist;

    public void setStatus(CourseStatus status) {
        this.status = status;
    }

    public void increaseEnrollmentCount() {
        this.enrollmentCount++;

        if(this.enrollmentCount >= this.enrollmentLimit) {
            this.status = CourseStatus.FULL;
        }
    }

    public void decreaseEnrollmentCount() {
        if(this.enrollmentCount > 0) {
            this.enrollmentCount--;
        }

        if(this.status == CourseStatus.FULL && this.enrollmentCount < this.enrollmentLimit) {
            this.status = CourseStatus.OPEN;
        }
    }
}
