# Groupware & Electronic Approval System

Spring Boot와 MariaDB를 이용해 구현한 그룹웨어/전자결재 프로젝트입니다.  
전자결재를 핵심 기능으로 하며, Spring Security 기반 로그인과 비밀번호 암호화, 회원/조직도, 게시판 CRUD, 첨부파일, MyBatis DB 연동을 함께 제공합니다.

## 주요 기능

### 전자결재

- 기안 문서 상신 및 결재선 순서 지정
- 내 결재함 / 내 기안함 / 내 참조함
- 결재 승인 / 반려 및 결재 의견 입력
- 전결 처리 및 전결 사유 기록
- 문서 회수 및 반려/회수 문서 재기안
- 문서별 참조자 등록과 읽음 처리
- 직급 우선순위와 부서별 조직도 조회

결재 문서는 `PENDING`, `APPROVED`, `REJECTED`, `WITHDRAWN` 상태로 관리하며, 결재선은 `WAITING`, `APPROVED`, `REJECTED` 상태와 결재 순서(`step_order`)를 기준으로 처리합니다.

### 회원 및 보안

- 사번(`emp_num`) 기반 회원가입 및 로그인
- Spring Security `UserDetailsService`를 이용한 인증
- 회원가입 시 `BCryptPasswordEncoder`로 비밀번호 암호화
- 사용자 역할(`USER` / `ADMIN`) 부여
- 로그인 사용자의 사번을 기준으로 개인 데이터 조회
- 게시글 수정/삭제는 작성자 본인 또는 관리자만 허용

> 현재 `SecurityConfig`에서는 개발 편의를 위해 CSRF를 비활성화하고 있습니다. 운영 환경에서는 CSRF 정책과 접근 권한을 재검토해야 합니다.

### 게시판

- 게시글 목록 / 상세 조회 / 작성 / 수정 / 삭제
- 로그인 사용자 사번과 이름/직급을 작성자 정보로 저장
- 게시글 비밀번호도 BCrypt로 암호화
- 첨부파일 업로드, DB 메타데이터 저장, 파일 다운로드
- 허용 확장자: `jpg`, `jpeg`, `png`, `gif`, `pdf`, `docx`, `txt`
- 파일 최대 크기: 10MB

### DB/API 연동

- MariaDB JDBC와 MyBatis를 이용한 데이터베이스 연동
- Controller → Service → Repository → Mapper → XML SQL 구조
- `application.properties`의 `spring.datasource.*` 설정 사용
- 현재 프로젝트에는 외부 REST API 호출 코드가 없습니다. 데이터 연동은 MariaDB와 MyBatis 기반으로 구현되어 있습니다.

## 기술 스택

| 구분 | 기술 |
| --- | --- |
| Language | Java 17 |
| Framework | Spring Boot 4.1.3, Spring MVC |
| Security | Spring Security 6, BCrypt |
| View | Thymeleaf |
| Persistence | MyBatis 4.0.0 |
| Database | MariaDB |
| Build | Gradle Wrapper |
| Utility | Lombok |

## ERD

첨부된 ERD를 기준으로 6개 엔티티를 설계했습니다.

![Groupware & Electronic Approval System ERD](docs/ERD3.webp)

| 엔티티 | 역할 |
| --- | --- |
| `EMPLOYEES` | 사번, 이름, 암호화된 비밀번호, 직급, 부서, 역할 |
| `APPROVAL_DOC` | 기안 문서 본문, 기안자, 문서 종류, 상태, 전결 여부 |
| `APPROVAL_LINE` | 문서별 결재 순서, 결재자, 결재 상태, 의견, 전결 사유 |
| `APPROVAL_REFERENCE` | 문서별 참조자, 참조 유형, 읽음 여부 |
| `BOARD` | 게시글 작성자, 말머리, 제목, 내용, 게시글 비밀번호 |
| `FILE_INFO` | 게시글 첨부파일의 원본명, 저장명, 경로, 크기, 확장자 |

### 주요 관계

