package com.aivle.bookapp.dto;

import com.aivle.bookapp.entity.CoverSource;
import com.aivle.bookapp.entity.ReadingStatus;
import jakarta.validation.constraints.*;

/**
 * 도서 부분 수정 요청. null인 필드는 "변경하지 않음".
 * isbn, sourceUrl, contentSource는 받지 않는다.
 * (content가 바뀌면 서버가 contentSource를 user로 바꿈)
 *
 * 알려진 한계(D-12): rating을 null로 지우는 수정은 표현할 수 없음.
 */
public record BookUpdateRequest(
        @Pattern(regexp = "(?s).*\\S.*", message = "제목은 공백일 수 없습니다")
        @Size(max = 50, message = "제목은 50자 이하로 입력해 주세요")
        String title,

        @Pattern(regexp = "(?s).*\\S.*", message = "저자는 공백일 수 없습니다")
        @Size(max = 20, message = "저자는 20자 이하로 입력해 주세요")
        String author,

        @Pattern(regexp = "(?s).*\\S.*", message = "내용은 공백일 수 없습니다")
        @Size(max = 2000, message = "내용은 2000자 이하로 입력해 주세요")
        String content,

        ReadingStatus readingStatus,

        @Min(value = 1, message = "평점은 1~5 사이여야 합니다")
        @Max(value = 5, message = "평점은 1~5 사이여야 합니다")
        Integer rating,

        @Size(max = 100, message = "한줄평은 100자 이하로 입력해 주세요")
        String oneLineReview,

        String coverImageUrl,     // AI 표지 저장(saveCover)
        CoverSource coverSource
) {}