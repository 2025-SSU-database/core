# Zenior Core API

프로젝트 관리 및 협업을 위한 백엔드 REST API 서비스입니다.

## 📋 프로젝트 개요

Zenior Core는 애자일 프로젝트 관리를 지원하는 백엔드 시스템으로, 워크스페이스 기반의 협업 환경을 제공합니다. 사용자는 워크스페이스를 생성하고, 프로젝트를 관리하며, 스프린트 및 백로그를 통해 효율적인 개발 프로세스를 운영할 수 있습니다.

## 🛠️ 기술 스택

### Backend Framework
- **Spring Boot 3.5.6** - Java 21 기반 백엔드 프레임워크
- **Spring Data JPA** - ORM 및 데이터베이스 접근
- **Spring Security** - 인증 및 권한 관리
- **Spring Mail** - 이메일 발송 기능

### 데이터베이스
- **MySQL** - 주 데이터베이스
- **Redis** - 캐싱 및 세션 관리, 초대 코드 관리

### 인증/인가
- **AWS Cognito** - 사용자 인증 관리
- **OAuth2 Resource Server** - JWT 토큰 기반 인증
- **OAuth2 Client** - 소셜 로그인 지원

### 문서화
- **SpringDoc OpenAPI 3** - API 문서 자동 생성 (Swagger UI)

### DevOps
- **Docker** - 컨테이너화
- **AWS ECS** - 컨테이너 오케스트레이션
- **Gradle** - 빌드 도구

## 🏗️ 시스템 아키텍처

```
┌─────────────┐
│   Client    │
└──────┬──────┘
       │
       ↓
┌─────────────────────────────────┐
│     Spring Boot Application     │
│  ┌──────────────────────────┐  │
│  │   Security Filter Chain   │  │
│  │   (JWT Authentication)    │  │
│  └──────────────────────────┘  │
│  ┌──────────────────────────┐  │
│  │      Controllers         │  │
│  └──────────────────────────┘  │
│  ┌──────────────────────────┐  │
│  │       Services           │  │
│  └──────────────────────────┘  │
│  ┌──────────────────────────┐  │
│  │     Repositories         │  │
│  └──────────────────────────┘  │
└─────────────────────────────────┘
       │              │
       ↓              ↓
┌──────────┐    ┌──────────┐
│  MySQL   │    │  Redis   │
└──────────┘    └──────────┘
       │
       ↓
┌──────────────┐
│ AWS Cognito  │
└──────────────┘
```

## 📦 주요 기능

### 1. 사용자 관리
- AWS Cognito를 통한 사용자 인증
- JWT 토큰 기반 세션 관리
- 사용자 프로필 관리

### 2. 워크스페이스 관리
- 워크스페이스 생성/조회/수정/삭제
- 워크스페이스 멤버 관리 (OWNER, ADMIN, MEMBER)
- 이메일 기반 초대 시스템 (Redis 활용)
- 역할 기반 권한 관리

### 3. 프로젝트 관리
- 프로젝트 CRUD 작업
- 프로젝트 멤버 관리
- 프로젝트별 문서 관리
- 프로젝트별 백로그 관리

### 4. 스프린트 관리
- 스프린트 생성 및 관리
- 스프린트 리뷰 작성
- 날짜 유효성 검증 (시작일 < 종료일)

### 5. 백로그 관리
- 백로그 생성/조회/수정/삭제
- 백로그 담당자 지정
- 상태 관리 (TODO, IN_PROGRESS, DONE, DELETED)
- 우선순위 관리
- 날짜 범위 검증

### 6. 문서 관리
- 문서 생성 및 공유
- 문서 참여자 관리
- 프로젝트별 문서 연결

### 7. 초대 시스템
- 이메일 기반 워크스페이스 초대
- Redis를 활용한 임시 초대 코드 관리 (24시간 TTL)
- 초대 코드 검증 및 수락
- 중복 초대 방지

## 📂 프로젝트 구조

