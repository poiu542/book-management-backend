package com.aivle.bookapp.exception;

public class BusinessException extends RuntimeException {

    private final ErrorCode errorCode;

    // 기본 사용자 정의 예외
    public BusinessException(ErrorCode errorCode) {
        super(errorCode.getMessage());
        this.errorCode = errorCode;
    }

    // 외부 API 오류 등 기존 예외 원인 보존
    public BusinessException(
            ErrorCode errorCode,
            Throwable cause
    ) {
        super(errorCode.getMessage(), cause);
        this.errorCode = errorCode;
    }

    // GlobalExceptionHandler에서 ErrorCode 조회
    public ErrorCode getErrorCode() {
        return errorCode;
    }
}