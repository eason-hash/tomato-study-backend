package com.nxy.tomato.vo.blog;

import com.nxy.tomato.entity.Material;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
public class ArticleDetailVO {
    private Long id;
    private Long topicId;
    private String topicTitle;
    private String title;
    private String content;
    private String contentHtml;
    private Integer wordCount;
    private Integer status;
    private Integer qualityScore;
    private String styleVersion;
    private LocalDateTime createdAt;
    private List<Material> materials;
}
