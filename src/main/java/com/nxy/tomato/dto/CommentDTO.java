package com.nxy.tomato.dto;

import lombok.Data;

/**
 * 新增评论请求体
 */
@Data
public class CommentDTO {
    private Long taskId;
    private String content;
}
