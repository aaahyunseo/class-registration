## 프로젝트 개요

**과제(BE-A) 수강 신청 시스템 백엔드 API**입니다.

크리에이터(강사)는 강의를 개설하고 수강 정원, 가격, 기간을 설정할 수 있습니다.<br>
클래스메이트(수강생)는 모집 중인 강의에 수강 신청을 할 수 있으며, 신청 후 결제를 완료하면 수강이 확정됩니다.<br>
정원이 가득 찬 강의에는 대기열 등록이 가능하고, 수강 취소가 발생하면 대기열의 다음 수강생이 자동으로 신청 상태가 됩니다.

</br>

## 시나리오

- 크리에이터(강사)는 강의를 개설하고 수강 정원, 가격, 기간을 설정합니다.
- 클래스메이트(수강생)는 원하는 강의에 수강 신청을 합니다.
- 정원이 초과되면 대기열에 등록됩니다.
- 신청 후 결제가 완료되어야 수강 확정됩니다.
- 수강 확정 후 일정 기간 내에는 취소가 가능하며, 이후에는 불가합니다.

</br>

## 구현 기능

### 1. 강의(Course) 관리

- 강의 등록: 제목, 설명, 가격, 정원, 수강 기간
- 강의 상태 관리
  - `DRAFT`: 초안, 신청 불가
  - `OPEN`: 모집 중, 신청 가능
  - `CLOSED`: 모집 마감, 신청 불가
  - `FULL`: 정원 마감, 대기열 등록 가능
- 강의 오픈 처리: `DRAFT -> OPEN`
- 강의 목록 조회: 상태 필터 및 페이지네이션 지원
- 강의 상세 조회: 현재 신청 인원 포함
- 강의별 수강생 목록 조회: 크리에이터 전용

### 2. 수강 신청(Enrollment) 관리

- 수강 신청: 사용자가 강의에 신청
- 신청 상태 관리
  - `PENDING`: 신청 완료, 결제 대기
  - `CONFIRMED`: 결제 완료, 수강 확정
  - `CANCELLED`: 취소됨
- 결제 확정 처리: 외부 결제 시스템 연동 없이 상태 변경으로 대체
- 수강 취소
- 내 수강 신청 목록 조회
- 내 대기열 목록 조회

### 3. 정원 관리 규칙

- 강의별 최대 정원을 기준으로 신청 인원을 관리합니다.
- 신청 인원이 정원에 도달하면 강의 상태를 `FULL`로 변경합니다.
- 동시에 여러 사람이 마지막 자리에 신청하는 상황을 고려해 강의 조회 시 비관적 락(`PESSIMISTIC_WRITE`)을 사용합니다.
- 정원이 가득 찬 강의에 신청하면 대기열에 등록됩니다.
- 수강 취소로 자리가 생기면 가장 먼저 대기한 사용자를 자동으로 `PENDING` 신청 상태로 승급합니다.

### 4. 선택 구현 사항

- 수강 취소 가능 기간 제한: 신청/결제 상태 변경 시점 기준 7일 이내
- 대기열(waitlist) 기능
- 강의별 수강생 목록 조회: 크리에이터 전용
- 강의 목록 및 내 수강 신청 목록 페이지네이션

</br>

## 기술 스택

| 구분 | 기술/도구 |
| --- | --- |
| **언어** | Java 17 |
| **프레임워크** | Spring Boot 4.0.6 |
| **데이터베이스** | MySQL 8 |
| **JPA / ORM** | Spring Data JPA, Hibernate |
| **빌드 도구** | Gradle |
| **서버** | Local |
| **인증** | JWT + Cookie 기반 인증 / 인가 처리 |
| **API 문서화** | Swagger (Springdoc OpenAPI) |
| **컨테이너 환경** | Docker, Docker Compose |

</br>

## 실행 방법
**1. 프로젝트 클론**

```bash
git clone https://github.com/aaahyunseo/class-registration
```

**2. 프로젝트 폴더 이동**

```bash
cd class-registration
```

**3. `main` 최신 상태를 받은 뒤 테스트 진행**

```bash
git pull origin main
```

**4. Docker 컨테이너 실행**

  - Docker Desktop 실행중인 상태에서 진행해야 합니다.
  - MySQL은 로컬 환경과의 포트 충돌을 방지하기 위해 `3307` 포트로 매핑했습니다.
```bash
docker compose up --build
```

**5. Swagger 접속**

```text
http://localhost:8080/swagger-ui/index.html
```

**6. 애플리케이션 종료 명령어**

```bash
docker compose down
```

</br>

## 요구사항 해석 및 가정

