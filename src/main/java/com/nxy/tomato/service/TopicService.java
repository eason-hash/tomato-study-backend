package com.nxy.tomato.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.nxy.tomato.dto.blog.TopicQueryDTO;
import com.nxy.tomato.entity.Topic;
import com.nxy.tomato.vo.blog.TopicVO;

import java.util.List;

public interface TopicService {

    /**
     * 从 aihot 拉取热点并入库
     *
     * @param hoursAgo 多少小时前
     * @param take     获取条数
     * @return 实际入库条数
     */
    int fetchAndSaveTopics(int hoursAgo, int take);

    /**
     * 获取待处理选题列表
     */
    List<TopicVO> getPendingTopics();

    /**
     * 更新选题状态
     */
    void updateStatus(Long topicId, Integer status);

    /**
     * 评分选题
     */
    void scoreTopic(Long topicId, Integer score, String remark);

    /**
     * 分页查询
     */
    IPage<TopicVO> page(TopicQueryDTO query);

    /**
     * 根据ID查询
     */
    TopicVO getById(Long id);

    /**
     * 删除选题
     */
    void delete(Long id);

    /**
     * 批量删除选题
     */
    void batchDelete(List<Long> ids);

    /**
     * 删除指定日期之前的选题
     *
     * @param date 日期 (yyyy-MM-dd)
     * @return 删除数量
     */
    int deleteByDateBefore(String date);
}
