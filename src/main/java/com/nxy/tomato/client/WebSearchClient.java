package com.nxy.tomato.client;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class WebSearchClient {

    private static final String UA = "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36";
    private static final String DUCKDUCKGO_URL = "https://api.duckduckgo.com/";

    public static class SearchResult {
        private String title;
        private String url;
        private String snippet;

        public SearchResult(String title, String url, String snippet) {
            this.title = title;
            this.url = url;
            this.snippet = snippet;
        }

        public String getTitle() { return title; }
        public String getUrl() { return url; }
        public String getSnippet() { return snippet; }
    }

    public List<SearchResult> search(String query, int maxResults) {
        try {
            Map<String, Object> params = new HashMap<>();
            params.put("q", query);
            params.put("format", "json");
            params.put("no_html", "1");
            params.put("skip_disambig", "1");

            String response = HttpUtil.createGet(DUCKDUCKGO_URL)
                    .header("User-Agent", UA)
                    .form(params)
                    .timeout(10000)
                    .execute()
                    .body();

            return parseResults(response, maxResults);
        } catch (Exception e) {
            log.error("搜索失败 [{}]: {}", query, e.getMessage());
            return new ArrayList<>();
        }
    }

    private List<SearchResult> parseResults(String response, int maxResults) {
        List<SearchResult> results = new ArrayList<>();
        try {
            JSONObject json = JSONUtil.parseObj(response);

            String abstractText = json.getStr("AbstractText");
            String abstractUrl = json.getStr("AbstractURL");
            if (abstractText != null && !abstractText.isEmpty()) {
                results.add(new SearchResult(json.getStr("Heading", "摘要"), abstractUrl, abstractText));
            }

            JSONArray relatedTopics = json.getJSONArray("RelatedTopics");
            if (relatedTopics != null) {
                for (int i = 0; i < relatedTopics.size() && results.size() < maxResults; i++) {
                    JSONObject topic = relatedTopics.getJSONObject(i);
                    if (topic.containsKey("Topics")) {
                        JSONArray innerTopics = topic.getJSONArray("Topics");
                        if (innerTopics != null) {
                            for (int j = 0; j < innerTopics.size() && results.size() < maxResults; j++) {
                                JSONObject inner = innerTopics.getJSONObject(j);
                                String text = inner.getStr("Text");
                                String url = inner.getStr("FirstURL");
                                if (text != null && !text.isEmpty()) {
                                    results.add(new SearchResult(
                                            text.length() > 100 ? text.substring(0, 100) + "..." : text, url, text));
                                }
                            }
                        }
                    } else {
                        String text = topic.getStr("Text");
                        String url = topic.getStr("FirstURL");
                        if (text != null && !text.isEmpty()) {
                            results.add(new SearchResult(
                                    text.length() > 100 ? text.substring(0, 100) + "..." : text, url, text));
                        }
                    }
                }
            }
        } catch (Exception e) {
            log.error("解析搜索结果失败: {}", e.getMessage());
        }
        return results;
    }
}