```
core/
├── src/
│   ├── main/
│   │   ├── java/com/ssu_database/core/
│   │   │   ├── CoreApplication.java          # 메인 애플리케이션
│   │   │   ├── annotation/                   # 커스텀 어노테이션
│   │   │   │   ├── DateRangeValidator.java   # 날짜 범위 검증
│   │   │   │   └── ValidDateRange.java       # 날짜 검증 어노테이션
│   │   │   ├── config/                       # 설정 클래스
│   │   │   │   ├── AsyncConfig.java          # 비동기 설정
│   │   │   │   ├── RedisConfig.java          # Redis 설정
│   │   │   │   └── SecurityConfig.java       # 보안 설정
│   │   │   ├── controller/                   # REST API 컨트롤러
│   │   │   │   ├── BacklogController.java
│   │   │   │   ├── DocumentController.java
│   │   │   │   ├── InvitationController.java
│   │   │   │   ├── ProjectController.java
│   │   │   │   ├── SprintController.java
│   │   │   │   ├── UserController.java
│   │   │   │   └── WorkspaceController.java
│   │   │   ├── domain/                       # 엔티티 클래스
│   │   │   │   ├── ActivityLog.java
│   │   │   │   ├── Backlog.java
│   │   │   │   ├── BacklogAssignee.java
│   │   │   │   ├── Document.java
│   │   │   │   ├── DocumentParticipant.java
│   │   │   │   ├── DocumentProject.java
│   │   │   │   ├── Job.java
│   │   │   │   ├── Project.java
│   │   │   │   ├── ProjectMember.java
│   │   │   │   ├── Sprint.java
│   │   │   │   ├── SprintReview.java
│   │   │   │   ├── User.java
│   │   │   │   ├── Workspace.java
│   │   │   │   └── WorkspaceMember.java
│   │   │   ├── dto/                          # DTO 클래스
│   │   │   │   ├── request/                  # 요청 DTO
│   │   │   │   └── response/                 # 응답 DTO
│   │   │   ├── exception/                    # 예외 처리
│   │   │   │   ├── BusinessException.java
│   │   │   │   ├── ErrorCode.java
│   │   │   │   └── ErrorResponse.java
│   │   │   ├── repository/                   # JPA 리포지토리
│   │   │   └── service/                      # 비즈니스 로직
│   │   │       ├── EmailService.java         # 이메일 발송
│   │   │       ├── InvitationService.java    # 초대 관리
│   │   │       └── ...
│   │   └── resources/
│   │       ├── application.yml               # 애플리케이션 설정
│   │       └── data.sql                      # 초기 데이터
│   └── test/                                 # 테스트 코드
├── build.gradle                              # Gradle 빌드 파일
├── Dockerfile                                # 프로덕션 Docker 이미지
├── Dockerfile.dev                            # 개발용 Docker 이미지
├── ecs-task-definition.json                  # AWS ECS 작업 정의
├── IMPLEMENTATION_GUIDE.md                   # 구현 가이드
└── README.md                                 # 프로젝트 문서
```

## 🚀 시작하기

### 사전 요구사항

- Java 21
- Gradle 8.x
- MySQL 8.x
- Redis 7.x
- AWS Cognito User Pool (설정 완료)

### 환경 변수 설정

다음 환경 변수를 설정해야 합니다:

```bash
# 데이터베이스
SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/app
SPRING_DATASOURCE_USERNAME=root
SPRING_DATASOURCE_PASSWORD=your_password

# Redis
REDIS_HOST=localhost
REDIS_PORT=6379
REDIS_PASSWORD=your_redis_password

# AWS Cognito
COGNITO_USER_POOL_ID=your_user_pool_id

# 이메일 (Gmail)
MAIL_USERNAME=your_email@gmail.com
MAIL_PASSWORD=your_app_password

# 서비스 URL (초대 링크에 사용)
ZENIOR_SERVICE_URL=https://your-domain.com
```

### 로컬 실행