- 코드에서는 과제의 `Class` 개념을 Java 예약어와의 충돌을 피하기 위해 `Course` 도메인으로 구현했습니다.
- 사용자는 `CREATOR`와 `STUDENT` 역할을 가집니다.
- `CREATOR`만 강의를 등록하고 본인 강의를 오픈할 수 있습니다.
- `STUDENT`는 `OPEN` 상태의 강의에 수강 신청할 수 있습니다.
- 강의 생성 시 기본 상태는 `DRAFT`입니다.
- 결제는 실제 외부 PG 연동 없이 `PENDING -> CONFIRMED` 상태 변경으로 처리합니다.
- 정원이 가득 찬 강의는 신청을 완전히 거부하지 않고 대기열에 등록합니다.
- 수강 취소 가능 기간은 신청 또는 결제 상태가 마지막으로 변경된 시점(`updatedAt`) 기준 7일로 판단합니다.
- 인증 토큰은 JWT로 생성하고 쿠키에 저장합니다.

</br>

## 설계 결정과 이유

- 공통 응답 형식은 `ResponseDto<T>`로 통일해 `statusCode`, `message`, `data` 구조를 사용했습니다. 응답 스펙을 표준화하여 클라이언트의 처리 로직을 단순화하고, 예외 상황에서도 일관된 에러 코드와 메시지를 반환해 유지보수성과 디버깅 편의성을 높였습니다.
- 인증은 Spring Security 대신 `HandlerInterceptor`, `AuthenticationContext`, `AuthenticatedUserArgumentResolver`를 이용해 구현했습니다. 프로젝트 규모에서 필요한 인증 기능을 경량화하여 적용하고, 요청 처리 흐름 및 인증 컨텍스트 전달 과정을 직접 이해하고 구현하는 데 목적을 두었습니다.
다만 향후 권한 관리, OAuth2, 확장성 측면에서는 Spring Security 기반 구조로 개선 가능성을 고려하고 있습니다.
- 비밀번호는 PBKDF2 기반 해시로 저장합니다. 단순 해시 방식은 무차별 대입 공격(Brute Force)에 취약할 수 있기 때문에, 반복 연산을 통해 계산 비용을 증가시키는 PBKDF2를 적용해 비밀번호를 안전하게 저장했습니다.
- 수강 신청 시 `CourseRepository.findByIdWithLock()`에 `PESSIMISTIC_WRITE`를 적용해 동시 신청 상황에서 정원 초과를 방지했습니다. 비관적 락 방식으로 동시에 여러 요청이 발생하더라도 정원 초과 없이 안전하게 신청을 처리할 수 있도록 구현했습니다. 다만 비관적 락은 트래픽 증가 시 대기 시간이 길어질 수 있으므로, 향후에는 Redis 기반 분산 락 및 캐싱 구조를 적용해 성능과 확장성을 개선할 예정입니다.
- 강의의 현재 신청 인원은 `CourseEntity.enrollmentCount`로 관리합니다.
- `enrollmentCount`가 `enrollmentLimit`에 도달하면 강의 상태를 `FULL`로 변경합니다.
- 대기열은 `WaitListEntity`로 분리했으며, 먼저 등록된 대기자를 우선 승급하기 위해 생성일 오름차순으로 조회합니다.
- 목록 조회는 한 페이지당 10개씩 최신순으로 조회합니다.

</br>

## 미구현 / 제약사항

- 강의를 `CLOSED` 상태로 변경하는 별도 API는 현재 구현되어 있지 않습니다.
- 대기열 취소 API는 구현되어 있지 않습니다.
- 실제 결제 시스템 연동은 구현하지 않았습니다.
- 현재 동시성 제어는 DB 비관적 락(PESSIMISTIC_WRITE) 기반으로 처리하고 있습니다. 향후에는 Redis 기반 분산 락 및 캐싱을 도입해 트래픽 증가 상황에서도 성능과 확장성을 개선할 예정입니다.
- 과제 제출 및 로컬 실행 편의를 위해 `.env` 파일을 저장소에 포함했습니다. 운영 환경에서는 민감 정보를 Git에 올리지 않고 별도 환경변수나 secret manager로 관리해야 합니다.

</br>

## AI 활용 범위

- 요구사항을 README 구조에 맞게 정리하는 데 AI를 활용했습니다.
- 구현된 컨트롤러, 서비스, 엔티티 코드를 기반으로 API 목록과 데이터 모델 설명을 문서화하는 데 AI를 활용했습니다.
- Docker Compose 실행 방법과 프로젝트 제약사항을 정리하는 데 AI를 활용했습니다.
- 테스트 코드 시나리오 구성 및 예외 케이스 정리에 AI를 활용했습니다.

</br>

## API 목록 및 예시

### Auth

| Method | URL | 설명 | 인증 |
| --- | --- | --- | --- |
| POST | `/auth/signup` | 회원가입 | 불필요 |
| POST | `/auth/login` | 로그인 | 불필요 |
| GET | `/auth/logout` | 로그아웃 | 필요 |

회원가입 요청 예시:

```json
{
  "email": "creator@gmail.com",
  "password": "creator1234!",
  "name": "강사",
  "role": "CREATOR"
}
```

로그인 요청 예시:

```json
{
  "email": "creator@gmail.com",
  "password": "creator1234!"
}
```

### User

| Method | URL | 설명 | 인증 |
| --- | --- | --- | --- |
| GET | `/users/info` | 현재 로그인한 사용자 정보 조회 | 필요 |

