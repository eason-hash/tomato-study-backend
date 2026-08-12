package com.nxy.tomato.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nxy.tomato.common.BlogConstants;
import com.nxy.tomato.common.PageUtils;
import com.nxy.tomato.dto.blog.ArticleCreateDTO;
import com.nxy.tomato.dto.blog.ArticleQueryDTO;
import com.nxy.tomato.entity.Article;
import com.nxy.tomato.entity.Material;
import com.nxy.tomato.entity.Topic;
import com.nxy.tomato.mapper.ArticleMapper;
import com.nxy.tomato.mapper.MaterialMapper;
import com.nxy.tomato.mapper.TopicMapper;
import com.nxy.tomato.service.ArticleService;
import com.nxy.tomato.service.PromptTemplateService;
import com.nxy.tomato.vo.blog.ArticleDetailVO;
import com.nxy.tomato.vo.blog.ArticleVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ArticleServiceImpl implements ArticleService {

    private final ArticleMapper articleMapper;
    private final TopicMapper topicMapper;
    private final MaterialMapper materialMapper;
    private final PromptTemplateService promptTemplateService;

    @Override
    public Article createArticle(ArticleCreateDTO dto) {
        Article article = new Article();
        article.setTopicId(dto.getTopicId());
        article.setTitle(dto.getTitle());
        article.setContent(dto.getContent());
        article.setContentHtml(dto.getContentHtml());
        article.setWordCount(dto.getWordCount() != null ? dto.getWordCount() : countWords(dto.getContent()));
        article.setStatus(BlogConstants.ARTICLE_STATUS_PENDING_REVIEW);
        article.setQualityScore(dto.getQualityScore() != null ? dto.getQualityScore() : 0);
        article.setStyleVersion(dto.getStyleVersion() != null ? dto.getStyleVersion() : "khazix-v1");

        articleMapper.insert(article);

        // 更新选题状态为"已生成文章"
        Topic topic = topicMapper.selectById(dto.getTopicId());
        if (topic != null) {
            topic.setStatus(BlogConstants.TOPIC_STATUS_ARTICLE_GENERATED);
            topicMapper.updateById(topic);
        }

        log.info("文章创建成功: {} ({}字)", article.getTitle(), article.getWordCount());
        return article;
    }

    @Override
    public List<ArticleVO> getPendingArticles() {
        List<Article> articles = articleMapper.selectList(
                new LambdaQueryWrapper<Article>()
                        .eq(Article::getStatus, BlogConstants.ARTICLE_STATUS_PENDING_REVIEW)
                        .orderByDesc(Article::getCreatedAt)
        );
        return articles.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public void reviewArticle(Long articleId, boolean approved) {
        Article article = articleMapper.selectById(articleId);
        if (article == null) {
            throw new com.nxy.tomato.exception.BusinessException("文章不存在: " + articleId);
        }
        article.setStatus(approved ? BlogConstants.ARTICLE_STATUS_REVIEWED : BlogConstants.ARTICLE_STATUS_DRAFT);
        articleMapper.updateById(article);
    }

    @Override
    public ArticleDetailVO getDetail(Long articleId) {
        Article article = articleMapper.selectById(articleId);
        if (article == null) {
            throw new com.nxy.tomato.exception.BusinessException("文章不存在: " + articleId);
        }

        ArticleDetailVO vo = new ArticleDetailVO();
        BeanUtils.copyProperties(article, vo);

        // 关联选题标题
        Topic topic = topicMapper.selectById(article.getTopicId());
        if (topic != null) {
            vo.setTopicTitle(topic.getTitle());
        }

        // 关联素材
        List<Material> materials = materialMapper.selectList(
                new LambdaQueryWrapper<Material>()
                        .eq(Material::getTopicId, article.getTopicId())
        );
        vo.setMaterials(materials);

        return vo;
    }

    private static final int MAX_PAGE_SIZE = 100;

    @Override
    public IPage<ArticleVO> page(ArticleQueryDTO query) {
        int pageSize = Math.min(query.getPageSize() != null ? query.getPageSize() : 10, MAX_PAGE_SIZE);
        Page<Article> page = new Page<>(query.getPageNum(), pageSize);

        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<>();
        if (query.getStatus() != null) {
            wrapper.eq(Article::getStatus, query.getStatus());
        }
        if (query.getTopicId() != null) {
            wrapper.eq(Article::getTopicId, query.getTopicId());
        }
        if (query.getKeyword() != null && !query.getKeyword().isEmpty()) {
            wrapper.like(Article::getTitle, query.getKeyword());
        }
        wrapper.orderByDesc(Article::getCreatedAt);

        IPage<Article> articlePage = articleMapper.selectPage(page, wrapper);
        return PageUtils.convert(articlePage, this::toVO);
    }

    @Override
    public String exportMarkdown(Long articleId) {
        Article article = articleMapper.selectById(articleId);
        if (article == null) {
            throw new com.nxy.tomato.exception.BusinessException("文章不存在: " + articleId);
        }
        return article.getContent();
    }

    @Override
    public String generatePrompt(Long topicId) {
        // 获取选题信息
        Topic topic = topicMapper.selectById(topicId);
        if (topic == null) {
            throw new com.nxy.tomato.exception.BusinessException("选题不存在: " + topicId);
        }

        // 获取关联素材
        List<Material> materials = materialMapper.selectList(
                new LambdaQueryWrapper<Material>()
                        .eq(Material::getTopicId, topicId)
        );

        // 使用可配置的模板生成 prompt
        return promptTemplateService.generateWritingPrompt(topic, materials);
    }

    private ArticleVO toVO(Article article) {
        ArticleVO vo = new ArticleVO();
        BeanUtils.copyProperties(article, vo);

        // 关联选题标题
        if (article.getTopicId() != null) {
            Topic topic = topicMapper.selectById(article.getTopicId());
            if (topic != null) {
                vo.setTopicTitle(topic.getTitle());
            }
        }
        return vo;
    }

    /**
     * 简单字数统计（中文字符 + 英文单词）
     */
    private int countWords(String content) {
        if (content == null || content.isEmpty()) {
            return 0;
        }
        // 中文字符数 + 英文单词数
        int chineseCount = 0;
        int englishCount = 0;
        boolean inWord = false;

        for (char c : content.toCharArray()) {
            if (Character.UnicodeScript.of(c) == Character.UnicodeScript.HAN) {
                chineseCount++;
                if (inWord) {
                    inWord = false;
                }
            } else if (Character.isLetter(c)) {
                if (!inWord) {
                    englishCount++;
                    inWord = true;
                }
            } else {
                inWord = false;
            }
        }
        return chineseCount + englishCount;
    }
}
