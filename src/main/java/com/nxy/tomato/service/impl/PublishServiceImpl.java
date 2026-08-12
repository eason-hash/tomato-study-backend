package com.nxy.tomato.service.impl;

import com.nxy.tomato.entity.Article;
import com.nxy.tomato.entity.PublishRecord;
import com.nxy.tomato.entity.Topic;
import com.nxy.tomato.mapper.ArticleMapper;
import com.nxy.tomato.mapper.PublishRecordMapper;
import com.nxy.tomato.mapper.TopicMapper;
import com.nxy.tomato.service.PublishService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PublishServiceImpl implements PublishService {

    private final PublishRecordMapper publishRecordMapper;
    private final ArticleMapper articleMapper;
    private final TopicMapper topicMapper;

    @Override
    public PublishRecord publish(Long articleId, String platform) {
        Article article = articleMapper.selectById(articleId);
        if (article == null) {
            throw new RuntimeException("文章不存在: " + articleId);
        }

        PublishRecord record = new PublishRecord();
        record.setArticleId(articleId);
        record.setPlatform(platform);
        record.setStatus(0); // 待发布

        // TODO: 未来对接 Hermes/微信公众号 API 实现自动发布
        // 当前版本：仅创建发布记录，用户手动复制文章到公众号
        log.info("文章 [{}] 准备发布到 {}，当前版本需手动复制发布", article.getTitle(), platform);
        log.info("请复制 GET /api/articles/{}/export 返回的 Markdown 内容到公众号", articleId);

        publishRecordMapper.insert(record);
        return record;
    }

    @Override
    public List<PublishRecord> getByArticleId(Long articleId) {
        return publishRecordMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<PublishRecord>()
                        .eq(PublishRecord::getArticleId, articleId)
                        .orderByDesc(PublishRecord::getCreatedAt)
        );
    }
}
