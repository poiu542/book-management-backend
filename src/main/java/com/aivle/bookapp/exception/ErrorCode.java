
package com.aivle.bookapp.exception;

import org.springframework.http.HttpStatus;

public enum ErrorCode {

    // ==================================================
    // 01. COMMON - 공통 요청 오류
    // ==================================================

    // 400 Bad Request
    // 클라이언트가 잘못된 요청을 보낸 경우
    INVALID_REQUEST(
            HttpStatus.BAD_REQUEST,
            "잘못된 요청입니다."
    ),

    // 400 Bad Request
    // JSON 문법 오류 또는 Request Body가 누락된 경우
    INVALID_REQUEST_BODY(
            HttpStatus.BAD_REQUEST,
            "요청 데이터 형식이 올바르지 않습니다."
    ),

    // 400 Bad Request
    // 숫자형 ID에 문자열을 전달하는 등 타입이 일치하지 않는 경우
    // 예: GET /api/books/abc
    INVALID_PARAMETER_TYPE(
            HttpStatus.BAD_REQUEST,
            "요청 파라미터 타입이 올바르지 않습니다."
    ),

    // 400 Bad Request
    // DTO의 @Valid, @NotBlank, @Size 등 유효성 검증에 실패한 경우
    VALIDATION_FAILED(
            HttpStatus.BAD_REQUEST,
            "입력값 검증에 실패했습니다."
    ),

