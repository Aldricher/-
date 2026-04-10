package com.bf.redis;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.bf.constant.RedisConstants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

import static com.bf.constant.RedisConstants.*;

@Component
@Slf4j
public class CacheClient {
    private final StringRedisTemplate stringRedisTemplate;
    public CacheClient(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }
    /**
     * 将数据加入Redis，并设置有效期
     *
     * @param key
     * @param value
     * @param timeout
     * @param unit
     */
    public void set(String key, Object value, Long timeout, TimeUnit unit) {
        stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(value),timeout,unit);
    }

    /**
     * 将数据加入Redis，并设置逻辑过期时间
     *
     * @param key
     * @param value
     * @param timeout
     * @param unit
     */
    public void setWithLogicalExpire(String key, Object value, Long timeout, TimeUnit unit) {
        RedisData redisData=new RedisData();
        redisData.setData(value);
        redisData.setExpireTime(LocalDateTime.now().plusSeconds(unit.toSeconds(timeout)));
        stringRedisTemplate.opsForValue().set(key,JSONUtil.toJsonStr(redisData));
    }

    /**
     * 根据id查询数据（处理缓存穿透）
     *
     * @param keyPrefix  key前缀
     * @param id         查询id
     * @param type       查询的数据类型
     * @param dbFallback 根据id查询数据的函数
     * @param timeout    有效期
     * @param unit       有效期的时间单位
     * @param <R>
     * @param <ID>
     * @return
     */
    public <R,ID> R handleCachePenetration(String keyPrefix , ID id, Class<R> type, Function<ID,R> dbFallback,Long timeout, TimeUnit unit) {
        //1 查询商铺缓存
        String key = keyPrefix + id;
        String json = stringRedisTemplate.opsForValue().get(key);
        if (StrUtil.isNotBlank(json)) {
            //2 如果缓存中存在则返回
            return JSONUtil.toBean(json, type);
        }
        // 2.2 缓存未命中，判断缓存中查询的数据是否是空字符串(isNotBlank把null和空字符串给排除了)
        if (json != null){
            // 2.2.1 当前数据是空字符串（说明该数据是之前缓存的空对象），直接返回失败信息
            return null;
        }
        //3 如果缓存中不存在则查询数据库
        R r = dbFallback.apply(id);
        //4 如果数据库中不存在则返回错误 404
        if(ObjectUtil.isAllEmpty(r))
        {
            //方案二 将redis写入空值    防止缓存穿透
            set(key, "", RedisConstants.CACHE_NULL_TTL, TimeUnit.SECONDS);
            return null;
        }
        //5 如果数据库中存在则返回 并吧商铺数据写入redis
        set(key,r,timeout,unit);
        return r;
    }
    /**
     * 缓存重建线程池
     */
    public static final ExecutorService CACHE_REBUILD_EXECUTOR= Executors.newFixedThreadPool(10);
    /**
     * 根据id查询数据（处理缓存击穿）
     *
     * @param keyPrefix  key前缀
     * @param id         查询id
     * @param type       查询的数据类型
     * @param dbFallback 根据id查询数据的函数
     * @param timeout    有效期
     * @param unit       有效期的时间单位
     * @param <R>
     * @param <ID>
     * @return
     */
    public <R,ID> R handleCacheBreakdown(String keyPrefix ,ID id,Class<R> type,Function<ID,R> dbFallback,Long timeout, TimeUnit unit) {
        //1 查询商铺缓存
        String key = keyPrefix + id;
        String json = stringRedisTemplate.opsForValue().get(key);
        if (StrUtil.isBlank(json)) {
            //2 如果缓存未命中则返回 因为热点数据有缓存预热
            return null;
        }
        //3.1 解析缓存数据为RedisData对象
        RedisData redisData = JSONUtil.toBean(json, RedisData.class);
        JSONObject data = (JSONObject) redisData.getData();
        //3.2 解析缓存数据为Shop对象 反序列化
        R r =JSONUtil.toBean(data, type);
        LocalDateTime expireTime = redisData.getExpireTime();
        //3.3 判断缓存是否过期
        if(expireTime.isAfter(LocalDateTime.now()))
        {
            //未过期 返回商铺信息
            return r;
        }
        //4 过期 尝试获取互斥锁
        String lockKey = RedisConstants.LOCK_SHOP_KEY + id;
        boolean isLock = tryLock(lockKey);
        //5 判断是否获取锁
        //成功获取锁
        if(isLock)
        {
            //6.1 是就开启独立线程 重建缓存
            CACHE_REBUILD_EXECUTOR.submit(()->{
                try {
                    //重建缓存
                    //1. 查询店铺数据
                    R r1=dbFallback.apply(id);
                    setWithLogicalExpire(key,r1,timeout,unit);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }finally {
                    //释放锁
                    unlock(lockKey);
                }
            });
        }
        //失败 直接返回商铺信息
        return r;
    }
    /**
     * 尝试获取锁
     */
    public boolean tryLock(String key)
    {
        return Boolean.TRUE.equals(stringRedisTemplate.opsForValue().setIfAbsent(key, "1", 10, TimeUnit.MINUTES));
    }
    /**
     * 删除锁
     */
    public void unlock(String key)
    {
        stringRedisTemplate.delete(key);
    }
}
