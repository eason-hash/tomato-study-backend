package com.nxy.tomato.service;

import com.nxy.tomato.entity.PublishRecord;

/**
 * 发布服务（预留接口，未来对接 Hermes/微信公众号）
 */
public interface PublishService {

    /**
     * 发布文章到指定平台
     *
     * @param articleId 文章ID
     * @param platform  平台（wechat/zhihu/juejin）
     * @return 发布记录
     */
    PublishRecord publish(Long articleId, String platform);

    /**
     * 查询文章的发布记录
     */
    java.util.List<PublishRecord> getByArticleId(Long articleId);
}
