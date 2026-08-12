package com.nxy.tomato.controller.blog;

import com.nxy.tomato.common.Result;
import com.nxy.tomato.service.PromptTemplateService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 写作 Prompt 模板管理
 * 支持热插拔：通过接口查看写作风格模板
 */
@RestController
@RequestMapping("/api/prompt-template")
@RequiredArgsConstructor
public class PromptTemplateController {

    private final PromptTemplateService promptTemplateService;

    /**
     * 获取当前模板
     */
    @GetMapping
    public Result<String> getTemplate() {
        return Result.success(promptTemplateService.getRawTemplate());
    }
}
