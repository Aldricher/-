package com.bf.utils;


import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Component
public class RedisIdWorker {
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    /**
     * 开始时间戳
     */
    private static final long BEGIN_TIMESTAMP = 1640995200;
    /**
     * 序列化位数
     */
    private static final int COUNT_BITS = 32;

    /**
     * 生成分布式ID
     * @param keyPrefix
     * @return
     */
    public long nextId(String keyPrefix) {
        //生成时间戳
        LocalDateTime now = LocalDateTime.now();
        Long timestamp = now.toEpochSecond(ZoneOffset.UTC);//当前时间戳 ZoneOffset.UTC表示协调世界时 toEpochSecond表示当前时间戳
        //计算时间戳偏移量
        long offset = timestamp - BEGIN_TIMESTAMP;
        //生成序列号
        long count = stringRedisTemplate.opsForValue().increment(keyPrefix + timestamp);
        return offset << COUNT_BITS | count;
    }
}
