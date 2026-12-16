package com.aivle.bookapp.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

// 독서 상태: JSON·DB 모두 소문자 값(unread / reading / completed)으로 주고받음 (ERD E1)
public enum ReadingStatus {
    UNREAD("unread"),
    READING("reading"),
    COMPLETED("completed");

    private final String value;

    ReadingStatus(String value) {
        this.value = value;
    }

    // Java → JSON: READING → "reading"
    @JsonValue
    public String getValue() {
        return value;
    }

    // JSON → Java: "reading" → READING (허용되지 않은 값이면 예외 → 400)
    @JsonCreator
    public static ReadingStatus from(String value) {
        if (value == null) return null;
        for (ReadingStatus status : values()) {
            if (status.value.equals(value)) return status;
        }
        throw new IllegalArgumentException("허용되지 않은 독서 상태입니다: " + value);
    }

    // Java ↔ DB: DB에도 소문자 문자열로 저장
    @Converter
    public static class JpaConverter implements AttributeConverter<ReadingStatus, String> {
        @Override
        public String convertToDatabaseColumn(ReadingStatus attribute) {
            return attribute == null ? null : attribute.value;
        }

        @Override
        public ReadingStatus convertToEntityAttribute(String dbData) {
            return from(dbData);
        }
    }
}