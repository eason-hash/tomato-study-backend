package com.nxy.tomato.dto.blog;

import lombok.Data;

@Data
public class ArticleCreateDTO {
    private Long topicId;
    private String title;
    private String content;
    private String contentHtml;
    private Integer wordCount;
    private Integer qualityScore;
    private String styleVersion;
}
