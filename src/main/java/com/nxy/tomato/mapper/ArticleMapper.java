package com.nxy.tomato.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.nxy.tomato.entity.Article;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ArticleMapper extends BaseMapper<Article> {
}
