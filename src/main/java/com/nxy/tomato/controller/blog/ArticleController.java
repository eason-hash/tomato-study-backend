package com.nxy.tomato.controller.blog;

import com.nxy.tomato.common.Result;
import com.nxy.tomato.dto.blog.ArticleCreateDTO;
import com.nxy.tomato.dto.blog.ArticleQueryDTO;
import com.nxy.tomato.entity.Article;
import com.nxy.tomato.service.ArticleService;
import com.nxy.tomato.vo.blog.ArticleDetailVO;
import com.nxy.tomato.vo.blog.ArticleVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;

    @GetMapping
    public Result<?> list(@Valid ArticleQueryDTO query) {
        return Result.success(articleService.page(query));
    }

    @GetMapping("/pending")
    public Result<List<ArticleVO>> pending() {
        return Result.success(articleService.getPendingArticles());
    }

    @GetMapping("/{id}")
    public Result<ArticleDetailVO> detail(@PathVariable Long id) {
        return Result.success(articleService.getDetail(id));
    }

    @PostMapping
    public Result<Article> create(@RequestBody ArticleCreateDTO dto) {
        return Result.success(articleService.createArticle(dto));
    }

    @PutMapping("/{id}/review")
    public Result<Void> review(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        articleService.reviewArticle(id, body.getOrDefault("approved", false));
        return Result.success(null);
    }

    @GetMapping("/{id}/export")
    public Result<String> export(@PathVariable Long id) {
        return Result.success(articleService.exportMarkdown(id));
    }

    @GetMapping("/prompt/{topicId}")
    public Result<String> generatePrompt(@PathVariable Long topicId) {
        return Result.success(articleService.generatePrompt(topicId));
    }
}
