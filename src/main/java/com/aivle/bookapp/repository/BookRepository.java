package com.aivle.bookapp.repository;

import com.aivle.bookapp.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    // 목록 조회: 최신 등록순 (API 명세 B-01)
    List<Book> findAllByOrderByCreatedAtDesc();
}