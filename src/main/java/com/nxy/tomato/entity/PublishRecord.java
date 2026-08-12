package com.nxy.tomato.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("publish_record")
public class PublishRecord {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联文章ID */
    private Long articleId;

    /** 发布平台 */
    private String platform;

    /** 平台文章ID */
    private String platformArticleId;

    /** 平台文章URL */
    private String platformUrl;

    /** 状态: 0=待发布 1=发布中 2=已发布 3=发布失败 */
    private Integer status;

    /** 发布时间 */
    private LocalDateTime publishedAt;

    /** 失败原因 */
    private String errorMsg;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
