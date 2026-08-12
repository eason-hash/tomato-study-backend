package com.nxy.tomato.vo.blog;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ArticleVO {
    private Long id;
    private Long topicId;
    private String topicTitle;
    private String title;
    private Integer wordCount;
    private Integer status;
    private Integer qualityScore;
    private String styleVersion;
    private LocalDateTime createdAt;
}
