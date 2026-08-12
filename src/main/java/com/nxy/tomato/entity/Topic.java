package com.nxy.tomato.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("topic")
public class Topic {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** aihot 原始ID（去重用） */
    private String aihotId;

    /** 热点标题 */
    private String title;

    /** 英文标题 */
    private String titleEn;

    /** 热点摘要 */
    private String summary;

    /** 来源 */
    private String source;

    /** 原文URL */
    private String sourceUrl;

    /** 分类 */
    private String category;

    /** 原始发布时间 */
    private LocalDateTime publishedAt;

    /** 状态: 0=待处理 1=已采集素材 2=已生成文章 3=已发布 4=已弃用 */
    private Integer status;

    /** 选题评分 */
    private Integer score;

    /** 备注 */
    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
