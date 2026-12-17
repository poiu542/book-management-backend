package com.aivle.bookapp.dto;

import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 페이지 응답.
 * Spring의 Page를 그대로 직렬화하면 내부 구조(pageable, sort 등)가 노출되고
 * 버전에 따라 JSON 형태가 달라질 수 있어, 필요한 필드만 담은 DTO로 감싼다.
 */
public record PageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }
}