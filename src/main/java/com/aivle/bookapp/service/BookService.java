package com.aivle.bookapp.service;

import com.aivle.bookapp.dto.BookCreateRequest;
import com.aivle.bookapp.dto.BookUpdateRequest;
import com.aivle.bookapp.dto.BookResponse;
import com.aivle.bookapp.dto.PageResponse;
import com.aivle.bookapp.entity.Book;
import com.aivle.bookapp.entity.ContentSource;
import com.aivle.bookapp.repository.BookRepository;
import com.aivle.bookapp.exception.BookNotFoundException;

import com.aivle.bookapp.storage.CoverStorage;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;
    private final CoverStorage coverStorage;

    // 도서 목록 조회 (페이지 단위, 키워드 검색)
    public PageResponse<BookResponse> getBooks(String keyword, Pageable pageable) {
        Page<Book> page = (keyword == null || keyword.isBlank())
                ? bookRepository.findAll(pageable)
                : bookRepository
                .findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(
                        keyword, keyword, pageable);

        return PageResponse.from(page.map(BookResponse::from));
    }

    // 특정 도서 조회
    public BookResponse getBook(Long id) {
        Book book = findBookById(id);
        return BookResponse.from(book);
    }

    // 도서 등록
    @Transactional
    public BookResponse createBook(BookCreateRequest request) {

        Book book = new Book();

        // 필수 도서 정보
        book.setTitle(request.title().trim());
        book.setAuthor(request.author().trim());
        book.setContent(request.content().trim());

        // 표지 및 외부 도서 정보
        if (request.coverImageUrl() != null) {
            book.setCoverImageUrl(resolveCover(request.coverImageUrl()));
        }

        if (request.coverSource() != null) {
            book.setCoverSource(request.coverSource());
        }

        if (request.contentSource() != null) {
            book.setContentSource(request.contentSource());
        }

        if (request.isbn() != null) {
            book.setIsbn(request.isbn());
        }

        if (request.sourceUrl() != null) {
            book.setSourceUrl(request.sourceUrl());
        }

        // 독서 기록
        book.setRating(request.rating());

        if (request.oneLineReview() != null) {
            book.setOneLineReview(request.oneLineReview().trim());
        }

        // 독서 상태 및 날짜 계산
        if (request.readingStatus() != null) {
            book.changeReadingStatus(request.readingStatus());
        }

        // 도서 저장 및 응답 DTO 변환
        return BookResponse.from(bookRepository.saveAndFlush(book));
    }

    // 도서 부분 수정
    @Transactional
    public BookResponse updateBook(Long id, BookUpdateRequest request) {

        Book book = findBookById(id);

        // 제목 수정
        if (request.title() != null) {
            book.setTitle(request.title().trim());
        }

        // 저자 수정
        if (request.author() != null) {
            book.setAuthor(request.author().trim());
        }

        // 본문 수정 및 출처 변경
        if (request.content() != null) {
            String content = request.content().trim();

            if (!content.equals(book.getContent())) {
                book.setContent(content);
                book.setContentSource(ContentSource.USER);
            }
        }

        // 표지 이미지 수정
        if (request.coverImageUrl() != null) {
            String oldUrl = book.getCoverImageUrl();
            String newUrl = resolveCover(request.coverImageUrl());

            if (!newUrl.equals(oldUrl)) {
                book.setCoverImageUrl(newUrl);
                coverStorage.delete(oldUrl);   // 교체된 이전 표지 정리
            }
        }

        // 표지 출처 수정
        if (request.coverSource() != null) {
            book.setCoverSource(request.coverSource());
        }

        // 별점 수정
        if (request.rating() != null) {
            book.setRating(request.rating());
        }

        // 한줄평 수정
        if (request.oneLineReview() != null) {
            book.setOneLineReview(request.oneLineReview().trim());
        }

        // 독서 상태가 실제로 변경된 경우 날짜 계산
        if (request.readingStatus() != null
                && request.readingStatus() != book.getReadingStatus()) {
            book.changeReadingStatus(request.readingStatus());
        }

        // 수정된 도서 반환
        return BookResponse.from(bookRepository.saveAndFlush(book));
    }

    // 도서 삭제
    @Transactional
    public void deleteBook(Long id) {
        Book book = findBookById(id);
        String coverUrl = book.getCoverImageUrl();

        bookRepository.delete(book);
        coverStorage.delete(coverUrl);
    }

    // 공통 도서 조회 및 예외 처리
    private Book findBookById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
    }

    /**
     * Data URL이면 파일로 저장하고 경로를 반환한다.
     * 이미 경로/URL 형태면 그대로 통과시킨다.
     */
    private String resolveCover(String incoming) {
        if (incoming == null || incoming.isBlank()) {
            return "";
        }
        return coverStorage.isDataUrl(incoming)
                ? coverStorage.store(incoming)
                : incoming;
    }
}