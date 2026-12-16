package com.aivle.bookapp.storage;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.*;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class LocalCoverStorage implements CoverStorage {

    private static final Pattern DATA_URL = Pattern.compile(
            "^data:(image/(?:png|jpeg|jpg|webp|gif));base64,(.+)$", Pattern.DOTALL);

    private static final Map<String, String> EXTENSION = Map.of(
            "image/png", "png",
            "image/jpeg", "jpg",
            "image/jpg", "jpg",
            "image/webp", "webp",
            "image/gif", "gif");

    private static final long MAX_BYTES = 10L * 1024 * 1024;   // 10MB

    private final Path root;
    private final String urlPrefix;

    public LocalCoverStorage(
            @Value("${app.cover.storage-path:./uploads/covers}") String storagePath,
            @Value("${app.cover.url-prefix:/api/covers}") String urlPrefix) {
        this.root = Paths.get(storagePath).toAbsolutePath().normalize();
        this.urlPrefix = urlPrefix;
    }

    @PostConstruct
    void init() {
        try {
            Files.createDirectories(root);
        } catch (IOException e) {
            throw new UncheckedIOException("표지 저장 디렉토리를 만들 수 없습니다: " + root, e);
        }
    }

    @Override
    public boolean isDataUrl(String value) {
        return value != null && value.startsWith("data:");
    }

    @Override
    public String store(String dataUrl) {
        Matcher m = DATA_URL.matcher(dataUrl);
        if (!m.matches()) {
            throw new IllegalArgumentException("지원하지 않는 이미지 형식입니다 (png, jpeg, webp, gif만 허용)");
        }

        byte[] bytes;
        try {
            bytes = Base64.getMimeDecoder().decode(m.group(2));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("손상된 Base64 데이터입니다", e);
        }

        if (bytes.length == 0) {
            throw new IllegalArgumentException("빈 이미지입니다");
        }
        if (bytes.length > MAX_BYTES) {
            throw new IllegalArgumentException("표지 이미지는 10MB 이하여야 합니다");
        }

        String filename = UUID.randomUUID() + "." + EXTENSION.get(m.group(1));
        try {
            Files.write(root.resolve(filename), bytes, StandardOpenOption.CREATE_NEW);
        } catch (IOException e) {
            throw new UncheckedIOException("표지 저장에 실패했습니다", e);
        }
        return urlPrefix + "/" + filename;
    }

    @Override
    public void delete(String url) {
        if (url == null || !url.startsWith(urlPrefix + "/")) return;

        String filename = url.substring(urlPrefix.length() + 1);
        // 경로 탈출 방지: ../ 로 상위 디렉토리에 접근하는 것을 차단
        if (filename.isBlank() || filename.contains("/") || filename.contains("..")) return;

        try {
            Files.deleteIfExists(root.resolve(filename));
        } catch (IOException ignored) {
            // 파일 삭제 실패가 도서 삭제를 막아서는 안 됨
        }
    }
}