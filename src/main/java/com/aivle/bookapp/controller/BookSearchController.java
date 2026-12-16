package com.aivle.bookapp.controller;

import com.aivle.bookapp.client.KakaoBookClient;
import com.aivle.bookapp.exception.BusinessException;
import com.aivle.bookapp.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/book-search")
@RequiredArgsConstructor
public class BookSearchController {

    private final KakaoBookClient kakaoBookClient;

    /** 카카오 도서 검색 중계 (B-07) */
    @GetMapping
    public ResponseEntity<String> search(
            @RequestParam String query,
            @RequestParam(defaultValue = "title") String target,
            @RequestParam(defaultValue = "5") int size) {

        if (query.isBlank()) {
            throw new BusinessException(ErrorCode.INVALID_REQUEST);
        }

        String body = kakaoBookClient.search(query.trim(), target, size);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(body);
    }
}