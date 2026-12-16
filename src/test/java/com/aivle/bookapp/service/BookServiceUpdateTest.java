package com.aivle.bookapp.service;

import com.aivle.bookapp.dto.BookResponse;
import com.aivle.bookapp.dto.BookUpdateRequest;
import com.aivle.bookapp.entity.*;
import com.aivle.bookapp.exception.BusinessException;
import com.aivle.bookapp.exception.ErrorCode;
import com.aivle.bookapp.repository.BookRepository;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import java.nio.file.Path;

import java.time.Instant;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional   // 테스트 후 롤백 → data/ DB에 남지 않음
class BookServiceUpdateTest {

    @Autowired BookService bookService;
    @Autowired BookRepository bookRepository;
    @Value("${app.cover.storage-path}") String storagePath;

    // ===== 준비 도우미 =====
    private Book saveBook(ReadingStatus status, ContentSource contentSource) {
        Book book = new Book();
        book.setTitle("원래 제목");
        book.setAuthor("저자");
        book.setContent("원래 내용");
        book.setContentSource(contentSource);
        book.changeReadingStatus(status);       // 날짜 규칙을 거쳐 초기 상태 만들기
        return bookRepository.saveAndFlush(book);
    }

    // 필요한 필드만 넣고 나머지는 null(= 변경 안 함)
    private BookUpdateRequest statusOnly(ReadingStatus status) {
        return new BookUpdateRequest(null, null, null, status, null, null, null, null);
    }

    // ===== 1~5. 날짜 규칙 =====
    @Test
    void 읽기_시작하면_시작일만_기록된다() {
        Book book = saveBook(ReadingStatus.UNREAD, ContentSource.USER);

        BookResponse res = bookService.updateBook(book.getId(), statusOnly(ReadingStatus.READING));

        assertThat(res.startedAt()).isNotNull();
        assertThat(res.finishedAt()).isNull();
    }

    @Test
    void 완독하면_시작일은_유지되고_완료일이_기록된다() {
        Book book = saveBook(ReadingStatus.READING, ContentSource.USER);
        Instant startedAt = book.getStartedAt();

        BookResponse res = bookService.updateBook(book.getId(), statusOnly(ReadingStatus.COMPLETED));

        assertThat(res.startedAt()).isEqualTo(startedAt);
        assertThat(res.finishedAt()).isNotNull();
    }

    @Test
    void 바로_완독하면_시작일과_완료일이_모두_기록된다() {
        Book book = saveBook(ReadingStatus.UNREAD, ContentSource.USER);

        BookResponse res = bookService.updateBook(book.getId(), statusOnly(ReadingStatus.COMPLETED));

        assertThat(res.startedAt()).isNotNull();
        assertThat(res.finishedAt()).isNotNull();
    }

    @Test
    void 읽기_전으로_되돌리면_날짜가_모두_지워진다() {
        Book book = saveBook(ReadingStatus.COMPLETED, ContentSource.USER);

        BookResponse res = bookService.updateBook(book.getId(), statusOnly(ReadingStatus.UNREAD));

        assertThat(res.startedAt()).isNull();
        assertThat(res.finishedAt()).isNull();
    }

    @Test
    void 완독한_책의_평점만_바꾸면_완료일은_그대로다() {
        Book book = saveBook(ReadingStatus.COMPLETED, ContentSource.USER);
        Instant finishedAt = book.getFinishedAt();

        BookUpdateRequest req = new BookUpdateRequest(null, null, null, null, 5, null, null, null);
        BookResponse res = bookService.updateBook(book.getId(), req);

        assertThat(res.rating()).isEqualTo(5);
        assertThat(res.finishedAt()).isEqualTo(finishedAt);
    }

    // ===== 6~7. contentSource =====
    @Test
    void 같은_내용을_보내면_출처는_외부로_유지된다() {
        Book book = saveBook(ReadingStatus.UNREAD, ContentSource.EXTERNAL);

        BookUpdateRequest req = new BookUpdateRequest(null, null, "원래 내용", null, null, null, null, null);
        BookResponse res = bookService.updateBook(book.getId(), req);

        assertThat(res.contentSource()).isEqualTo(ContentSource.EXTERNAL);
    }

