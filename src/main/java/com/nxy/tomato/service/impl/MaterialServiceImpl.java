package com.nxy.tomato.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.nxy.tomato.entity.Material;
import com.nxy.tomato.exception.BusinessException;
import com.nxy.tomato.mapper.MaterialMapper;
import com.nxy.tomato.service.MaterialService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MaterialServiceImpl implements MaterialService {

    private final MaterialMapper materialMapper;

    @Override
    public List<Material> getByTopicId(Long topicId) {
        return materialMapper.selectList(
                new LambdaQueryWrapper<Material>()
                        .eq(Material::getTopicId, topicId)
                        .orderByAsc(Material::getMaterialType)
        );
    }

    @Override
    public List<Material> getAll() {
        return materialMapper.selectList(
                new LambdaQueryWrapper<Material>()
                        .orderByDesc(Material::getCreatedAt)
        );
    }

    @Override
    public Material add(Material material) {
        materialMapper.insert(material);
        return material;
    }

    @Override
    public void delete(Long id) {
        Material material = materialMapper.selectById(id);
        if (material == null) {
            throw new BusinessException("素材不存在: " + id);
        }
        materialMapper.deleteById(id);
        log.info("素材删除: id={}, title={}", id, material.getTitle());
    }
}
