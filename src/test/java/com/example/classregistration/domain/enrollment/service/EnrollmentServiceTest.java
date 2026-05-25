package com.example.classregistration.domain.enrollment.service;

import com.example.classregistration.domain.course.CourseEntity;
import com.example.classregistration.domain.course.repository.CourseRepository;
import com.example.classregistration.domain.course.type.CourseStatus;
import com.example.classregistration.domain.enrollment.EnrollmentEntity;
import com.example.classregistration.domain.enrollment.repository.EnrollmentRepository;
import com.example.classregistration.domain.enrollment.type.EnrollmentApplyResult;
import com.example.classregistration.domain.enrollment.type.EnrollmentStatus;
import com.example.classregistration.domain.user.UserEntity;
import com.example.classregistration.domain.user.type.UserRole;
import com.example.classregistration.domain.waitlist.WaitListEntity;
import com.example.classregistration.domain.waitlist.repository.WaitListRepository;
import com.example.classregistration.domain.waitlist.type.WaitlistStatus;
import com.example.classregistration.exception.ConflictException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("EnrollmentService 테스트")
class EnrollmentServiceTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private WaitListRepository waitListRepository;

    @InjectMocks
    private EnrollmentService enrollmentService;

    // 모집 중인 강의에 신청하면 수강 신청 내역이 저장되고 신청 인원이 증가하는지 확인
    @Test
    @DisplayName("수강 신청 로직 테스트")
    void enrollCourse_enrollsStudent_whenCourseIsOpen() {
        UserEntity student = student();
        CourseEntity course = course(CourseStatus.OPEN, 0, 2);
        UUID courseId = UUID.randomUUID();

        when(courseRepository.findByIdWithLock(courseId)).thenReturn(Optional.of(course));
        when(enrollmentRepository.findByCourseAndStudent(course, student)).thenReturn(Optional.empty());
        when(waitListRepository.findByCourseAndStudent(course, student)).thenReturn(Optional.empty());

        EnrollmentApplyResult result = enrollmentService.enrollCourse(student, courseId);

        ArgumentCaptor<EnrollmentEntity> captor = ArgumentCaptor.forClass(EnrollmentEntity.class);
        verify(enrollmentRepository).save(captor.capture());
        EnrollmentEntity savedEnrollment = captor.getValue();

        assertThat(result).isEqualTo(EnrollmentApplyResult.ENROLLED);
        assertThat(savedEnrollment.getCourse()).isEqualTo(course);
        assertThat(savedEnrollment.getStudent()).isEqualTo(student);
        assertThat(savedEnrollment.getStatus()).isEqualTo(EnrollmentStatus.PENDING);
        assertThat(course.getEnrollmentCount()).isEqualTo(1);
    }

    // 정원이 가득 찬 강의에 신청하면 수강 신청 대신 대기열에 등록되는지 확인
    @Test
    @DisplayName("대기열 등록 테스트")
    void enrollCourse_addsStudentToWaitlist_whenCourseIsFull() {
        UserEntity student = student();
        CourseEntity course = course(CourseStatus.FULL, 2, 2);
        UUID courseId = UUID.randomUUID();

        when(courseRepository.findByIdWithLock(courseId)).thenReturn(Optional.of(course));
        when(enrollmentRepository.findByCourseAndStudent(course, student)).thenReturn(Optional.empty());
        when(waitListRepository.findByCourseAndStudent(course, student)).thenReturn(Optional.empty());

        EnrollmentApplyResult result = enrollmentService.enrollCourse(student, courseId);

        ArgumentCaptor<WaitListEntity> captor = ArgumentCaptor.forClass(WaitListEntity.class);
        verify(waitListRepository).save(captor.capture());
        verify(enrollmentRepository, never()).save(any(EnrollmentEntity.class));

        WaitListEntity savedWaitlist = captor.getValue();
        assertThat(result).isEqualTo(EnrollmentApplyResult.WAITLISTED);
        assertThat(savedWaitlist.getCourse()).isEqualTo(course);
        assertThat(savedWaitlist.getStudent()).isEqualTo(student);
        assertThat(savedWaitlist.getStatus()).isEqualTo(WaitlistStatus.WAITING);
    }

    // 초안 상태의 강의에는 수강 신청할 수 없고 예외가 발생하는지 확인
    @Test
    @DisplayName("OPEN 상태가 아닐 때 예외 처리 테스트")
    void enrollCourse_throwsConflictException_whenCourseIsDraft() {
        UserEntity student = student();
        CourseEntity course = course(CourseStatus.DRAFT, 0, 2);
        UUID courseId = UUID.randomUUID();

        when(courseRepository.findByIdWithLock(courseId)).thenReturn(Optional.of(course));

        assertThatThrownBy(() -> enrollmentService.enrollCourse(student, courseId))
                .isInstanceOf(ConflictException.class);

        verify(enrollmentRepository, never()).save(any(EnrollmentEntity.class));
        verify(waitListRepository, never()).save(any(WaitListEntity.class));
    }

    // 이미 수강 신청한 학생이 같은 강의에 다시 신청하면 예외가 발생하는지 확인
    @Test
    @DisplayName("이미 신청한 학생이면 예외 발생")
    void enrollCourse_throwsConflictException_whenStudentAlreadyEnrolled() {
        UserEntity student = student();
        CourseEntity course = course(CourseStatus.OPEN, 1, 2);
        UUID courseId = UUID.randomUUID();
        EnrollmentEntity existingEnrollment = EnrollmentEntity.builder()
                .course(course)
                .student(student)
                .status(EnrollmentStatus.PENDING)
                .build();

        when(courseRepository.findByIdWithLock(courseId)).thenReturn(Optional.of(course));
        when(enrollmentRepository.findByCourseAndStudent(course, student))
                .thenReturn(Optional.of(existingEnrollment));

        assertThatThrownBy(() -> enrollmentService.enrollCourse(student, courseId))
                .isInstanceOf(ConflictException.class);

        verify(enrollmentRepository, never()).save(any(EnrollmentEntity.class));
        verify(waitListRepository, never()).save(any(WaitListEntity.class));
    }

    // 이미 대기열에 등록된 학생이 같은 강의에 다시 신청하면 예외가 발생하는지 확인
    @Test
    @DisplayName("이미 waitlist 등록된 학생이면 예외 발생")
    void enrollCourse_throwsConflictException_whenStudentAlreadyWaitlisted() {
        UserEntity student = student();
        CourseEntity course = course(CourseStatus.FULL, 2, 2);
        UUID courseId = UUID.randomUUID();
        WaitListEntity existingWaitList = WaitListEntity.builder()
                .course(course)
                .student(student)
                .status(WaitlistStatus.WAITING)
                .build();

        when(courseRepository.findByIdWithLock(courseId)).thenReturn(Optional.of(course));
        when(enrollmentRepository.findByCourseAndStudent(course, student)).thenReturn(Optional.empty());
        when(waitListRepository.findByCourseAndStudent(course, student))
                .thenReturn(Optional.of(existingWaitList));

        assertThatThrownBy(() -> enrollmentService.enrollCourse(student, courseId))
                .isInstanceOf(ConflictException.class);

        verify(enrollmentRepository, never()).save(any(EnrollmentEntity.class));
        verify(waitListRepository, never()).save(any(WaitListEntity.class));
    }

    // FULL 상태의 강의에서 수강 취소가 발생하면 대기열 첫 번째 학생이 자동으로 수강 신청되는지 확인
    @Test
    @DisplayName("대기열 자동 수강 신청 로직 테스트")
    void cancelEnrollment_promotesFirstWaitlistedStudent_whenFullCourseHasAvailableSeat() {
        UserEntity enrolledStudent = student();
        UserEntity waitlistedStudent = UserEntity.builder()
                .email("waitlisted@example.com")
                .password("password")
                .name("waitlisted")
                .role(UserRole.STUDENT)
                .build();
        CourseEntity course = course(CourseStatus.FULL, 2, 2);
        UUID courseId = UUID.randomUUID();
        UUID enrollmentId = UUID.randomUUID();

        ReflectionTestUtils.setField(course, "id", courseId);

        EnrollmentEntity enrollment = EnrollmentEntity.builder()
                .course(course)
                .student(enrolledStudent)
                .status(EnrollmentStatus.CONFIRMED)
                .build();
        ReflectionTestUtils.setField(enrollment, "updatedAt", LocalDateTime.now());

        WaitListEntity waitList = WaitListEntity.builder()
                .course(course)
                .student(waitlistedStudent)
                .status(WaitlistStatus.WAITING)
                .build();

        when(enrollmentRepository.findByIdAndStudent(enrollmentId, enrolledStudent))
                .thenReturn(Optional.of(enrollment));
        when(courseRepository.findByIdWithLock(courseId)).thenReturn(Optional.of(course));
        when(waitListRepository.findFirstByCourseAndStatusOrderByCreatedAtAsc(course, WaitlistStatus.WAITING))
                .thenReturn(Optional.of(waitList));

        enrollmentService.cancelEnrollment(enrolledStudent, enrollmentId);

        ArgumentCaptor<EnrollmentEntity> captor = ArgumentCaptor.forClass(EnrollmentEntity.class);
        verify(enrollmentRepository).save(captor.capture());
        EnrollmentEntity promotedEnrollment = captor.getValue();

        assertThat(enrollment.getStatus()).isEqualTo(EnrollmentStatus.CANCELLED);
        assertThat(waitList.getStatus()).isEqualTo(WaitlistStatus.ENROLLED);
        assertThat(promotedEnrollment.getCourse()).isEqualTo(course);
        assertThat(promotedEnrollment.getStudent()).isEqualTo(waitlistedStudent);
        assertThat(promotedEnrollment.getStatus()).isEqualTo(EnrollmentStatus.PENDING);
        assertThat(course.getEnrollmentCount()).isEqualTo(2);
        assertThat(course.getStatus()).isEqualTo(CourseStatus.FULL);
    }

    // 결제 후 7일이 지난 수강 신청은 취소할 수 없고 예외가 발생하는지 확인
    @Test
    @DisplayName("결제 후 7일 지나면 취소 불가")
    void cancelEnrollment_throwsConflictException_whenCancelPeriodExpired() {
        UserEntity student = student();
        CourseEntity course = course(CourseStatus.OPEN, 1, 2);
        UUID enrollmentId = UUID.randomUUID();
        EnrollmentEntity enrollment = EnrollmentEntity.builder()
                .course(course)
                .student(student)
                .status(EnrollmentStatus.CONFIRMED)
                .build();

        ReflectionTestUtils.setField(enrollment, "updatedAt", LocalDateTime.now().minusDays(8));

        when(enrollmentRepository.findByIdAndStudent(enrollmentId, student))
                .thenReturn(Optional.of(enrollment));

        assertThatThrownBy(() -> enrollmentService.cancelEnrollment(student, enrollmentId))
                .isInstanceOf(ConflictException.class);

        assertThat(enrollment.getStatus()).isEqualTo(EnrollmentStatus.CONFIRMED);
        verify(enrollmentRepository, never()).save(any(EnrollmentEntity.class));
        verify(waitListRepository, never())
                .findFirstByCourseAndStatusOrderByCreatedAtAsc(any(CourseEntity.class), any(WaitlistStatus.class));
    }

    private UserEntity student() {
        return UserEntity.builder()
                .email("student@example.com")
                .password("password")
                .name("student")
                .role(UserRole.STUDENT)
                .build();
    }

    private CourseEntity course(CourseStatus status, int enrollmentCount, int enrollmentLimit) {
        return CourseEntity.builder()
                .title("Spring")
                .description("Spring class")
                .price(10000)
                .enrollmentLimit(enrollmentLimit)
                .enrollmentCount(enrollmentCount)
                .startDate(LocalDate.now().plusDays(1))
                .endDate(LocalDate.now().plusDays(30))
                .status(status)
                .creator(UserEntity.builder()
                        .email("creator@example.com")
                        .password("password")
                        .name("creator")
                        .role(UserRole.CREATOR)
                        .build())
                .build();
    }
}
