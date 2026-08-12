package com.nxy.tomato.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.time.LocalDate;

@Data
public class TaskDTO {
    private Long pageId;
    private Long parentId;

    @Size(max = 200, message = "标题不能超过200字符")
    private String title;

    private String description;
    private Boolean completed;
    private LocalDate dueDate;

    @Min(0)
    @Max(3)
    private Integer priority;
}
