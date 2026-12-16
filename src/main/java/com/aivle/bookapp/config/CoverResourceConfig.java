package com.aivle.bookapp.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.CacheControl;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;

@Configuration
public class CoverResourceConfig implements WebMvcConfigurer {

    private final Path root;
    private final String urlPrefix;

    public CoverResourceConfig(
            @Value("${app.cover.storage-path:./uploads/covers}") String storagePath,
            @Value("${app.cover.url-prefix:/api/covers}") String urlPrefix) {
        this.root = Paths.get(storagePath).toAbsolutePath().normalize();
        this.urlPrefix = urlPrefix;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler(urlPrefix + "/**")
                .addResourceLocations(root.toUri().toString())
                // 파일명이 UUID라 내용이 바뀌면 이름도 바뀜 → 영구 캐시 안전
                .setCacheControl(CacheControl.maxAge(Duration.ofDays(365)).cachePublic());
    }
}