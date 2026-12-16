package com.aivle.bookapp.dto;

import com.aivle.bookapp.entity.ContentSource;
import com.aivle.bookapp.entity.CoverSource;
import com.aivle.bookapp.entity.ReadingStatus;
import jakarta.validation.constraints.*;

/**
 * 도서 등록 요청.
 * id, startedAt, finishedAt, createdAt, updatedAt은 서버가 정하므로 받지 않는다.
 * (프론트가 보내도 무시됨)
 */
public record BookCreateRequest(
        @NotBlank(message = "제목을 입력해 주세요")
        @Size(max = 50, message = "제목은 50자 이하로 입력해 주세요")
        String title,

        @NotBlank(message = "저자를 입력해 주세요")
        @Size(max = 20, message = "저자는 20자 이하로 입력해 주세요")
        String author,

        @NotBlank(message = "내용을 입력해 주세요")
        @Size(max = 2000, message = "내용은 2000자 이하로 입력해 주세요")
        String content,

        ReadingStatus readingStatus,          // null → UNREAD

        @Min(value = 1, message = "평점은 1~5 사이여야 합니다")
        @Max(value = 5, message = "평점은 1~5 사이여야 합니다")
        Integer rating,                       // null → 미평가

        @Size(max = 100, message = "한줄평은 100자 이하로 입력해 주세요")
        String oneLineReview,                 // null → ""

        String coverImageUrl,                 // null → "" (base64라 길이 제한 없음)
        CoverSource coverSource,              // null → NONE
        ContentSource contentSource,          // null → USER

        @Size(max = 13, message = "ISBN은 13자 이하여야 합니다")
        String isbn,                          // null → ""

        @Size(max = 500, message = "출처 URL은 500자 이하여야 합니다")
        String sourceUrl                      // null → ""
) {}