- `EMPLOYEES` 1명은 여러 `APPROVAL_DOC`를 기안할 수 있습니다.
- `APPROVAL_DOC` 1건은 여러 `APPROVAL_LINE`과 `APPROVAL_REFERENCE`를 가질 수 있습니다.
- `EMPLOYEES`는 결재선의 결재자 또는 참조자가 될 수 있습니다.
- `EMPLOYEES` 1명은 여러 `BOARD` 글을 작성할 수 있습니다.
- `BOARD` 1건은 여러 `FILE_INFO` 첨부파일을 가질 수 있습니다.

## 프로젝트 구조

```text
practice02/
├── src/main/java/com/practice/practice02/
│   ├── controller/       # 화면 요청 및 폼 처리
│   ├── service/          # 비즈니스 로직
│   ├── repository/       # Mapper 호출 계층
│   ├── mapper/           # MyBatis 인터페이스
│   ├── security/         # Spring Security 설정 및 인증 사용자 조회
│   ├── DTO/              # 요청/응답 데이터 객체
│   ├── VO/               # DB 데이터 객체
│   └── util/             # 파일 저장 및 페이징 유틸
├── src/main/resources/
│   ├── application.properties
│   ├── mappers/          # MyBatis XML SQL
│   ├── templates/        # Thymeleaf 화면
│   └── static/           # CSS 및 정적 자원
└── docs/ERD3.webp
```

## 실행 전 준비

### 1. 요구 사항

- JDK 17
- MariaDB
- Gradle Wrapper 사용 (`gradlew.bat` 또는 `./gradlew`)

### 2. 데이터베이스 생성

MariaDB에 `groupware` 데이터베이스를 생성하고, 첨부 ERD의 테이블을 생성합니다.

```sql
CREATE DATABASE groupware
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;
```

현재 저장소에는 스키마 생성 SQL 파일이 포함되어 있지 않으므로, ERD의 컬럼/키/관계를 기준으로 테이블을 생성해야 합니다.

### 3. DB 접속 설정

`application.properties`는 다음 기본값을 사용합니다.

```properties
spring.datasource.url=jdbc:mariadb://localhost:3306/groupware
spring.datasource.username=root
spring.datasource.password=${DB_PASSWORD:}
```

Windows PowerShell에서 DB 비밀번호를 환경변수로 지정합니다.

```powershell
$env:DB_PASSWORD="your_mariadb_password"
```

Linux/macOS에서는 다음과 같이 지정할 수 있습니다.

```bash
export DB_PASSWORD="your_mariadb_password"
```

### 4. 실행

Windows:

```powershell
.\gradlew.bat bootRun
```

Linux/macOS:

```bash
./gradlew bootRun
```

실행 후 브라우저에서 `http://localhost:8080`에 접속합니다.

### 5. 테스트

```powershell
.\gradlew.bat test
```

## 주요 화면 및 요청 경로

| 경로 | 설명 |
| --- | --- |
| `/` | 홈 화면 |
| `/users/login` | 로그인 |
| `/users/join` | 회원가입 |
| `/users` | 회원 목록 |
| `/org` | 부서별 조직도 |
| `/board` | 게시판 목록 |
| `/board/detail?id=...` | 게시글 상세 |
| `/board/process` | 게시글 작성 |
| `/board/update` | 게시글 수정 |
| `/board/delete` | 게시글 삭제 |
| `/approval` | 전자결재 기안 화면 |
| `/approval/approval-box` | 내 결재함 |
| `/approval/draft-box` | 내 기안함 |
| `/approval/reference-box` | 내 참조함 |
| `/approval/detail?docId=...` | 결재 문서 상세 |

## 파일 업로드 경로

게시판 첨부파일은 `C:/upload`에 저장됩니다. 다른 운영체제나 배포 환경에서는 `FileUtils`의 `BASE_UPLOAD_DIR`와 `BoardController`의 `UPLOAD_DIR`를 동일한 경로로 맞춰야 합니다.

## 참고 사항

- 로그인 사용자 식별은 사번(`emp_num`)을 사용합니다.
- 사용자 역할은 `employees.role`에 저장되며, Spring Security에서 `ROLE_` 접두사를 붙여 인증합니다.
- 전자결재의 결재 차례와 상태 변경은 서비스 계층에서 검증합니다.
- 게시글 수정/삭제 권한은 작성자 본인 또는 관리자 권한을 기준으로 확인합니다.
- `application-local.properties`는 로컬 설정 예시이며, 활성화할 프로필에 맞춰 사용해야 합니다.