### Course

| Method | URL | 설명 | 권한 |
| --- | --- | --- | --- |
| POST | `/courses` | 강의 등록 | CREATOR |
| PATCH | `/courses/{courseId}/open` | 강의 오픈 | CREATOR |
| GET | `/courses?filter=ALL&page=1` | 강의 목록 조회 | 전체 |
| GET | `/courses/{courseId}` | 강의 상세 조회 | 전체 |
| GET | `/courses/{courseId}/students` | 강의별 수강생 목록 조회 | CREATOR |

강의 등록 요청 예시:

```json
{
  "title": "백엔드 강의 1",
  "description": "Spring Boot 기반 백엔드 개발 강의입니다.",
  "price": 50000,
  "enrollmentLimit": 30,
  "startDate": "2026-06-01",
  "endDate": "2026-06-22"
}
```

강의 목록 필터:

```text
ALL, DRAFT, OPEN, CLOSED, FULL
```

강의 상세 응답 예시:

```json
{
  "statusCode": "200 OK",
  "message": "강의 상세 조회 완료",
  "data": {
    "courseId": "00000000-0000-0000-0000-000000000000",
    "title": "백엔드 강의 1",
    "description": "Spring Boot 기반 백엔드 개발 강의입니다.",
    "price": 50000,
    "enrollmentLimit": 30,
    "enrollmentCount": 1,
    "startDate": "2026-06-01",
    "endDate": "2026-06-22",
    "status": "OPEN",
    "creator": "강사"
  }
}
```

### Enrollment

| Method | URL | 설명 | 권한 |
| --- | --- | --- | --- |
| POST | `/enrollments?courseId={courseId}` | 수강 신청 또는 대기열 등록 | STUDENT |
| POST | `/enrollments/{enrollmentId}/payments` | 결제 확정 | STUDENT |
| DELETE | `/enrollments/{enrollmentId}` | 수강 취소 | STUDENT |
| GET | `/enrollments/list?page=1` | 내 수강 신청 목록 조회 | STUDENT |
| GET | `/enrollments/waitlist` | 내 대기열 목록 조회 | STUDENT |

수강 신청 응답 메시지:

```text
수강 신청 완료
대기열 등록 완료
```

내 수강 신청 목록 응답 예시:

```json
{
  "statusCode": "200 OK",
  "message": "수강 신청 목록 조회 완료",
  "data": {
    "enrollmentList": [
      {
        "enrollmentId": "00000000-0000-0000-0000-000000000000",
        "course": {
          "courseId": "00000000-0000-0000-0000-000000000000",
          "title": "백엔드 강의 1",
          "description": "Spring Boot 기반 백엔드 개발 강의입니다.",
          "price": 50000,
          "enrollmentLimit": 30,
          "enrollmentCount": 1,
          "startDate": "2026-06-01",
          "endDate": "2026-06-22",
          "status": "OPEN",
          "creator": "강사"
        },
        "status": "PENDING"
      }
    ]
  }
}
```

대기열 목록 응답 예시:

```json
{
  "statusCode": "200 OK",
  "message": "대기열 목록 조회 완료",
  "data": {
    "waitlist": [
      {
        "courseId": "00000000-0000-0000-0000-000000000000",
        "waitListStatus": "WAITING",
        "waitOrder": 1
      }
    ]
  }
}
```

</br>

## 데이터 모델 설명

### BaseEntity

| 필드 | 설명 |
| --- | --- |
| `id` | UUID 기본키 |
| `createdAt` | 생성 시간 |
| `updatedAt` | 수정 시간 |

### User

| 필드 | 설명 |
| --- | --- |
| `email` | 사용자 이메일 |
| `password` | 해시 처리된 비밀번호 |
| `name` | 사용자 이름 |
| `role` | `CREATOR`, `STUDENT` |

### Course

| 필드 | 설명 |
| --- | --- |
| `title` | 강의 제목 |
| `description` | 강의 설명 |
| `price` | 강의 가격 |
| `enrollmentLimit` | 최대 수강 인원 |
| `enrollmentCount` | 현재 신청 인원 |
| `startDate` | 수강 시작일 |
| `endDate` | 수강 종료일 |
| `status` | `DRAFT`, `OPEN`, `CLOSED`, `FULL` |
| `creator` | 강의를 생성한 크리에이터 |

### Enrollment

| 필드 | 설명 |
| --- | --- |
| `student` | 수강 신청자 |
| `course` | 신청한 강의 |
| `status` | `PENDING`, `CONFIRMED`, `CANCELLED` |

### WaitList

| 필드 | 설명 |
| --- | --- |
| `student` | 대기 신청자 |
| `course` | 대기 중인 강의 |
| `status` | `WAITING`, `ENROLLED`, `CANCELED` |

</br>

## ERD
<img width="960" height="682" alt="class-registration" src="https://github.com/user-attachments/assets/f9bd3166-fe41-4822-9cf0-8696d55fbe04" />
