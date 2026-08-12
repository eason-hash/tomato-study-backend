package com.nxy.tomato.dto.blog;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class AihotResponse {
    private String error;
    private List<AihotItem> items;
    private Boolean hasNext;
    private String cursor;

    @Data
    public static class AihotItem {
        private String id;
        private String title;
        private String titleEn;
        private String summary;
        private String url;
        private String sourceUrl;
        private String source;
        private String category;
        private LocalDateTime publishedAt;
        private Boolean aiSelected;
    }
}
