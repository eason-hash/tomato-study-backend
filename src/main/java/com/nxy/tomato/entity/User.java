package com.nxy.tomato.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String avatarUrl;
    private String email;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
}
