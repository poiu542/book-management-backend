# 📚 AI 표지 생성 도서관리 시스템 — Backend

도서를 등록·관리하고, AI로 표지를 만들어 저장하는 도서관리 시스템의 백엔드입니다.

> **이 저장소는 팀 프로젝트(KT AIVLE School 미니프로젝트 4·5차, 5인)를 개인이 확장한 것입니다.**
> 아래 본문은 **팀 프로젝트 완료 시점(2026.11) 기준**이며,
> 이후 개인이 진행한 작업과 그 과정에서 달라진 내용은 [개인 확장 작업](#개인-확장-작업-202612) 절에 정리했습니다.

- 프론트엔드 레포: [poiu542/book-management-frontend](https://github.com/poiu542/book-management-frontend)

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

<br><br>

---

<br>

# 개인 확장 작업 (2026.12)

위 본문은 **팀 프로젝트 완료 시점(2026.11) 기준**입니다.
아래는 팀 프로젝트 종료 후 개인이 이어서 진행한 작업이며, 이 과정에서 달라진 내용을 함께 정리했습니다.

- 프론트엔드(개인 확장본): [poiu542/book-management-frontend](https://github.com/poiu542/book-management-frontend)

<br>

## 작업 동기

팀 프로젝트는 "기능이 동작하는 것"을 목표로 3일 만에 마무리했습니다.
동작은 했지만 **얼마나 효율적인지는 한 번도 재보지 않았습니다.**

확장 작업의 목표는 기능 추가가 아니라 다음 한 가지였습니다.

> 구현했다 → **측정했고, 원인을 찾았고, 개선을 수치로 확인했다**

모든 작업은 `측정 → 원인 특정 → 변경 → 재측정` 순서로 진행했고,
측정 스크립트와 원본 결과를 `measure/` 에 함께 보관했습니다.

<br>

## 작업 요약

| | 작업 | 결과 |
|---|---|---|
| 1 | H2 → MySQL 8.4 전환 | 저장 시 실패하는 컬럼 타입 결함 발견·수정 |
| 2 | 표지 이미지 저장 구조 개선 | 목록 응답 41,235,012 B → 8,652 B |
| 3 | 서버 페이지네이션·검색 | 목록 응답 8,652 B → 2,689 B |

<br>

### 목록 조회 응답 크기 변화 (도서 20건)

```
원본 (Base64 Data URL)   ████████████████████████████████  41,235,012 B
표지 파일 저장            ▏                                      8,652 B
서버 페이지네이션          ▏                                      2,689 B
```

<br>

## 1. H2 → MySQL 8.4 전환

### 왜

팀 프로젝트는 H2 파일 DB를 사용했습니다. 설정이 간단해 과제에는 적합했지만,

- 실행 환경마다 DB 파일이 따로 생겨 **같은 조건으로 두 번 측정할 수 없었고**
- 실무에서 쓰는 DB와 동작 차이가 있어 **이식성 문제가 드러나지 않았습니다**

Docker Compose로 MySQL 8.4 LTS를 구성해, `docker compose up -d` 한 번으로
동일한 DB 환경이 재현되도록 바꿨습니다.

### 발견 — `cover_image_url`이 TINYTEXT로 생성되고 있었음

전환 직후 스키마를 확인하는 과정에서 결함을 찾았습니다.

```java
@Lob
@Column(nullable = false)   // length 미지정 → 기본값 255
private String coverImageUrl = "";
```

Hibernate는 MySQL에서 CLOB 계열 타입을 `length` 값으로 결정합니다.
`length`를 지정하지 않아 255가 적용되었고, **TINYTEXT(255 바이트)** 컬럼이 만들어졌습니다.

표지는 Base64 Data URL로 약 2 MB입니다. **도서를 한 건만 등록해도 저장에 실패하는 상태**였습니다.
H2에서는 `@Lob`이 CLOB으로 매핑되어 길이 제한이 사실상 없었기 때문에 팀 프로젝트 내내 드러나지 않았습니다.

```java
@Column(nullable = false, length = 16_777_215)   // MEDIUMTEXT (16MB)
```

MySQL 전용 `columnDefinition` 대신 `length`를 쓴 이유는 테스트용 H2와 양쪽에서 동작해야 하기 때문입니다.

> 이 컬럼은 이후 2번 작업에서 `varchar(500)`으로 다시 축소됩니다.

### 그 밖에

- 개발 환경에 MySQL이 이미 설치되어 3306을 점유하고 있어, 호스트 포트를 **3307**로 매핑했습니다.
  (컨테이너 내부 포트는 표준 3306 유지. 원인은 33060 포트가 함께 열린 것을 보고 네이티브 `mysqld`로 특정)
- `spring.config.import` 로 `.env` 를 읽도록 하고 `.env.example` 을 추가했습니다.
- 테스트는 H2 인메모리(`MODE=MySQL`)로 분리했습니다. MySQL 컨테이너 없이도 빌드가 되도록 하기 위함입니다.
- Windows에서 커밋되며 사라졌던 `gradlew` 실행 권한을 복구했습니다 (`git update-index --chmod=+x`).

<br>

## 2. 표지 이미지 저장 구조 개선

### 측정 — 응답의 99.98%가 이미지였음

도서 20건 기준 변경 전 측정값입니다.

| 항목 | 값 |
|---|---|
| `GET /api/books` | 41,235,012 B (39.3 MiB) |
| `GET /api/books/1` | 2,061,749 B |
| `books` 테이블 데이터 | 40.52 MB |

단건 응답 2,061,749 B의 내역입니다.

```
Data URL        2,061,370 B   (base64 2,061,348 + 접두사 22)
나머지 전부           379 B   ← 제목·저자·내용·날짜·상태 등 모든 도서 정보
```

**실제 도서 정보는 379 바이트, 나머지는 전부 이미지**였습니다.

### 변경

Data URL을 서버에서 디코딩해 파일로 저장하고, DB에는 경로만 보관합니다.

```
[변경 전] 프론트 → Data URL(2MB) → DB mediumtext 저장 → 응답에 그대로 포함
[변경 후] 프론트 → Data URL(2MB) → 서버가 디코딩 → 파일 저장
                                 → DB에는 "/api/covers/{uuid}.png" (약 50B)
                                 → 브라우저가 이미지를 별도 요청
```

- `CoverStorage` 인터페이스 + `LocalCoverStorage` 구현
  (구현체 교체로 S3 등 전환 가능하도록 분리)
- `cover_image_url` : `mediumtext`(16MB) → `varchar(500)`
- `/api/covers/**` 정적 서빙 + `Cache-Control: max-age=1y`
- 표지 교체·도서 삭제 시 이전 파일 정리

**요청 형식은 그대로 Data URL을 받습니다.** 기존 클라이언트를 수정하지 않아도 동작하며,
실제로 시드 스크립트를 한 글자도 바꾸지 않고 검증했습니다.

#### 캐시를 1년으로 설정한 근거

파일명이 UUID이므로 **내용이 바뀌면 URL도 바뀝니다.** 같은 URL이 다른 이미지를 가리킬 일이 없어
영구 캐시가 안전합니다. Data URL은 JSON 본문에 포함되어 있어 캐시 대상 자체가 아니었습니다.

실제로 재방문 시 표지 요청이 모두 `(disk cache)` 로 처리되어 네트워크 전송이 0이 되는 것을 확인했습니다.
`304` 가 아닌 `(disk cache)` 이므로 조건부 요청조차 발생하지 않습니다.

#### 입력 검증

Data URL을 서버에서 디코딩하게 되면서 검증을 추가했습니다.

| 검증 | 막는 것 |
|---|---|
| MIME 화이트리스트 (png·jpeg·webp·gif) | `data:text/html;base64,...` 로 스크립트 업로드 |
| 10 MB 크기 제한 | 대용량 파일로 인한 디스크 고갈 |
| 파일명 경로 탈출 차단 | `../` 를 이용한 상위 디렉토리 접근 |

### 측정 결과

| 지표 | 변경 전 | 변경 후 |
|---|---|---|
| 목록 응답 크기 | 41,235,012 B | **8,652 B** |
| 목록 총 시간 | 0.457 s | 0.0075 s |
| 단건 응답 크기 | 2,061,749 B | **431 B** |
| 단건 총 시간 | 0.033 s | 0.0054 s |
| DB 데이터 | 40.52 MB | **0.02 MB** |
| 컬럼 타입 | `mediumtext` | `varchar(500)` |

### 이 수치의 해석

**응답 크기가 4,766배 줄었지만 총 전송량이 그만큼 줄어든 것은 아닙니다.** 이미지는 여전히 받아야 합니다.

| 시나리오 | 변경 전 | 변경 후 | 감소 |
|---|---|---|---|
| 첫 페이지(6권)만 열람 | 41,235,012 B | 9,284,718 B | **77.5 %** |
| 20권 전부 열람 | 41,235,012 B | 30,928,872 B | **25.0 %** |

20권 전부를 열람하는 경우의 감소분 10,306,140 B 는 Base64가 더하던 33 % 오버헤드와 일치합니다.

```
(2,061,348 − 1,546,011) × 20 = 10,306,740 B
```

응답 크기 감소의 실제 의미는 전송량이 아니라 **렌더링 시점**에 있습니다.

- 목록 화면이 이미지 다운로드를 기다리지 않고 즉시 그려집니다 (0.457 s → 0.0075 s)
- 이미지가 별도 요청으로 분리되어 병렬 다운로드가 가능합니다
- 브라우저 캐시가 동작해 재방문 시 이미지 전송이 0이 됩니다
- DB가 이미지 저장소 역할에서 벗어납니다

<br>

## 3. 서버 페이지네이션과 검색

### 문제 — 화면만 나뉘고 데이터는 전부 전송되고 있었음

프론트에는 페이지네이션 UI가 있었지만, **클라이언트에서 배열을 자르는 방식**이었습니다.

```js
const BOOKS_PER_PAGE = 6;
const data = await getBooks();        // 20건 전부 수신
const currentBooks = filtered.slice(startIndex, startIndex + BOOKS_PER_PAGE);
```

화면만 6건씩 나뉠 뿐 네트워크로는 전부 전송되고, **받은 데이터의 70 %는 사용되지 않았습니다.**

이는 PJ4의 json-server 시절 구조가 그대로 남은 것입니다.
로컬 가짜 서버에서는 전체 조회에 비용이 없었고, Spring Boot로 옮길 때 주소만 바꾸면 된다고 보았습니다.
실제로는 전송 모델이 달라졌는데 그 부분이 검토되지 않았습니다.

### 변경

- `PageResponse<T>` DTO 추가
- `Pageable` 기반 조회 — 기본값 `size=6`, `createdAt` 내림차순
- `keyword` 파라미터로 제목·저자 부분 검색 (대소문자 무시)
- `findAllByOrderByCreatedAtDesc()` 제거 — 정렬은 `Pageable` 이 담당

```json
{ "content": [...], "page": 0, "size": 6,
  "totalElements": 20, "totalPages": 4, "first": true, "last": false }
```

#### `Page` 를 직접 반환하지 않은 이유

Spring의 `PageImpl` 을 그대로 직렬화하면 내부 구조(`pageable`, `sort` 등)가 응답에 노출되고,
버전에 따라 JSON 형태가 달라질 수 있습니다. 필요한 필드만 담은 DTO로 감싸 API 계약을 고정했습니다.

#### 검색을 함께 옮긴 이유

클라이언트 필터링은 받아온 배열 안에서만 동작합니다.
페이지네이션만 서버로 옮기면 **1페이지의 6건 안에서만 검색**하게 되어 뒷 페이지의 도서를 찾을 수 없습니다.
둘은 분리할 수 없는 변경이었습니다.

### 측정 결과

| | 변경 전 | 변경 후 |
|---|---|---|
| `GET /api/books` 응답 | 8,652 B | **2,689 B** |
| 응답 크기 특성 | 도서 수에 비례 | 페이지 크기에 고정 |

20건 규모에서 절감폭은 약 6 KB로 체감 차이는 거의 없습니다.
표지 이미지가 전송량을 지배하기 때문입니다. **의미는 확장성에 있습니다.**

| 도서 수 | 변경 전 | 변경 후 |
|---|---|---|
| 20건 | 8,652 B | 2,689 B |
| 1,000건 | 약 433 KB | 2,689 B |

DB 측면에서도 전체 행 조회가 `LIMIT` 조회로 바뀝니다.
변경 전에는 1,000건이면 1,000행을 모두 읽어 메모리에 적재한 뒤 6건만 사용했습니다.

<br>

## 측정 방법

```bash
./measure/measure.sh <라벨>
```

- 도서 20건, 표지 1,546,011 B 동일 파일
- **워밍업 3회 후 5회 측정** (JVM JIT 컴파일이 끝나지 않은 초기 호출을 제외)
- 결과는 타임스탬프가 붙은 파일로 `measure/results/` 에 저장

원본 결과 파일을 모두 커밋해 두었습니다.

```
measure/results/
  before-20261216-225005.txt            41,235,012 B   원본 (Data URL)
  after-20261216-231729.txt                  8,652 B   표지 파일 저장
  before-pagination-20261217-194603.txt      8,652 B   재현 확인
  after-pagination-20261217-200737.txt       2,689 B   서버 페이지네이션
```

세 번째 파일은 **같은 조건에서 이전 측정값이 재현되는지 확인**한 것입니다.
조건이 달라진 상태에서 비교하면 변경의 효과를 말할 수 없습니다.

<br>

## 남은 과제

확장 작업 중 인지했으나 처리하지 않은 항목입니다.

**고아 파일**
파일 저장과 DB 트랜잭션이 분리되어 있어, DB 롤백 시 저장된 파일이 남습니다.
`TransactionSynchronization` 기반 보상 처리 또는 주기적 정리 배치가 필요합니다.

**검색 성능**
`LIKE '%keyword%'` 는 선행 와일드카드 때문에 인덱스를 사용할 수 없습니다.
데이터가 늘면 전체 스캔이 됩니다. Full-Text 인덱스 또는 검색 엔진 도입이 필요합니다.

**인덱스 부재**
`books` 테이블에 PK 외 인덱스가 없습니다. `createdAt` 정렬에 비용이 발생합니다.
현재 데이터 규모에서는 드러나지 않아, 근거 없이 추가하지 않았습니다.

**페이지 크기 상한 없음**
`?size=10000` 으로 전체 조회가 가능합니다.

**테스트와 운영의 DB 불일치**
테스트는 H2, 운영은 MySQL이라 방언 차이로 인한 결함을 놓칠 수 있습니다.
Testcontainers 도입이 정석입니다. 1번 작업에서 발견한 TINYTEXT 문제가 이 간극의 사례입니다.

**이미지 최적화**
리사이즈·WebP 변환은 적용하지 않았습니다.

**데이터 마이그레이션**
2번 작업에서 기존 데이터는 측정용 시드라 재생성했습니다.
운영 데이터였다면 Data URL을 파일로 옮기는 일회성 마이그레이션이 필요합니다.

<br>

## 실행 방법

```bash
git clone https://github.com/poiu542/book-management-backend.git
cd book-management-backend

docker compose up -d        # MySQL 8.4 (호스트 포트 3307)
./gradlew bootRun           # http://localhost:8080
```

카카오 도서 검색을 사용하려면 `.env` 에 키를 넣습니다.

```bash
cp .env.example .env
# KAKAO_REST_KEY=발급받은_키
```

`docker-compose.yml` 의 비밀번호는 로컬 컨테이너 전용이며 공개 샘플 데이터만 저장합니다.
외부 배포 시에는 `.env` 로 분리해야 합니다.

<br>

## 팀 프로젝트에서의 기여

이 저장소는 KT AIVLE School 미니프로젝트 4·5차(5인 팀)의 산출물을 기반으로 합니다.
원본 저장소는 비공개이며, 커밋 히스토리는 팀원의 이메일 주소가 포함되지 않도록 하나로 정리한 뒤 가져왔습니다.

팀 프로젝트에서 담당한 부분입니다.

- GitHub Organization 개설 및 프로젝트 초기 세팅
- ERD·API 정의서 작성
- DTO 설계
- 카카오 도서 검색 API 서버 중계 (B-07)
- 프론트엔드 연동
- README 작성

<br>