    // 404 Not Found
    // 존재하지 않는 API 주소로 요청한 경우
    // 예: GET /api/bookss
    API_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "요청하신 API를 찾을 수 없습니다."
    ),

    // 405 Method Not Allowed
    // 해당 API가 지원하지 않는 HTTP Method로 요청한 경우
    // 예: PUT /api/books/1 (PUT 미구현 상태)
    METHOD_NOT_ALLOWED(
            HttpStatus.METHOD_NOT_ALLOWED,
            "지원하지 않는 HTTP 요청 방식입니다."
    ),

    // 415 Unsupported Media Type
    // 서버에서 지원하지 않는 Content-Type으로 요청한 경우
    // 예: application/json 대신 text/plain 전송
    UNSUPPORTED_MEDIA_TYPE(
            HttpStatus.UNSUPPORTED_MEDIA_TYPE,
            "지원하지 않는 데이터 형식입니다."
    ),


    // ==================================================
    // 02. GET - 도서 목록 및 상세 조회 오류
    // GET /api/books
    // GET /api/books/{id}
    // ==================================================

    // 400 Bad Request
    // 도서 ID가 0 이하인 경우
    // 예: GET /api/books/-1
    // PATCH, DELETE에서도 공통으로 사용
    INVALID_BOOK_ID(
            HttpStatus.BAD_REQUEST,
            "올바르지 않은 도서 ID입니다."
    ),

    // 404 Not Found
    // 요청한 ID에 해당하는 도서가 DB에 존재하지 않는 경우
    // 예: GET /api/books/999999
    // PATCH, DELETE에서도 공통으로 사용
    BOOK_NOT_FOUND(
            HttpStatus.NOT_FOUND,
            "존재하지 않는 도서입니다."
    ),

    // 500 Internal Server Error
    // 도서 목록 또는 상세 조회 중 예상하지 못한 서버 오류 발생
    BOOK_READ_FAILED(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "도서 조회 중 오류가 발생했습니다."
    ),


    // ==================================================
    // 03. POST - 도서 등록 오류
    // POST /api/books
    // 입력값 검증 오류는 PATCH에서도 재사용
    // ==================================================

    // 400 Bad Request
    // 제목 누락, null, 공백 또는 50자 초과
    INVALID_BOOK_TITLE(
            HttpStatus.BAD_REQUEST,
            "도서 제목은 1~50자로 입력해야 합니다."
    ),

    // 400 Bad Request
    // 저자 누락, null, 공백 또는 20자 초과
    INVALID_BOOK_AUTHOR(
            HttpStatus.BAD_REQUEST,
            "저자는 1~20자로 입력해야 합니다."
    ),

    // 400 Bad Request
    // 도서 내용 누락, null, 공백 또는 2000자 초과
    INVALID_BOOK_CONTENT(
            HttpStatus.BAD_REQUEST,
            "도서 내용은 1~2000자로 입력해야 합니다."
    ),

    // 400 Bad Request
    // 정의되지 않은 독서 상태를 입력한 경우
    // 허용 값: unread, reading, completed
    INVALID_READING_STATUS(
            HttpStatus.BAD_REQUEST,
            "올바르지 않은 독서 상태입니다."
    ),

    // 400 Bad Request
    // 별점이 1~5 사이의 정수가 아닌 경우
    // 단, null은 미평가 상태이므로 정상 처리
    INVALID_RATING(
            HttpStatus.BAD_REQUEST,
            "별점은 1~5 사이의 정수여야 합니다."
    ),

    // 400 Bad Request
    // 한 줄 평이 100자를 초과한 경우
    INVALID_ONE_LINE_REVIEW(
            HttpStatus.BAD_REQUEST,
            "한 줄 평은 100자 이하로 입력해야 합니다."
    ),

    // 400 Bad Request
    // 허용되지 않은 표지 이미지 출처를 입력한 경우
    // 허용 값: none, external, ai
    INVALID_COVER_SOURCE(
            HttpStatus.BAD_REQUEST,
            "올바르지 않은 표지 출처입니다."
    ),

    // 400 Bad Request
    // 허용되지 않은 도서 내용 출처를 입력한 경우
    // 허용 값: user, external
    INVALID_CONTENT_SOURCE(
            HttpStatus.BAD_REQUEST,
            "올바르지 않은 내용 출처입니다."
    ),

    // 400 Bad Request
    // ISBN 길이가 13자를 초과한 경우
    INVALID_ISBN(
            HttpStatus.BAD_REQUEST,
            "ISBN은 13자 이하로 입력해야 합니다."
    ),

    // 400 Bad Request
    // 출처 URL의 길이가 500자를 초과한 경우
    INVALID_SOURCE_URL(
            HttpStatus.BAD_REQUEST,
            "출처 URL은 500자 이하로 입력해야 합니다."
    ),

    // 409 Conflict
    // 이미 등록된 도서를 중복 등록하려는 경우
    // 중복 등록 방지 정책이 구현된 경우에만 사용
    BOOK_DUPLICATE(
            HttpStatus.CONFLICT,
            "이미 등록된 도서입니다."
    ),

    // 500 Internal Server Error
    // 입력값은 정상이지만 도서 등록 과정에서
    // 예상하지 못한 서버 오류가 발생한 경우
    BOOK_CREATE_FAILED(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "도서 등록 중 오류가 발생했습니다."
    ),


    // ==================================================
    // 04. PATCH (UPDATE) - 도서 수정 오류
    // PATCH /api/books/{id}
    //
    // 공통 재사용 오류:
    // INVALID_BOOK_ID       : 400
    // INVALID_BOOK_TITLE    : 400
    // INVALID_BOOK_AUTHOR   : 400
    // INVALID_BOOK_CONTENT  : 400
    // INVALID_READING_STATUS: 400
    // INVALID_RATING        : 400
    // INVALID_ONE_LINE_REVIEW: 400
    // INVALID_COVER_SOURCE  : 400
    // BOOK_NOT_FOUND        : 404
    // BOOK_DUPLICATE        : 409 (정책 적용 시)
    // ==================================================

    // 400 Bad Request
    // 수정이 허용되지 않은 필드를 변경하려는 경우
    // 엄격한 필드 검증 정책을 적용할 때 사용
    INVALID_UPDATE_FIELD(
            HttpStatus.BAD_REQUEST,
            "수정할 수 없는 필드입니다."
    ),

    // 409 Conflict
    // 여러 사용자가 동일한 도서를 동시에 수정하여
    // 데이터 버전 충돌이 발생한 경우
    // 낙관적 락 등 동시성 제어 구현 시 사용
    BOOK_UPDATE_CONFLICT(
            HttpStatus.CONFLICT,
            "도서 수정 중 충돌이 발생했습니다."
    ),

    // 500 Internal Server Error
    // 도서 수정 또는 변경 사항 저장 과정에서
    // 예상하지 못한 서버 오류가 발생한 경우
    BOOK_UPDATE_FAILED(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "도서 수정 중 오류가 발생했습니다."
    ),


    // ==================================================
    // 05. DELETE - 도서 삭제 오류
    // DELETE /api/books/{id}
    //
    // 공통 재사용 오류:
    // INVALID_BOOK_ID       : 400
    // INVALID_PARAMETER_TYPE: 400
    // BOOK_NOT_FOUND        : 404
    // ==================================================

    // 409 Conflict
    // 다른 데이터에서 해당 도서를 참조하고 있어
    // 외래키 제약조건 등으로 삭제할 수 없는 경우
    // 향후 관련 테이블이 추가되었을 때 사용
    BOOK_DELETE_CONFLICT(
            HttpStatus.CONFLICT,
            "현재 도서를 삭제할 수 없습니다."
    ),

    // 500 Internal Server Error
    // 도서 삭제 과정에서 예상하지 못한 서버 오류 발생
    BOOK_DELETE_FAILED(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "도서 삭제 중 오류가 발생했습니다."
    ),


    // ==================================================
    // 06. SERVER / DATABASE - 서버 및 DB 오류
    // ==================================================

    // 500 Internal Server Error
    // 데이터베이스 연결, SQL 실행, 트랜잭션 처리 등
    // 예상하지 못한 DB 오류가 발생한 경우
    DATABASE_ERROR(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "데이터베이스 처리 중 오류가 발생했습니다."
    ),

    // 500 Internal Server Error
    // 별도로 정의되지 않은 서버 내부 예외가 발생한 경우
    INTERNAL_SERVER_ERROR(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "서버 내부 오류가 발생했습니다."
    ),

    // 503 Service Unavailable
    // 서버 과부하, 점검 등으로 일시적으로
    // 서비스 요청을 처리할 수 없는 경우
    SERVICE_UNAVAILABLE(
            HttpStatus.SERVICE_UNAVAILABLE,
            "현재 서비스를 사용할 수 없습니다."
    ),


    // ==================================================
    // 07. EXTERNAL API - 외부 API 연동 오류
    // GET /api/book-search
    // POST /api/covers
    // ==================================================

    // 502 Bad Gateway
    // 카카오 도서 검색 또는 OpenAI 이미지 생성 등
    // 외부 API 호출에 실패한 경우
    EXTERNAL_API_ERROR(
            HttpStatus.BAD_GATEWAY,
            "외부 도서 검색 서비스 호출에 실패했습니다."
    );


    // ==================================================
    // 08. 필드 및 생성자
    // ==================================================

    // HTTP 응답 상태 코드
    private final HttpStatus status;

    // 클라이언트에게 전달할 오류 메시지
    private final String message;

    // ErrorCode Enum 생성자
    ErrorCode(HttpStatus status, String message) {
        this.status = status;
        this.message = message;
    }

    // HTTP 상태 객체 반환
    // 예: HttpStatus.NOT_FOUND
    public HttpStatus getStatus() {
        return status;
    }

    // HTTP 상태 숫자 반환
    // 예: 400, 404, 500
    public int getStatusCode() {
        return status.value();
    }

    // 오류 메시지 반환
    public String getMessage() {
        return message;
    }
}
