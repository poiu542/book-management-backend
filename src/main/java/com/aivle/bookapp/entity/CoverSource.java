package com.aivle.bookapp.entity;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

// 표지 출처: none(없음) / external(카카오 검색) / ai(AI 생성)
public enum CoverSource {
    NONE("none"),
    EXTERNAL("external"),
    AI("ai");

    private final String value;

    CoverSource(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static CoverSource from(String value) {
        if (value == null) return null;
        for (CoverSource source : values()) {
            if (source.value.equals(value)) return source;
        }
        throw new IllegalArgumentException("허용되지 않은 표지 출처입니다: " + value);
    }

    @Converter
    public static class JpaConverter implements AttributeConverter<CoverSource, String> {
        @Override
        public String convertToDatabaseColumn(CoverSource attribute) {
            return attribute == null ? null : attribute.value;
        }

        @Override
        public CoverSource convertToEntityAttribute(String dbData) {
            return from(dbData);
        }
    }
}