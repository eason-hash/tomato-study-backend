package com.nxy.tomato.client;

import com.nxy.tomato.dto.blog.AihotResponse;
import com.nxy.tomato.dto.blog.AihotResponse.AihotItem;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Collections;
import java.util.List;

@Slf4j
@Component
public class AihotClient {

    private final RestTemplate restTemplate;

    @Value("${blog.aihot.base-url:https://aihot.virxact.com}")
    private String baseUrl;

    @Value("${blog.aihot.ua:Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36}")
    private String userAgent;

    public AihotClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public List<AihotItem> fetchSelected(int hoursAgo, int take) {
        String since = Instant.now().minus(hoursAgo, ChronoUnit.HOURS).toString();
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl)
                .path("/api/public/items")
                .queryParam("mode", "selected")
                .queryParam("since", since)
                .queryParam("take", take)
                .toUriString();
        return doFetch(url);
    }

    public List<AihotItem> fetchByCategory(String category, int take) {
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl)
                .path("/api/public/items")
                .queryParam("mode", "selected")
                .queryParam("category", category)
                .queryParam("take", take)
                .toUriString();
        return doFetch(url);
    }

    public List<AihotItem> search(String keyword, int take) {
        String url = UriComponentsBuilder.fromHttpUrl(baseUrl)
                .path("/api/public/items")
                .queryParam("mode", "selected")
                .queryParam("q", keyword)
                .queryParam("take", take)
                .toUriString();
        return doFetch(url);
    }

    public String fetchDaily() {
        String url = baseUrl + "/api/public/daily";
        try {
            return restTemplate.getForObject(url, String.class);
        } catch (RestClientException e) {
            log.error("获取日报失败: {}", e.getMessage());
            return null;
        }
    }

    private List<AihotItem> doFetch(String url) {
        try {
            log.info("调用 aihot API: {}", url);

            org.springframework.http.HttpHeaders headers = new org.springframework.http.HttpHeaders();
            headers.set(HttpHeaders.USER_AGENT, userAgent);
            org.springframework.http.HttpEntity<?> entity = new org.springframework.http.HttpEntity<>(headers);

            AihotResponse response = restTemplate.exchange(
                    url,
                    org.springframework.http.HttpMethod.GET,
                    entity,
                    AihotResponse.class
            ).getBody();

            if (response == null) {
                log.warn("aihot 返回为空");
                return Collections.emptyList();
            }
            if (response.getError() != null) {
                log.warn("aihot 返回错误: {}", response.getError());
                return Collections.emptyList();
            }
            List<AihotItem> items = response.getItems();
            log.info("aihot 返回 {} 条数据", items != null ? items.size() : 0);
            return items != null ? items : Collections.emptyList();
        } catch (RestClientException e) {
            log.error("调用 aihot API 失败: {}", e.getMessage());
            return Collections.emptyList();
        }
    }
}
