package com.nxy.tomato.service;

import com.nxy.tomato.entity.Material;

import java.util.List;

public interface MaterialService {

    /**
     * 根据选题ID查询素材
     */
    List<Material> getByTopicId(Long topicId);

    /**
     * 查询所有素材
     */
    List<Material> getAll();

    /**
     * 添加素材
     */
    Material add(Material material);

    /**
     * 删除素材
     */
    void delete(Long id);
}
