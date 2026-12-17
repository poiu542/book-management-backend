package com.aivle.bookapp;

import com.aivle.bookapp.entity.Book;
import com.aivle.bookapp.entity.ReadingStatus;
import com.aivle.bookapp.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional   // 테스트가 끝나면 넣은 데이터를 자동으로 지움 (DB에 안 남음)
class BookRepositoryTest {

    @Autowired
    BookRepository bookRepository;

    // 테스트용 도서 만들기
    private Book newBook(String title) {
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor("홍길동");
        book.setContent("테스트 내용");
        return book;
    }

    @Test
    void 저장_Create() {
        Book saved = bookRepository.saveAndFlush(newBook("저장 테스트"));

        assertNotNull(saved.getId());                               // id 자동 부여
        assertNotNull(saved.getCreatedAt());                        // 등록일 자동 기록
        assertNotNull(saved.getUpdatedAt());                        // 수정일 자동 기록
        assertEquals("", saved.getCoverImageUrl());                 // 기본값
        assertEquals("none", saved.getCoverSource().getValue());
        assertEquals("user", saved.getContentSource().getValue());
        assertEquals("unread", saved.getReadingStatus().getValue());
    }

    @Test
    void 상세조회_Read() {
        Book saved = bookRepository.saveAndFlush(newBook("상세 테스트"));

        Optional<Book> found = bookRepository.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("상세 테스트", found.get().getTitle());
    }

    @Test
    void 목록조회_최신순() throws InterruptedException {
        bookRepository.saveAndFlush(newBook("먼저 등록"));
        Thread.sleep(10);   // 등록 시각이 겹치지 않게 잠깐 대기
        bookRepository.saveAndFlush(newBook("나중 등록"));

        Page<Book> page = bookRepository.findAll(
                PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "createdAt")));
        List<Book> books = page.getContent();

        assertEquals("나중 등록", books.get(0).getTitle());       // 최신이 맨 앞
        assertEquals("먼저 등록", books.get(1).getTitle());
        assertEquals(2, page.getTotalElements());                 // 전체 건수도 함께 반환
    }

    @Test
    void 수정_Update() {
        Book saved = bookRepository.saveAndFlush(newBook("수정 전"));

        saved.setTitle("수정 후");
        saved.changeReadingStatus(ReadingStatus.COMPLETED);
        bookRepository.saveAndFlush(saved);

        Book found = bookRepository.findById(saved.getId()).orElseThrow();
        assertEquals("수정 후", found.getTitle());
        assertEquals("completed", found.getReadingStatus().getValue());
        assertNotNull(found.getStartedAt());                        // 완독 → 시작일 기록
        assertNotNull(found.getFinishedAt());                       // 완독 → 완독일 기록
    }

    @Test
    void 삭제_Delete() {
        Book saved = bookRepository.saveAndFlush(newBook("삭제 테스트"));

        bookRepository.deleteById(saved.getId());
        bookRepository.flush();

        assertFalse(bookRepository.findById(saved.getId()).isPresent());
    }
}