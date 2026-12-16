package com.aivle.bookapp.controller;

import com.aivle.bookapp.dto.BookCreateRequest;
import com.aivle.bookapp.dto.BookResponse;
import com.aivle.bookapp.dto.BookUpdateRequest;
import com.aivle.bookapp.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
//import java.util.Map;

@RestController
@RequiredArgsConstructor
public class BookController {
    private final BookService bookService;
    
    //서적 목록 전체 조회
    @GetMapping("/api/books")
    public List<BookResponse> getBooks(){
        return bookService.getBooks();
    }

    //서적 상세 조회
    @GetMapping("/api/books/{id}")
    public BookResponse getBook(@PathVariable Long id){
        return bookService.getBook(id);
    }

    //book title을 통한 검색 API 추가할 필요성 있나?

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

    //AI 표지 생성
    /* //일단 주석처리
    @PostMapping("/api/covers")
    public Map<String, String> generateBookCover(
            @RequestBody Map<String, Object> request
    ) {
        String prompt = (String) request.get("prompt");
        String quality = (String) request.getOrDefault("quality", "medium");

        //이게 북서비스가 맞나...
        String imageUrl = bookService.generateCover(prompt, quality);

        return Map.of("imageUrl", imageUrl);
    }*/
    
}
