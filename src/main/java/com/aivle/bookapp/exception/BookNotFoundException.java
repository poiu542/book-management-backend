package com.aivle.bookapp.exception;

public class BookNotFoundException extends RuntimeException {

    public BookNotFoundException(Long id) {
        super("존재하지 않는 도서입니다. ID: " + id);
    }
}
