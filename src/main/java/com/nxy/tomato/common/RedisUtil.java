package com.nxy.tomato.common;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class RedisUtil {

    private final RedisTemplate<String, Object> redisTemplate;
    private static volatile boolean redisAvailable = true;

    public boolean isAvailable() {
        if (!redisAvailable) {
            return false;
        }
        try {
            String result = redisTemplate.getConnectionFactory().getConnection().ping();
            if ("PONG".equals(result)) {
                redisAvailable = true;
                return true;
            }
            redisAvailable = false;
            return false;
        } catch (Exception e) {
            redisAvailable = false;
            log.warn("Redis 不可用，将降级为无缓存模式: {}", e.getMessage());
            return false;
        }
    }

    public Boolean setIfAbsent(String key, String value, long timeout, TimeUnit unit) {
        try {
            Boolean result = redisTemplate.opsForValue().setIfAbsent(key, value, timeout, unit);
            return result != null ? result : true;
        } catch (Exception e) {
            log.debug("Redis setIfAbsent 失败，降级放行: {}", key);
            return true;
        }
    }

    public void set(String key, Object value, long timeout, TimeUnit unit) {
        try {
            redisTemplate.opsForValue().set(key, value, timeout, unit);
        } catch (Exception e) {
            log.debug("Redis set 失败: {}", key);
        }
    }

    public Object get(String key) {
        try {
            return redisTemplate.opsForValue().get(key);
        } catch (Exception e) {
            log.debug("Redis get 失败: {}", key);
            return null;
        }
    }

    public void delete(String key) {
        try {
            redisTemplate.delete(key);
        } catch (Exception e) {
            log.debug("Redis delete 失败: {}", key);
        }
    }

    public void resetAvailability() {
        redisAvailable = true;
    }
}
