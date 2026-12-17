package com.aivle.bookapp.controller;

import com.aivle.bookapp.dto.BookCreateRequest;
import com.aivle.bookapp.dto.BookResponse;
import com.aivle.bookapp.dto.BookUpdateRequest;
import com.aivle.bookapp.dto.PageResponse;
import com.aivle.bookapp.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;


@RestController
@RequiredArgsConstructor
public class BookController {
    private final BookService bookService;

    //서적 목록 전체 조회
    @GetMapping("/api/books")
    public PageResponse<BookResponse> getBooks(
            @RequestParam(required = false) String keyword,
            @PageableDefault(size = 6, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return bookService.getBooks(keyword, pageable);
    }
    //서적 상세 조회
    @GetMapping("/api/books/{id}")
    public BookResponse getBook(@PathVariable Long id){
        return bookService.getBook(id);
    }

    //서적 신규 등록
    @PostMapping("/api/books")
    public ResponseEntity<BookResponse> createBook(
            @Valid @RequestBody BookCreateRequest request
    ) {
        BookResponse saved = bookService.createBook(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    //서적 수정
    @PatchMapping("/api/books/{id}")
    public BookResponse updateBook(
            @PathVariable Long id,
            @Valid @RequestBody BookUpdateRequest request
    ) {
        return bookService.updateBook(id, request);
    }
    
    //서적 삭제
    @DeleteMapping("/api/books/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id){
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }
}
