package com.nxy.tomato.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("article")
public class Article {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联选题ID */
    private Long topicId;

    /** 文章标题 */
    private String title;

    /** 文章内容(Markdown) */
    private String content;

    /** HTML版本(用于展示) */
    private String contentHtml;

    /** 字数 */
    private Integer wordCount;

    /** 状态: 0=草稿 1=待审核 2=已审核 3=已发布 */
    private Integer status;

    /** 质量评分 */
    private Integer qualityScore;

    /** 写作风格版本 */
    private String styleVersion;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
