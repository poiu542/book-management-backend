package com.aivle.bookapp.client;

import com.aivle.bookapp.exception.BusinessException;
import com.aivle.bookapp.exception.ErrorCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/**
 * 카카오 도서 검색 API 호출.
 * 키, 주소, 인증 헤더 같은 카카오 사정은 이 클래스 안에만 둔다.
 */
@Slf4j
@Component
public class KakaoBookClient {

    private final RestClient restClient;
    private final boolean hasKey;

    public KakaoBookClient(@Value("${kakao.rest-key}") String restKey) {
        this.hasKey = restKey != null && !restKey.isBlank();
        this.restClient = RestClient.builder()
                .baseUrl("https://dapi.kakao.com")
                .defaultHeader("Authorization", "KakaoAK " + restKey)
                .build();
    }

    /** 카카오 응답 JSON을 그대로 반환 (명세 B-07: passthrough) */
    public String search(String query, String target, int size) {
        if (!hasKey) {
            log.error("KAKAO_REST_KEY 환경변수가 설정되지 않았습니다.");
            throw new BusinessException(ErrorCode.EXTERNAL_API_ERROR);
        }

        try {
            return restClient.get()
                    .uri(uri -> uri.path("/v3/search/book")
                            .queryParam("query", query)
                            .queryParam("target", target)
                            .queryParam("size", size)
                            .build())
                    .retrieve()
                    .body(String.class);
        } catch (RestClientResponseException e) {
            // 카카오가 4xx/5xx로 응답 (키 오류 401 등)
            // 에러 본문에는 요청한 키가 포함될 수 있어 상태 코드만 기록
            log.error("카카오 API 오류: status={}", e.getStatusCode());
            throw new BusinessException(ErrorCode.EXTERNAL_API_ERROR);
        } catch (RestClientException e) {
            // 네트워크 문제 등으로 응답 자체를 못 받음
            log.error("카카오 API 호출 실패", e);
            throw new BusinessException(ErrorCode.EXTERNAL_API_ERROR);
        }
    }
}