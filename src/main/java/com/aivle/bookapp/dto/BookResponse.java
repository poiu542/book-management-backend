package com.aivle.bookapp.dto;

import com.aivle.bookapp.entity.Book;
import com.aivle.bookapp.entity.ContentSource;
import com.aivle.bookapp.entity.CoverSource;
import com.aivle.bookapp.entity.ReadingStatus;

import java.time.Instant;

/**
 * 도서 응답. 필드 이름은 db.json / 프론트 JSON과 정확히 같아야 한다.
 */
public record BookResponse(
        Long id,
        String title,
        String author,
        String content,
        ReadingStatus readingStatus,
        Integer rating,
        String oneLineReview,
        String coverImageUrl,
        CoverSource coverSource,
        ContentSource contentSource,
        String isbn,
        String sourceUrl,
        Instant startedAt,
        Instant finishedAt,
        Instant createdAt,
        Instant updatedAt
) {
    public static BookResponse from(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getContent(),
                book.getReadingStatus(),
                book.getRating(),
                book.getOneLineReview(),
                book.getCoverImageUrl(),
                book.getCoverSource(),
                book.getContentSource(),
                book.getIsbn(),
                book.getSourceUrl(),
                book.getStartedAt(),
                book.getFinishedAt(),
                book.getCreatedAt(),
                book.getUpdatedAt()
        );
    }
}