1. **저장소 클론**
```bash
git clone <repository-url>
cd core
```

2. **의존성 설치 및 빌드**
```bash
./gradlew build
```

3. **애플리케이션 실행**
```bash
./gradlew bootRun
```

또는

```bash
java -jar build/libs/core.jar
```

애플리케이션은 기본적으로 `http://localhost:8081`에서 실행됩니다.

### Docker로 실행

1. **Docker 이미지 빌드**
```bash
docker build -t zenior-core .
```

2. **컨테이너 실행**
```bash
docker run -p 8081:8081 \
  -e SPRING_DATASOURCE_URL=jdbc:mysql://host.docker.internal:3306/app \
  -e SPRING_DATASOURCE_USERNAME=root \
  -e SPRING_DATASOURCE_PASSWORD=password \
  -e REDIS_HOST=host.docker.internal \
  -e REDIS_PORT=6379 \
  -e REDIS_PASSWORD=password \
  -e COGNITO_USER_POOL_ID=your_pool_id \
  -e MAIL_USERNAME=your_email \
  -e MAIL_PASSWORD=your_password \
  -e ZENIOR_SERVICE_URL=http://localhost:3000 \
  zenior-core
```

## 📚 API 문서

애플리케이션 실행 후 다음 URL에서 API 문서를 확인할 수 있습니다:

- **Swagger UI**: `http://localhost:8081/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:8081/v3/api-docs`

### 주요 API 엔드포인트

#### 사용자
- `GET /api/users/me` - 현재 사용자 정보 조회
- `POST /api/users` - 사용자 생성 (회원가입)

#### 워크스페이스
- `POST /api/workspaces` - 워크스페이스 생성
- `GET /api/workspaces` - 내 워크스페이스 목록
- `GET /api/workspaces/{id}` - 워크스페이스 상세 조회
- `PUT /api/workspaces/{id}` - 워크스페이스 수정
- `DELETE /api/workspaces/{id}` - 워크스페이스 삭제
- `PUT /api/workspaces/{workspaceId}/members/{memberId}/role` - 멤버 역할 변경 (OWNER만 가능)

#### 초대
- `POST /api/invitations/send` - 초대 발송
- `GET /api/invitations/verify` - 초대 코드 검증
- `POST /api/invitations/accept` - 초대 수락

#### 프로젝트
- `POST /api/projects` - 프로젝트 생성
- `GET /api/projects` - 프로젝트 목록
- `GET /api/projects/{id}` - 프로젝트 상세
- `PUT /api/projects/{id}` - 프로젝트 수정
- `DELETE /api/projects/{id}` - 프로젝트 삭제

#### 스프린트
- `POST /api/sprints` - 스프린트 생성
- `GET /api/sprints` - 스프린트 목록
- `GET /api/sprints/{id}` - 스프린트 상세
- `PUT /api/sprints/{id}` - 스프린트 수정
- `DELETE /api/sprints/{id}` - 스프린트 삭제

#### 백로그
- `POST /api/backlogs` - 백로그 생성
- `GET /api/backlogs` - 백로그 목록
- `GET /api/backlogs/{id}` - 백로그 상세
- `PUT /api/backlogs/{id}` - 백로그 수정
- `DELETE /api/backlogs/{id}` - 백로그 삭제

## 🔐 인증 방식

이 API는 JWT 토큰 기반 인증을 사용합니다. AWS Cognito에서 발급된 JWT 토큰을 요청 헤더에 포함해야 합니다.

```
Authorization: Bearer {your-jwt-token}
```

### 인증 흐름

1. 사용자가 AWS Cognito를 통해 로그인
2. Cognito에서 JWT 토큰 발급
3. 클라이언트가 모든 API 요청에 JWT 토큰 포함
4. Spring Security가 토큰 검증 및 사용자 인증

## 🔧 핵심 구현 세부사항

### 1. Redis를 활용한 초대 시스템

워크스페이스 초대 기능은 Redis를 활용하여 임시 초대 코드를 관리합니다:

- **초대 코드 생성**: UUID 기반 고유 코드 생성
- **Redis 저장**: `invitation:{code}` 키로 초대 정보 저장
- **TTL 설정**: 24시간 후 자동 만료
- **검증**: 초대 코드 유효성 및 사용자 정보 검증
- **수락**: 워크스페이스 멤버 추가 후 Redis에서 코드 삭제

자세한 내용은 [IMPLEMENTATION_GUIDE.md](./IMPLEMENTATION_GUIDE.md)를 참조하세요.

### 2. 이메일 발송

Spring Mail과 Gmail SMTP를 사용하여 초대 이메일을 발송합니다:

- **비동기 처리**: `@Async`를 사용하여 이메일 발송이 API 응답을 지연시키지 않음
- **HTML 템플릿**: 사용자 친화적인 HTML 이메일
- **초대 링크**: 프론트엔드 URL과 초대 코드를 포함한 링크 생성

### 3. 날짜 유효성 검증

커스텀 어노테이션 `@ValidDateRange`를 사용하여 시작일과 종료일의 유효성을 자동 검증합니다:

```java
@ValidDateRange(startField = "startDate", endField = "endDate")
public class BacklogRequest {
    private LocalDate startDate;
    private LocalDate endDate;
    // ...
}
```

### 4. 역할 기반 권한 관리

워크스페이스와 프로젝트에서 역할 기반 권한 관리를 구현합니다:

- **OWNER**: 모든 권한 (삭제, 멤버 역할 변경 등)
- **ADMIN**: 관리 권한 (멤버 초대, 프로젝트 관리 등)
- **MEMBER**: 기본 권한 (조회, 작업 참여 등)

## 🧪 테스트

```bash
# 전체 테스트 실행
./gradlew test

# 특정 테스트 클래스 실행
./gradlew test --tests CoreApplicationTests
```

## 🐛 디버깅

### 로그 레벨 조정

`application.yml` 또는 환경 변수로 로그 레벨을 조정할 수 있습니다:

```yaml
logging:
  level:
    com.ssu_database.core: DEBUG
    org.springframework.security: DEBUG
```

### Health Check

```bash
curl http://localhost:8081/actuator/health
```

## 📝 개발 가이드

### 새로운 엔티티 추가

1. `domain/` 패키지에 엔티티 클래스 생성
2. `repository/` 패키지에 리포지토리 인터페이스 생성
3. `service/` 패키지에 서비스 로직 구현
4. `controller/` 패키지에 REST 컨트롤러 추가
5. `dto/request/` 및 `dto/response/`에 DTO 클래스 추가

### 예외 처리

커스텀 예외는 `ErrorCode` enum을 사용하여 정의합니다:

```java
public enum ErrorCode {
    USER_NOT_FOUND(404, "사용자를 찾을 수 없습니다."),
    WORKSPACE_NOT_FOUND(404, "워크스페이스를 찾을 수 없습니다."),
    // ...
}
```

비즈니스 로직에서는 `BusinessException`을 throw합니다:

```java
throw new BusinessException(ErrorCode.USER_NOT_FOUND);
```

## 🚢 배포

### AWS ECS 배포

1. **Docker 이미지 빌드 및 푸시**
```bash
docker build -t your-registry/zenior-core:latest .
docker push your-registry/zenior-core:latest
```

2. **ECS 작업 정의 업데이트**
```bash
aws ecs register-task-definition --cli-input-json file://ecs-task-definition.json
```

3. **서비스 업데이트**
```bash
aws ecs update-service --cluster your-cluster --service zenior-core-service --force-new-deployment
```

## 🤝 기여

1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the Branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 라이선스

이 프로젝트는 비공개 프로젝트입니다.

## 📧 연락처

프로젝트 관련 문의: [프로젝트 이메일]

---

**Zenior Core** - 효율적인 프로젝트 관리를 위한 백엔드 솔루션

