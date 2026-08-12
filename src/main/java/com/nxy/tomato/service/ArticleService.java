package com.nxy.tomato.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.nxy.tomato.dto.blog.ArticleCreateDTO;
import com.nxy.tomato.dto.blog.ArticleQueryDTO;
import com.nxy.tomato.entity.Article;
import com.nxy.tomato.vo.blog.ArticleDetailVO;
import com.nxy.tomato.vo.blog.ArticleVO;

public interface ArticleService {

    /**
     * 创建文章（Agent 调用）
     */
    Article createArticle(ArticleCreateDTO dto);

    /**
     * 获取待审核文章
     */
    java.util.List<ArticleVO> getPendingArticles();

    /**
     * 审核文章
     */
    void reviewArticle(Long articleId, boolean approved);

    /**
     * 获取文章详情（含素材）
     */
    ArticleDetailVO getDetail(Long articleId);

    /**
     * 分页查询
     */
    IPage<ArticleVO> page(ArticleQueryDTO query);

    /**
     * 导出文章（Markdown 格式）
     */
    String exportMarkdown(Long articleId);

    /**
     * 生成文章 prompt（供 Agent 使用）
     */
    String generatePrompt(Long topicId);
}
