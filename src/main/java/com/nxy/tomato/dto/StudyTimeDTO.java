package com.nxy.tomato.dto;

import lombok.Data;

/**
 * 保存计时请求体
 */
@Data
public class StudyTimeDTO {
    private Long taskId;
    private Integer seconds;
}
