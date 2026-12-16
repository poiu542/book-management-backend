# 📚 AI 표지 생성 도서관리 시스템 — Backend

도서를 등록·관리하고, AI로 표지를 만들어 저장하는 도서관리 시스템의 백엔드입니다.

KT AIVLE School 미니프로젝트 4차에서 React + json-server로 만든 프론트엔드를,
5차에서 **Spring Boot 백엔드로 이전**했습니다.

- 프론트엔드 레포: [book-management-frontend](https://github.com/aivle-book-system-team/book-management-frontend)

<br>

## 왜 백엔드로 이전했나

| json-server (이전) | Spring Boot (현재) |
|---|---|
| 어떤 값이든 그대로 저장 | 서버에서 입력값 검증 (제목 50자, 평점 1~5 등) |
| 독서 시작일·완료일을 프론트가 계산 | **서버가 규칙에 따라 계산** → 화면마다 결과가 달라질 수 없음 |
| 카카오 API 키가 브라우저에 노출 | **키를 서버 환경변수에 보관**하고 서버가 대신 호출 |
| 에러 응답 형식이 제각각 | 모든 에러를 상태·코드·메시지가 담긴 한 형식으로 통일 |

<br>

## 주요 기능

- **도서 CRUD**: 목록(최신순), 상세, 등록, 부분 수정, 삭제
- **독서 상태 관리**: 상태가 바뀔 때 시작일·완료일을 서버가 자동 기록
- **도서 검색**: 카카오 도서 검색 API를 서버가 중계 (키는 서버에만 존재)
- **AI 표지 저장**: 프론트에서 생성한 표지 이미지(base64 Data URL)를 도서에 저장
- **공통 에러 처리**: 검증 실패, 없는 도서, 외부 API 오류를 일관된 메시지로 응답

<br>

## 미션별 구현 내용

### 미션 1. 기획/설계
- 기존 프론트엔드 분석: json-server(`db.json`) + `fetch` 호출 패턴을 기준으로 필요한 API 도출
- ERD 작성: Book 엔티티 필드 도출 (제목, 저자, 내용, 독서 상태, 시작일·완료일, 평점, 한줄평, 표지, 출처 등)
- API 정의서 작성: 프론트 호출 패턴에 맞춘 5개 엔드포인트 (B-01~B-05) + 카카오 검색 중계(B-07)
- 팀 R&R 확정

### 미션 2. 환경설정 + 모든 계층 골격
- Spring Initializr: Spring Boot 4.1.3, Java 17, Gradle, 패키지 `com.aivle.bookapp`
- 계층별 패키지 구성: `entity`, `repository`, `service`, `controller`, `dto`, `config`, `exception`, `client`
- `WebConfig`: `/api/**`에 대해 `http://localhost:5173` CORS 허용
- `application.yaml`: H2 파일 DB, `ddl-auto: update`, `open-in-view: false`, H2 콘솔 활성화
- Git 저장소 생성 및 초기 커밋

### 미션 3. Repository + Service + GET 2종
- `BookRepository`: `JpaRepository` 기본 CRUD + `findAllByOrderByCreatedAtDesc()` (최신순 목록), H2 콘솔로 데이터 확인
- `BookService`: 목록·상세 조회, `@RequiredArgsConstructor`로 **생성자 주입**
- `BookController`: `GET /api/books`, `GET /api/books/{id}`
- 프론트 1차 연동: `.env`의 `VITE_API_BASE`를 `http://localhost:8080/api`로 변경

### 미션 4. POST/PATCH/DELETE + 검증
- 등록·부분 수정·삭제 구현: `POST /api/books`(201), `PATCH /api/books/{id}`(200), `DELETE /api/books/{id}`(204)
- 부분 수정 규칙: 요청에서 `null`인 필드는 변경하지 않음
- 서버가 정하는 값: 독서 상태가 바뀔 때만 시작일·완료일 계산, 내용이 실제로 바뀌면 `contentSource`를 `user`로 변경
- 입력 검증: `@NotBlank`, `@Size`, `@Min`/`@Max`, `@Pattern`을 **요청 DTO**(`BookCreateRequest`, `BookUpdateRequest`)에 적용하고 Controller에서 `@Valid`로 검사
  - 엔티티에는 `@Column(nullable, length)`로 DB 수준 제약을 둠

> **검증 어노테이션을 Entity가 아닌 DTO에 둔 이유**
> - **요청마다 규칙이 다릅니다.** 등록은 제목·저자·내용이 필수지만, 부분 수정은 모든 필드가 선택입니다. 엔티티 하나에 검증을 두면 두 규칙을 함께 표현할 수 없습니다.
> - **엔티티를 API에 노출하지 않습니다.** 요청은 DTO로 받고 응답도 DTO(`BookResponse`)로 변환하므로, 외부 입력을 검사하는 위치도 입력이 들어오는 DTO가 맞습니다.
> - **잘못된 값을 DB 작업 전에 차단합니다.** Controller 진입 시점에 400으로 응답하므로 Service와 DB까지 내려가지 않습니다.

### 미션 5. 사용자 정의 예외 + @Transactional
- `exception/BookNotFoundException` 생성
- `BookService`의 공통 조회 메서드(`findBookById`)에서 도서가 없으면 예외 발생 → 상세 조회·수정·삭제에 모두 적용
- 클래스에 `@Transactional(readOnly = true)`, 등록·수정·삭제 메서드에 `@Transactional` 적용

### 미션 6. 전역 예외 처리
- `GlobalExceptionHandler`(`@RestControllerAdvice`)로 모든 Controller의 예외를 한곳에서 처리
- `ResponseEntityExceptionHandler`를 상속해 Spring MVC 표준 예외(잘못된 JSON, 타입 불일치, 없는 주소 등)도 같은 형식으로 응답
- 도서 없음 → **404** `BOOK_NOT_FOUND`, 검증 실패 → **400** (필드별 메시지를 `errors`에 포함)
- `ErrorCode` enum + `BusinessException`으로 서비스 규칙 위반을 상태 코드·메시지와 함께 표현

### 미션 7. AI 표지 생성 흐름
- **Frontend**: `coverApi.js`가 OpenAI 이미지 API를 직접 호출하고, 응답의 `b64_json`을 `data:image/png;base64,...` 형태의 Data URL로 변환
- **Backend**: 표지 저장은 별도 API 없이 도서 부분 수정 API(`PATCH /api/books/{id}`)로 `coverImageUrl`, `coverSource`를 전달
- **DB**: Data URL은 수 MB 크기이므로 `coverImageUrl` 컬럼을 `@Lob`(대용량 텍스트)으로 지정
- 흐름: React → OpenAI(생성) → React(Data URL 변환) → Backend(PATCH) → H2 저장

<br>

## 시스템 구성도

```mermaid
flowchart LR
    user(["👤 사용자"])

    subgraph local["로컬 실행 환경"]
        fe["<b>Frontend</b><br>React 19 · Vite<br>localhost:5173"]
        be["<b>Backend API</b><br>Spring Boot 4.1<br>Java 17<br>localhost:8080"]
        db[("<b>Database</b><br>H2 파일 모드<br>./data/bookdb")]
    end

    kakao["<b>카카오 도서 검색 API</b><br>외부 시스템"]
    openai["<b>OpenAI 이미지 API</b><br>외부 시스템"]

    user -->|"화면 사용"| fe
    fe -->|"도서 CRUD<br>도서 검색<br>표지 저장 (PATCH)<br>REST / JSON"| be
    be -->|"JPA"| db
    be -->|"도서 검색 중계<br>HTTPS<br>서버 보관 키"| kakao
    fe -.->|"표지 생성 요청<br>→ 이미지(base64) 응답<br>HTTPS · 브라우저 직접 호출"| openai

    classDef internal fill:#E8F1FB,stroke:#3B7DD8,color:#1A1A1A
    classDef external fill:#F2F2F2,stroke:#8A8A8A,color:#1A1A1A,stroke-dasharray:4 3
    class fe,be,db internal
    class kakao,openai external
    style local fill:#FAFAFA,stroke:#BBBBBB,color:#555555
```

> **범례**
> - 파란 상자: 우리가 만든 시스템 · 회색 점선 상자: 외부 시스템
> - 화살표: 호출하는 쪽 → 호출받는 쪽
> - 실선: 백엔드를 거치는 흐름 · 점선: 브라우저가 외부 API를 직접 호출 (과제 요구사항)

| 기능 | 요청 경로 (순서대로) |
|---|---|
| 도서 관리 | Frontend → Backend → H2 |
| 도서 검색 | Frontend → Backend → 카카오 API (API 키는 서버에만 보관) |
| AI 표지 | ① Frontend → OpenAI: 이미지 생성 요청, 이미지(base64)를 응답으로 받음<br>② Frontend → Backend `PATCH /api/books/{id}` → H2에 저장 |

> 표지는 URL이 아니라 이미지 데이터 자체(`data:image/png;base64,...`)로 저장되므로 시간이 지나도 깨지지 않습니다.

<br>

## 기술 스택

| 구분 | 사용 기술 |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 4.1.3 (Web MVC, Data JPA, Validation) |
| Database | H2 (파일 모드) |
| API 문서 | springdoc-openapi (Swagger UI) |
| 외부 API | 카카오 도서 검색 |
| Build | Gradle |
| 기타 | Lombok |

<br>

## 실행 방법

### 1. 사전 준비
- JDK 17
- 카카오 REST API 키 (도서 검색용)

### 2. 카카오 키 설정

키는 코드나 설정 파일에 넣지 않고 **환경변수**로 전달합니다.

**IntelliJ**
1. 실행 구성 `BookappApplication` → **구성 편집**
2. **옵션 수정** → **환경 변수** 체크
3. `KAKAO_REST_KEY=발급받은키` 입력 → 적용

> ⚠️ **"프로젝트 파일로 저장"은 체크하지 마세요.** 키가 든 설정 파일이 커밋될 수 있습니다.

**터미널 (Windows)**
```bat
set KAKAO_REST_KEY=발급받은키
gradlew.bat bootRun
```

> 키가 없어도 서버는 실행됩니다. 도서 검색만 실패(502)합니다.

### 3. 서버 실행

`BookappApplication` 실행 → 로그에 `Started BookappApplication`이 보이면 성공 (포트 **8080**)

### 4. 프론트엔드와 함께 실행

1. 백엔드 실행 (8080)
2. 프론트 `.env`에 `VITE_API_BASE=http://localhost:8080/api`
3. 프론트에서 `npm run dev` → 브라우저에서 http://localhost:5173

### 주요 주소

| 용도 | 주소 |
|---|---|
| Swagger UI (API 명세·테스트) | http://localhost:8080/swagger-ui.html |
| H2 콘솔 | http://localhost:8080/h2-console |

> H2 콘솔 접속 시 JDBC URL을 `jdbc:h2:file:./data/bookdb`로 바꿔야 합니다. (User `sa`, 비밀번호 없음)

### 참고: DB 구조를 바꾼 경우

`ddl-auto: update`는 컬럼 타입 변경을 반영하지 않습니다.
엔티티를 수정했다면 서버를 끄고 `data/` 폴더를 삭제한 뒤 다시 실행하세요.

<br>

## API

| ID | Method | 경로 | 설명 | 성공 |
|---|---|---|---|---|
| B-01 | GET | `/api/books` | 도서 목록 (최신순) | 200 |
| B-02 | GET | `/api/books/{id}` | 도서 상세 | 200 |
| B-03 | POST | `/api/books` | 도서 등록 | 201 |
| B-04 | PATCH | `/api/books/{id}` | 도서 부분 수정 (표지 저장 포함) | 200 |
| B-05 | DELETE | `/api/books/{id}` | 도서 삭제 | 204 |
| B-07 | GET | `/api/book-search?query=` | 카카오 도서 검색 중계 | 200 |

요청·응답 필드는 서버 실행 후 **Swagger UI**에서 확인할 수 있습니다.

> **경로에 `/api` 접두사를 붙인 이유**
> 미션 안내의 `/books` 대신 `/api/books`를 사용했습니다.
> - **API와 화면 주소를 구분합니다.** 프론트 라우트(`/books`, `/books/1`)와 서버 API 주소가 겹치지 않습니다.
> - **설정 범위를 한 번에 지정합니다.** CORS를 `/api/**` 하나로 적용할 수 있습니다.
> - **프론트 설정이 단순해집니다.** `VITE_API_BASE=http://localhost:8080/api` 하나로 모든 요청 주소가 정해집니다.

### 서버가 정하는 값

- `id`, `createdAt`, `updatedAt`: 자동 생성
- `startedAt`, `finishedAt`: 독서 상태가 **바뀔 때만** 계산

| 바뀐 상태 | startedAt | finishedAt |
|---|---|---|
| `unread` | 비움 | 비움 |
| `reading` | 기존 값 유지, 없으면 현재 시각 | 비움 |
| `completed` | 기존 값 유지, 없으면 현재 시각 | 현재 시각 |

### 에러 응답

```json
{
  "timestamp": "2026-12-08T04:08:44.876299400Z",
  "status": 404,
  "code": "BOOK_NOT_FOUND",
  "message": "존재하지 않는 도서입니다.",
  "method": "GET",
  "path": "/api/books/9999",
  "errors": {}
}
```

- `code`: 에러 종류를 구분하는 값 (프론트 분기용)
- `message`: 사용자에게 그대로 보여줄 수 있는 문구
- `errors`: 입력값 검증 실패 시 필드별 메시지

| 상태 | 상황 |
|---|---|
| 400 | 입력값 검증 실패, 허용되지 않은 값, 필수 파라미터 누락 |
| 404 | 존재하지 않는 도서 |
| 502 | 카카오 API 호출 실패 |
| 500 | 예상하지 못한 서버 오류 |

<br>

## 프로젝트 구조

```
src/main/java/com/aivle/bookapp
├─ config/       CORS, JPA Auditing 설정
├─ controller/   요청을 받아 Service에 전달 (BookController, BookSearchController)
├─ service/      비즈니스 규칙 (날짜 계산, 내용 출처 변경)
├─ repository/   DB 접근 (Spring Data JPA)
├─ entity/       Book 엔티티, enum (ReadingStatus, CoverSource, ContentSource)
├─ dto/          요청·응답 객체 (record)
├─ client/       외부 API 호출 (KakaoBookClient)
└─ exception/    에러 코드, 공통 에러 응답, 전역 예외 처리
```

- 엔티티를 그대로 응답하지 않고 **DTO로 변환**해 반환합니다.
- enum은 Java에서는 대문자 상수, JSON과 DB에서는 소문자(`unread`, `none`, `user` 등)로 다룹니다.

<br>

## 트러블슈팅

| 문제 | 원인 | 해결 |
|---|---|---|
| Spring Boot 4.1.2에서 보안 취약점 경고 | 함께 포함된 jackson-databind 3.1.7의 취약점 (CVSS 9.8) | Spring Boot 4.1.3으로 올려 3.1.8 적용 |
| enum이 DB에 대문자로 저장됨 | `@Enumerated`가 붙은 필드에는 AttributeConverter가 적용되지 않음 | `@Convert`로 바꿔 JSON·DB 모두 소문자로 통일 |
| 카카오 API 키가 서버 로그에 남음 | 카카오 에러 응답 본문에 키가 포함되어 그대로 로그에 기록됨 | 에러 로그에 상태 코드만 남기도록 변경 |
| 테스트 실행 시 H2 AssertionError | H2 파일 DB 내부 오류가 테스트 환경의 assertion 옵션(`-ea`)에서 드러남 | 테스트 일시 보류, 테스트 전용 메모리 DB로 전환 예정 |

<br>

## 알려진 한계

- **평점을 지울 수 없음**: 부분 수정(PATCH)에서 `null`은 "변경하지 않음"을 뜻하도록 설계했기 때문입니다.
  값 삭제를 지원하려면 삭제를 표현하는 별도 규칙이 필요합니다.
- **표지 생성은 브라우저에서 OpenAI를 직접 호출**: 과제 요구사항에 따른 구조입니다.
  API 키가 브라우저에 있으므로, 실서비스라면 카카오 검색처럼 서버 호출로 옮겨야 합니다.
- **회원 기능 없음**: 회원가입·로그인(세션 인증)과 도서 소유자 확인은 `feat/auth` 브랜치에서 개발 중이며, 이번 제출본에는 포함하지 않았습니다.
- **일부 단위 테스트 보류**: 위 H2 오류로 `BookServiceUpdateTest`를 `@Disabled` 처리 *(수정 예정)*

<br>

## 팀

| 이름 | GitHub | 담당 |
|---|---|---|
| 김영인 | [@poiu542](https://github.com/poiu542) | 팀장·PM, 프로젝트 초기 구성, 도서 검색(카카오 중계) |
| 정세인 | [@j34559106-lab](https://github.com/j34559106-lab) | 백엔드 개발(1)·검토 담당, 도서 조회·삭제 연동, 결과보고서|
| 김영빈 | [@StrayTakodachi](https://github.com/StrayTakodachi) | 발표자·백엔드 개발(3), BookController 및 API 엔드포인트 구성, 서버 연결 테스트|
| 오수진 | [@osg0302199-arch](https://github.com/osg0302199-arch) | 백엔드 개발(2), 타임키퍼, BookService·CRUD 비즈니스 로직, 예외 처리 및 트랜잭션 관리, 세션 기반 인증·접근 제어 및 보안 테스트|
| 서동기 | [@seodongki7078-gif](https://github.com/seodongki7078-gif) | AI/FE 연동, PPT 제작, AI 표지 생성모달 구성|
| 한승연 | [@hanseungye](https://github.com/hanseungye) | 통합 · 예외 처리, ErrorCode Enum 기반 오류 코드 정의 및 관리, GlobalExceptionHandler 기반 전역 예외 처리 구현, ErrorResponse 기반 공통 오류 응답 형식 표준화|

<br>