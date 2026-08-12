package com.nxy.tomato.vo.blog;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TopicVO {
    private Long id;
    private String aihotId;
    private String title;
    private String summary;
    private String source;
    private String sourceUrl;
    private String category;
    private LocalDateTime publishedAt;
    private Integer status;
    private Integer score;
    private String remark;
    private LocalDateTime createdAt;
}
