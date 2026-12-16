package com.aivle.bookapp.storage;

/**
 * 표지 이미지 저장소.
 * 구현체를 교체하면 로컬 파일시스템 → S3 등으로 전환할 수 있다.
 */
public interface CoverStorage {

    /** 값이 Data URL 형식인지 */
    boolean isDataUrl(String value);

    /** Data URL을 디코딩해 저장하고, 접근 가능한 URL 경로를 반환 */
    String store(String dataUrl);

    /** 저장된 표지 삭제. 외부 URL이거나 형식이 다르면 무시 */
    void delete(String url);
}