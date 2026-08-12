package com.nxy.tomato.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.beans.BeanUtils;

import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 分页工具类
 */
public class PageUtils {

    private PageUtils() {
    }

    /**
     * 将 IPage<Entity> 转换为 IPage<VO>
     */
    public static <E, V> IPage<V> convert(IPage<E> source, Function<E, V> converter) {
        IPage<V> target = new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(
                source.getCurrent(), source.getSize(), source.getTotal()
        );
        List<V> records = source.getRecords().stream()
                .map(converter)
                .collect(Collectors.toList());
        target.setRecords(records);
        return target;
    }

    /**
     * 使用 BeanUtils 属性的简化版本
     */
    public static <E, V> IPage<V> convert(IPage<E> source, Class<V> voClass) {
        return convert(source, e -> {
            try {
                V vo = voClass.getDeclaredConstructor().newInstance();
                BeanUtils.copyProperties(e, vo);
                return vo;
            } catch (Exception ex) {
                throw new RuntimeException("VO 转换失败: " + voClass.getName(), ex);
            }
        });
    }
}
