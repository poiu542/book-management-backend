package com.aivle.bookapp.exception;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.TypeMismatchException;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import tools.jackson.databind.DatabindException;

import java.time.Instant;
import java.util.Map;
import java.util.TreeMap;

@RestControllerAdvice
public class GlobalExceptionHandler
        extends ResponseEntityExceptionHandler {

    // ==================================================
    // 01. COMMON - Spring MVC 공통 요청 오류
    //
    // 400 : 잘못된 요청 / JSON / 파라미터
    // 404 : 존재하지 않는 API 주소
    // 405 : 지원하지 않는 HTTP Method
    // 415 : 지원하지 않는 Content-Type
    // ==================================================

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex,
            Object body,
            HttpHeaders headers,
            HttpStatusCode statusCode,
            WebRequest request
    ) {

        ErrorCode errorCode;

        switch (statusCode.value()) {

            case 400 -> {

                // 잘못된 JSON 및 요청 Body
                if (ex instanceof HttpMessageNotReadableException) {
                    errorCode = ErrorCode.INVALID_REQUEST_BODY;
                }

                // 숫자형 ID에 문자열 입력
                else if (ex instanceof TypeMismatchException) {
                    errorCode = ErrorCode.INVALID_PARAMETER_TYPE;
                }

                // 기타 잘못된 요청
                else {
                    errorCode = ErrorCode.INVALID_REQUEST;
                }
            }

            case 404 ->
                    errorCode = ErrorCode.API_NOT_FOUND;

            case 405 ->
                    errorCode = ErrorCode.METHOD_NOT_ALLOWED;

            case 415 ->
                    errorCode = ErrorCode.UNSUPPORTED_MEDIA_TYPE;

            case 500 ->
                    errorCode = ErrorCode.INTERNAL_SERVER_ERROR;

            case 502 ->
                    errorCode = ErrorCode.EXTERNAL_API_ERROR;

            case 503 ->
                    errorCode = ErrorCode.SERVICE_UNAVAILABLE;

            // ErrorCode에 정의되지 않은 HTTP 상태는
            // Spring MVC 기본 처리 방식 유지
            default -> {
                return super.handleExceptionInternal(
                        ex, body, headers, statusCode, request
                );
            }
        }

        // 서버 오류는 상세 내용을 서버 로그에 기록
        if (statusCode.is5xxServerError()) {
            logger.error("Spring MVC 처리 오류", ex);
        }

        ErrorResponse response = createErrorResponse(
                errorCode,
                request,
                Map.of()
        );

        return super.handleExceptionInternal(
                ex,
                response,
                headers,
                statusCode,
                request
        );
    }


    // ==================================================
    // 02. POST / PATCH - DTO 입력값 검증 오류
    //
    // @Valid
    // @NotBlank
    // @Size
    // @Pattern
    // @Min
    // @Max
    // ==================================================

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {

        // 필드별 오류 메시지 저장
        // TreeMap을 사용하여 필드 순서 고정
        Map<String, String> errors = new TreeMap<>();

        for (FieldError fieldError
                : ex.getBindingResult().getFieldErrors()) {

            String field = fieldError.getField();

            ErrorCode fieldCode = getFieldErrorCode(field);

            // 기존 ErrorCode에 정의된 메시지 재사용
            errors.putIfAbsent(
                    field,
                    fieldCode.getMessage()
            );
        }

        ErrorCode errorCode = ErrorCode.VALIDATION_FAILED;

        // 필드 하나만 실패하면 구체적인 오류 코드 반환
        if (errors.size() == 1
                && ex.getBindingResult().getGlobalErrors().isEmpty()) {

            String field = errors.keySet()
                    .iterator()
                    .next();

            errorCode = getFieldErrorCode(field);
        }

        // 여러 필드가 실패하면 VALIDATION_FAILED 반환
        ErrorResponse response = createErrorResponse(
                errorCode,
                request,
                errors
        );

        return super.handleExceptionInternal(
                ex,
                response,
                headers,
                status,
                request
        );
    }


    // ==================================================
    // 03. JSON 역직렬화 오류
    //
    // 잘못된 JSON 문법
    // Request Body 누락
    // Enum에 정의되지 않은 값
    // 잘못된 별점 데이터 타입
    // ==================================================

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            HttpMessageNotReadableException ex,
            HttpHeaders headers,
            HttpStatusCode status,
            WebRequest request
    ) {

        ErrorCode errorCode = ErrorCode.INVALID_REQUEST_BODY;

        Map<String, String> errors = Map.of();

        Throwable cause = ex.getCause();

        // Spring Boot 4의 Jackson 3 기준
        // JSON 역직렬화 실패 필드 확인
        while (cause != null) {

            if (cause instanceof DatabindException jacksonException
                    && !jacksonException.getPath().isEmpty()) {

                String field = jacksonException.getPath()
                        .get(0)
                        .getPropertyName();

                if (field != null) {

                    errorCode = switch (field) {

                        case "readingStatus" ->
                                ErrorCode.INVALID_READING_STATUS;

                        case "coverSource" ->
                                ErrorCode.INVALID_COVER_SOURCE;

                        case "contentSource" ->
                                ErrorCode.INVALID_CONTENT_SOURCE;

                        case "rating" ->
                                ErrorCode.INVALID_RATING;

                        default ->
                                ErrorCode.INVALID_REQUEST_BODY;
                    };

                    errors = Map.of(
                            field,
                            errorCode.getMessage()
                    );

                    break;
                }
            }

            cause = cause.getCause();
        }

        ErrorResponse response = createErrorResponse(
                errorCode,
                request,
                errors
        );

        return super.handleExceptionInternal(
                ex,
                response,
                headers,
                status,
                request
        );
    }


    // ==================================================
    // 04. GET / PATCH / DELETE
    // 존재하지 않는 도서 조회 및 처리 오류
    //
    // GET    /api/books/999999
    // PATCH  /api/books/999999
    // DELETE /api/books/999999
    // ==================================================

    @ExceptionHandler(BookNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleBookNotFound(
            BookNotFoundException ex,
            HttpServletRequest request
    ) {

        return buildErrorResponse(
                ErrorCode.BOOK_NOT_FOUND,
                request
        );
    }


    // ==================================================
    // 05. BUSINESS - 서비스 로직에서 발생하는 예외
    //
    // INVALID_BOOK_ID
    // BOOK_DUPLICATE
    // INVALID_UPDATE_FIELD
    // BOOK_UPDATE_CONFLICT
    // BOOK_DELETE_CONFLICT
    // EXTERNAL_API_ERROR
    // ==================================================

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ErrorResponse> handleBusinessException(
            BusinessException ex,
            HttpServletRequest request
    ) {

        ErrorCode errorCode = ex.getErrorCode();

        if (errorCode.getStatus().is5xxServerError()) {
            logger.error("서비스 처리 오류", ex);
        }

        return buildErrorResponse(
                errorCode,
                request
        );
    }


    // ==================================================
    // 06. DATABASE - 데이터베이스 오류
    //
    // DB 연결 실패
    // SQL 실행 실패
    // 데이터 저장 실패
    // 데이터 조회 실패
    // ==================================================

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorResponse> handleDatabaseException(
            DataAccessException ex,
            HttpServletRequest request
    ) {

        logger.error("데이터베이스 처리 오류", ex);

        return buildErrorResponse(
                ErrorCode.DATABASE_ERROR,
                request
        );
    }


    // ==================================================
    // 07. SERVER - 예상하지 못한 서버 내부 오류
    //
    // 별도로 정의되지 않은 예외 처리
    // 상세 스택 트레이스는 클라이언트에게 노출하지 않음
    // ==================================================

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleUnexpectedException(
            Exception ex,
            HttpServletRequest request
    ) {

        logger.error("예상하지 못한 서버 내부 오류", ex);

        return buildErrorResponse(
                ErrorCode.INTERNAL_SERVER_ERROR,
                request
        );
    }


    // ==================================================
    // 08. FIELD ERROR MAPPING
    //
    // DTO 필드와 기존 ErrorCode 매핑
    // ==================================================

    private ErrorCode getFieldErrorCode(String field) {

        return switch (field) {

            case "title" ->
                    ErrorCode.INVALID_BOOK_TITLE;

            case "author" ->
                    ErrorCode.INVALID_BOOK_AUTHOR;

            case "content" ->
                    ErrorCode.INVALID_BOOK_CONTENT;

            case "readingStatus" ->
                    ErrorCode.INVALID_READING_STATUS;

            case "rating" ->
                    ErrorCode.INVALID_RATING;

            case "oneLineReview" ->
                    ErrorCode.INVALID_ONE_LINE_REVIEW;

            case "coverSource" ->
                    ErrorCode.INVALID_COVER_SOURCE;

            case "contentSource" ->
                    ErrorCode.INVALID_CONTENT_SOURCE;

            case "isbn" ->
                    ErrorCode.INVALID_ISBN;

            case "sourceUrl" ->
                    ErrorCode.INVALID_SOURCE_URL;

            default ->
                    ErrorCode.VALIDATION_FAILED;
        };
    }


    // ==================================================
    // 09. ERROR RESPONSE - 공통 오류 응답 생성
    // ==================================================

    private ErrorResponse createErrorResponse(
            ErrorCode errorCode,
            WebRequest request,
            Map<String, String> errors
    ) {

        HttpServletRequest servletRequest =
                ((ServletWebRequest) request).getRequest();

        return createErrorResponse(
                errorCode,
                servletRequest,
                errors
        );
    }


    private ErrorResponse createErrorResponse(
            ErrorCode errorCode,
            HttpServletRequest request,
            Map<String, String> errors
    ) {

        return new ErrorResponse(
                Instant.now(),
                errorCode.getStatusCode(),
                errorCode.name(),
                errorCode.getMessage(),
                request.getMethod(),
                request.getRequestURI(),
                errors
        );
    }


    private ResponseEntity<ErrorResponse> buildErrorResponse(
            ErrorCode errorCode,
            HttpServletRequest request
    ) {

        ErrorResponse response = createErrorResponse(
                errorCode,
                request,
                Map.of()
        );

        return ResponseEntity
                .status(errorCode.getStatus())
                .body(response);
    }



}