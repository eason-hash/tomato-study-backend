package com.nxy.tomato.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("material")
public class Material {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联选题ID */
    private Long topicId;

    /** 素材标题 */
    private String title;

    /** 素材内容 */
    private String content;

    /** 素材URL */
    private String url;

    /** 来源 */
    private String source;

    /** 类型: 0=原文摘要 1=背景知识 2=相关案例 3=数据 */
    private Integer materialType;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
}