    @Test
    void 내용을_수정하면_출처가_사용자로_바뀐다() {
        Book book = saveBook(ReadingStatus.UNREAD, ContentSource.EXTERNAL);

        BookUpdateRequest req = new BookUpdateRequest(null, null, "고친 내용", null, null, null, null, null);
        BookResponse res = bookService.updateBook(book.getId(), req);

        assertThat(res.content()).isEqualTo("고친 내용");
        assertThat(res.contentSource()).isEqualTo(ContentSource.USER);
    }

    // ===== 8~9. 부분 수정 =====
    @Test
    void 제목만_보내면_제목만_바뀌고_공백은_제거된다() {
        Book book = saveBook(ReadingStatus.UNREAD, ContentSource.USER);

        BookUpdateRequest req = new BookUpdateRequest("  새 제목  ", null, null, null, null, null, null, null);
        BookResponse res = bookService.updateBook(book.getId(), req);

        assertThat(res.title()).isEqualTo("새 제목");
        assertThat(res.author()).isEqualTo("저자");
        assertThat(res.content()).isEqualTo("원래 내용");
        assertThat(res.readingStatus()).isEqualTo(ReadingStatus.UNREAD);
    }

    // ===== 10. Auditing =====
    @Test
    void 수정하면_updatedAt만_갱신된다() throws InterruptedException {
        Book book = saveBook(ReadingStatus.UNREAD, ContentSource.USER);
        Instant createdAt = book.getCreatedAt();
        Instant updatedAt = book.getUpdatedAt();
        Thread.sleep(10);

        BookUpdateRequest req = new BookUpdateRequest("새 제목", null, null, null, null, null, null, null);
        BookResponse res = bookService.updateBook(book.getId(), req);

        assertThat(res.createdAt()).isEqualTo(createdAt);
        assertThat(res.updatedAt()).isAfter(updatedAt);
    }

    // ===== 11. 없는 id =====
    @Disabled("H2 파일 DB AssertionError(shrinkStoreIfPossible) - 테스트용 메모리 DB 설정 후 해제 예정")
    @Test
    void 없는_도서를_수정하면_예외가_발생한다() {
        assertThatThrownBy(() -> bookService.updateBook(999999L, statusOnly(ReadingStatus.READING)))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.BOOK_NOT_FOUND);
    }

    // ===== 12. AI 표지 저장 =====
    @Test
    void AI_표지를_저장하면_파일로_저장되고_경로가_반환된다() {
        Book book = saveBook(ReadingStatus.UNREAD, ContentSource.USER);

        BookUpdateRequest req = new BookUpdateRequest(null, null, null, null, null, null,
                "data:image/png;base64,AAAA", CoverSource.AI);
        BookResponse res = bookService.updateBook(book.getId(), req);

        // Data URL이 그대로 저장되지 않고, 파일 경로로 치환된다
        assertThat(res.coverImageUrl())
                .startsWith("/api/covers/")
                .endsWith(".png");
        assertThat(res.coverSource()).isEqualTo(CoverSource.AI);

        // 실제로 파일이 생성됐는지 확인
        String filename = res.coverImageUrl().substring("/api/covers/".length());
        assertThat(Path.of(storagePath, filename)).exists();
    }

    // ===== 13. 허용하지 않는 형식 =====
    @Test
    void 이미지가_아닌_DataURL은_거부된다() {
        Book book = saveBook(ReadingStatus.UNREAD, ContentSource.USER);

        BookUpdateRequest req = new BookUpdateRequest(null, null, null, null, null, null,
                "data:text/html;base64,PHNjcmlwdD4=", CoverSource.AI);

        assertThatThrownBy(() -> bookService.updateBook(book.getId(), req))
                .isInstanceOf(IllegalArgumentException.class);
    }
}