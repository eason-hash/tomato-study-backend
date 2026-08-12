package com.nxy.tomato.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nxy.tomato.client.AihotClient;
import com.nxy.tomato.common.BlogConstants;
import com.nxy.tomato.common.PageUtils;
import com.nxy.tomato.common.RedisUtil;
import com.nxy.tomato.dto.blog.AihotResponse.AihotItem;
import com.nxy.tomato.dto.blog.TopicQueryDTO;
import com.nxy.tomato.entity.Topic;
import com.nxy.tomato.exception.BusinessException;
import com.nxy.tomato.mapper.TopicMapper;
import com.nxy.tomato.service.TopicService;
import com.nxy.tomato.vo.blog.TopicVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TopicServiceImpl implements TopicService {

    private final TopicMapper topicMapper;
    private final AihotClient aihotClient;
    private final RedisUtil redisUtil;

    @Override
    public int fetchAndSaveTopics(int hoursAgo, int take) {
        // 1. 调用 aihot API
        List<AihotItem> items = aihotClient.fetchSelected(hoursAgo, take);
        if (items.isEmpty()) {
            log.warn("aihot 未返回数据");
            return 0;
        }

        // 2. 去重 + 入库
        int savedCount = 0;
        for (AihotItem item : items) {
            if (item.getId() == null || item.getTitle() == null) {
                continue;
            }

            // Redis 去重检查（不可用时降级为仅数据库去重）
            if (redisUtil.isAvailable()) {
                String dedupKey = BlogConstants.REDIS_KEY_TOPIC_DEDUP + item.getId();
                Boolean isNew = redisUtil.setIfAbsent(dedupKey, "1",
                        BlogConstants.TTL_TOPIC_DEDUP, java.util.concurrent.TimeUnit.SECONDS);

                if (Boolean.FALSE.equals(isNew)) {
                    log.debug("选题已存在，跳过: {}", item.getTitle());
                    continue;
                }
            }

            // 数据库去重（双重保险）
            Long existCount = topicMapper.selectCount(
                    new LambdaQueryWrapper<Topic>().eq(Topic::getAihotId, item.getId())
            );
            if (existCount > 0) {
                log.debug("数据库中已存在，跳过: {}", item.getTitle());
                continue;
            }

            // 构建实体并入库
            Topic topic = new Topic();
            topic.setAihotId(item.getId());
            topic.setTitle(item.getTitle());
            topic.setTitleEn(item.getTitleEn());
            topic.setSummary(item.getSummary());
            topic.setSource(item.getSource());
            topic.setSourceUrl(item.getUrl() != null ? item.getUrl() : item.getSourceUrl());
            topic.setCategory(item.getCategory());
            topic.setPublishedAt(item.getPublishedAt());
            topic.setStatus(BlogConstants.TOPIC_STATUS_PENDING);
            topic.setScore(0);

            topicMapper.insert(topic);
            savedCount++;
            log.info("选题入库成功: {}", item.getTitle());
        }

        log.info("本次热点抓取完成，共入库 {} 条", savedCount);
        return savedCount;
    }

    @Override
    public List<TopicVO> getPendingTopics() {
        List<Topic> topics = topicMapper.selectList(
                new LambdaQueryWrapper<Topic>()
                        .eq(Topic::getStatus, BlogConstants.TOPIC_STATUS_PENDING)
                        .orderByDesc(Topic::getPublishedAt)
        );
        return topics.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public void updateStatus(Long topicId, Integer status) {
        Topic topic = topicMapper.selectById(topicId);
        if (topic == null) {
            throw new com.nxy.tomato.exception.BusinessException("选题不存在: " + topicId);
        }
        topic.setStatus(status);
        topicMapper.updateById(topic);
    }

    @Override
    public void scoreTopic(Long topicId, Integer score, String remark) {
        Topic topic = topicMapper.selectById(topicId);
        if (topic == null) {
            throw new com.nxy.tomato.exception.BusinessException("选题不存在: " + topicId);
        }
        topic.setScore(score);
        topic.setRemark(remark);
        topicMapper.updateById(topic);
    }

    private static final int MAX_PAGE_SIZE = 100;

    @Override
    public IPage<TopicVO> page(TopicQueryDTO query) {
        int pageSize = Math.min(query.getPageSize() != null ? query.getPageSize() : 10, MAX_PAGE_SIZE);
        Page<Topic> page = new Page<>(query.getPageNum(), pageSize);

        LambdaQueryWrapper<Topic> wrapper = new LambdaQueryWrapper<>();
        if (query.getStatus() != null) {
            wrapper.eq(Topic::getStatus, query.getStatus());
        }
        if (query.getCategory() != null && !query.getCategory().isEmpty()) {
            wrapper.eq(Topic::getCategory, query.getCategory());
        }
        if (query.getKeyword() != null && !query.getKeyword().isEmpty()) {
            wrapper.like(Topic::getTitle, query.getKeyword());
        }
        wrapper.orderByDesc(Topic::getCreatedAt);

        IPage<Topic> topicPage = topicMapper.selectPage(page, wrapper);
        return PageUtils.convert(topicPage, this::toVO);
    }

    @Override
    public TopicVO getById(Long id) {
        Topic topic = topicMapper.selectById(id);
        if (topic == null) {
            throw new com.nxy.tomato.exception.BusinessException("选题不存在: " + id);
        }
        return toVO(topic);
    }

    @Override
    public void delete(Long id) {
        Topic topic = topicMapper.selectById(id);
        if (topic == null) {
            throw new BusinessException("选题不存在: " + id);
        }
        topicMapper.deleteById(id);
        log.info("选题删除: id={}, title={}", id, topic.getTitle());
    }

    @Override
    public void batchDelete(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return;
        }
        topicMapper.deleteBatchIds(ids);
        log.info("选题批量删除: count={}", ids.size());
    }

    @Override
    public int deleteByDateBefore(String date) {
        return topicMapper.delete(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Topic>()
                        .lt(Topic::getCreatedAt, date)
        );
    }

    private TopicVO toVO(Topic topic) {
        TopicVO vo = new TopicVO();
        BeanUtils.copyProperties(topic, vo);
        return vo;
    }
}
