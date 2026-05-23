package com.example.classregistration.domain.waitlist;

import com.example.classregistration.domain.BaseEntity;
import com.example.classregistration.domain.course.CourseEntity;
import com.example.classregistration.domain.user.UserEntity;
import com.example.classregistration.domain.waitlist.type.WaitListStatus;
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
@Table(name = "waitlist")
public class WaitListEntity extends BaseEntity {
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private UserEntity student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private CourseEntity course;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private WaitListStatus status;

    public void setStatus(WaitListStatus status) {
        this.status = status;
    }
}
