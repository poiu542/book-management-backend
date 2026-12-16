package com.aivle.bookapp.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

// 내용 출처: user(직접 입력) / external(카카오 검색)
public enum ContentSource {
    USER("user"),
    EXTERNAL("external");

    private final String value;

    ContentSource(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static ContentSource from(String value) {
        if (value == null) return null;
        for (ContentSource source : values()) {
            if (source.value.equals(value)) return source;
        }
        throw new IllegalArgumentException("허용되지 않은 내용 출처입니다: " + value);
    }

    @Converter
    public static class JpaConverter implements AttributeConverter<ContentSource, String> {
        @Override
        public String convertToDatabaseColumn(ContentSource attribute) {
            return attribute == null ? null : attribute.value;
        }

        @Override
        public ContentSource convertToEntityAttribute(String dbData) {
            return from(dbData);
        }
    }
}