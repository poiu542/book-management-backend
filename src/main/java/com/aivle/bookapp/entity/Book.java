package com.aivle.bookapp.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

@Entity
@Table(name = "books")
@EntityListeners(AuditingEntityListener.class) // createdAt·updatedAt 자동 기록 (메인 클래스 @EnableJpaAuditing 필요)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "제목을 입력하세요")
    @Size(max = 50, message = "제목은 50자 이하로 입력하세요")
    @Column(nullable = false, length = 50)
    private String title;

    @NotBlank(message = "저자를 입력하세요")
    @Size(max = 20, message = "저자는 20자 이하로 입력하세요")
    @Column(nullable = false, length = 20)
    private String author;

    @NotBlank(message = "내용을 입력하세요")
    @Size(max = 2000, message = "내용은 2000자 이하로 입력하세요")
    @Column(nullable = false, length = 2000)
    private String content;

    // 표지 이미지 경로. 과거에는 Base64 Data URL을 그대로 저장해 MEDIUMTEXT가 필요했으나,
    // 파일 저장 방식으로 바꾸면서 "/api/covers/{uuid}.png" 형태의 짧은 경로만 보관한다.
    @Column(nullable = false, length = 500)
    private String coverImageUrl = "";

    @Convert(converter = CoverSource.JpaConverter.class)
    @Column(nullable = false, length = 10)
    private CoverSource coverSource = CoverSource.NONE;

    @Convert(converter = ContentSource.JpaConverter.class)
    @Column(nullable = false, length = 10)
    private ContentSource contentSource = ContentSource.USER;

    @Size(max = 13, message = "ISBN은 13자 이하입니다")
    @Column(nullable = false, length = 13)
    private String isbn = "";

    @Size(max = 500, message = "출처 링크는 500자 이하입니다")
    @Column(nullable = false, length = 500)
    private String sourceUrl = "";

    @Convert(converter = ReadingStatus.JpaConverter.class)
    @Column(nullable = false, length = 10)
    private ReadingStatus readingStatus = ReadingStatus.UNREAD;

    @Min(value = 1, message = "평점은 1~5점입니다")
    @Max(value = 5, message = "평점은 1~5점입니다")
    private Integer rating; // null = 미평가

    @Size(max = 100, message = "한 줄 평은 100자 이하로 입력하세요")
    @Column(nullable = false, length = 100)
    private String oneLineReview = "";

    private Instant startedAt;   // 서버 계산 (changeReadingStatus)
    private Instant finishedAt;  // 서버 계산 (changeReadingStatus)

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(nullable = false)
    private Instant updatedAt;

    /**
     * 독서 상태 변경 + 시작일·완독일 계산 (ERD 3절 규칙)
     * Service에서 상태가 "바뀔 때만" 호출할 것
     */
    public void changeReadingStatus(ReadingStatus newStatus) {
        Instant now = Instant.now();
        this.readingStatus = newStatus;

        switch (newStatus) {
            case UNREAD -> {
                this.startedAt = null;
                this.finishedAt = null;
            }
            case READING -> {
                if (this.startedAt == null) this.startedAt = now;
                this.finishedAt = null;
            }
            case COMPLETED -> {
                if (this.startedAt == null) this.startedAt = now;
                this.finishedAt = now;
            }
        }
    }
}