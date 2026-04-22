package com.bf.service.dp_service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.bf.result.Dp_Result;
import com.bf.entity.dp_entity.Shop;
import com.bf.mapper.dp_mapper.ShopMapper;
import com.bf.service.dp_service.IShopService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bf.redis.RedisData;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import com.bf.constant.RedisConstants;
import static com.bf.constant.RedisConstants.*;
import com.bf.redis.CacheClient;

@Service
public class ShopServiceImpl extends ServiceImpl<ShopMapper, Shop> implements IShopService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;
    // 缓存重建池
    public static final ExecutorService CACHE_REBUILD_EXECUTOR= Executors.newFixedThreadPool(10);

    /**
     * 根据id查询商铺
     */
    @Transactional
    @Override
    public Dp_Result queryById(Long id) {
        // 解决缓存穿透问题
//        return Dp_Result.ok(queryWithThrough(id));
        // 解决缓存击穿问题 用互斥锁
        //return queryWithMutex(id);
        // 解决缓存击穿问题 用逻辑过期
//        return Dp_Result.ok(queryWithLogicalExpire(id));

        // 调用解决缓存穿透的方法
//        Shop shop = cacheClient.handleCachePenetration(CACHE_SHOP_KEY, id, Shop.class,
//                this::getById, CACHE_SHOP_TTL, TimeUnit.MINUTES);
//        if (Objects.isNull(shop)){
//            return Dp_Result.fail("店铺不存在");
//        }

        // 调用解决缓存击穿的方法
        CacheClient cacheClient = new CacheClient(stringRedisTemplate);
        Shop shop = cacheClient.handleCachePenetration(RedisConstants.CACHE_SHOP_KEY, id, Shop.class,
                this::getById, RedisConstants.CACHE_SHOP_TTL, TimeUnit.MINUTES);
        if (Objects.isNull(shop)) {
            return Dp_Result.fail("店铺不存在");
        }

        return Dp_Result.ok(shop);
    }
    /**
     * 解决缓存击穿问题 用逻辑过期
     */
    public Shop queryWithLogicalExpire(Long id) {
        //1 查询商铺缓存
        String key = RedisConstants.CACHE_SHOP_KEY + id;
        String shopJson = stringRedisTemplate.opsForValue().get(key);
        if (StrUtil.isBlank(shopJson)) {
            //2 如果缓存未命中则返回 因为热点数据有缓存预热
            return null;
        }
        //3.1 解析缓存数据为RedisData对象
        RedisData redisData = JSONUtil.toBean(shopJson, RedisData.class);
        JSONObject data = (JSONObject) redisData.getData();
        //3.2 解析缓存数据为Shop对象 反序列化
        Shop shop =JSONUtil.toBean(data, Shop.class);
        LocalDateTime expireTime = redisData.getExpireTime();
        //3.3 判断缓存是否过期
        if(expireTime.isAfter(LocalDateTime.now()))
        {
            //未过期 返回商铺信息
            return shop;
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
                    this.saveShop2Redis(id,20L);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }finally {
                    //释放锁
                    unlock(lockKey);
                }
            });
        }
        //失败 直接返回商铺信息
        return shop;
    }

    //进行缓存预热
    public void saveShop2Redis(Long id, Long expireSeconds)
    {
        //1. 查询店铺数据
        Shop shop = getById(id);
        //2. 封装逻辑过期时间
        RedisData redisData = new RedisData();
        redisData.setData(shop);
        redisData.setExpireTime(LocalDateTime.now().plusSeconds(expireSeconds));
        //3. 写入redis
        stringRedisTemplate.opsForValue().set(RedisConstants.CACHE_SHOP_KEY + id, JSONUtil.toJsonStr(redisData));
    }

    /**
     * 解决缓存击穿问题 用互斥锁
     */
    public Dp_Result queryWithMutex(Long id) {

        String key = RedisConstants.CACHE_SHOP_KEY + id;
        // 1、从Redis中查询店铺数据，并判断缓存是否命中
        Dp_Result result = getShopFromCache(key);
        if (result != null) {
            // 缓存命中，直接返回
            return result;
        }
        try {
            // 2、缓存未命中，需要重建缓存，判断能否能够获取互斥锁
            String lockKey = RedisConstants.LOCK_SHOP_KEY + id;
            boolean isLock = tryLock(lockKey);
            if (!isLock) {
                // 2.1 获取锁失败，已有线程在重建缓存，则休眠重试
                Thread.sleep(50);
                return queryWithMutex(id);
            }
            // 2.2 获取锁成功，判断缓存是否重建，防止堆积的线程全部请求数据库（所以说双检是很有必要的）
            result = getShopFromCache(key);
            if (result != null) {
                // 缓存命中，直接返回
                return result;
            }

            // 3、从数据库中查询店铺数据，并判断数据库是否存在店铺数据
            Shop shop = this.getById(id);
            if (Objects.isNull(shop)) {
                // 数据库中不存在，缓存空对象（解决缓存穿透），返回失败信息
                stringRedisTemplate.opsForValue().set(key, "", RedisConstants.CACHE_NULL_TTL, TimeUnit.SECONDS);
                return Dp_Result.fail("店铺不存在");
            }

            // 4、数据库中存在，重建缓存，响应数据
            stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(shop),
                    RedisConstants.CACHE_SHOP_TTL, TimeUnit.MINUTES);
            return Dp_Result.ok(shop);
        }catch (Exception e){
            throw new RuntimeException("发生异常");
        } finally {
            // 5、释放锁（释放锁一定要记得放在finally中，防止死锁）
            unlock(key);
        }
    }
    /**
     * 从缓存中获取店铺数据
     */
    private Dp_Result getShopFromCache(String key) {
        String shopJson = stringRedisTemplate.opsForValue().get(key);
        // 判断缓存是否命中
        if (StrUtil.isNotBlank(shopJson)) {
            // 缓存数据有值，说明缓存命中了，直接返回店铺数据
            Shop shop = JSONUtil.toBean(shopJson, Shop.class);
            return Dp_Result.ok(shop);
        }
        // 判断缓存中查询的数据是否是空字符串(isNotBlank把 null 和 空字符串 给排除了)
        if (shopJson != null) {
            // 当前数据是空字符串，说明缓存也命中了（该数据是之前缓存的空对象），直接返回失败信息
            return Dp_Result.fail("店铺不存在");
        }
        // 缓存未命中（缓存数据既没有值，又不是空字符串）
        return null;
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
    /**
     * 解决缓存穿透
     */
    @Transactional
    public Shop queryWithThrough(Long id) {
        //1 查询商铺缓存
        String key = RedisConstants.CACHE_SHOP_KEY + id;
        //  TODO 此时都是用的string 存在redis中 后续改为 hash存储 店铺详情
        String shopJson = stringRedisTemplate.opsForValue().get(key);
        if (StrUtil.isNotBlank(shopJson)) {
            //2 如果缓存中存在则返回
            return JSONUtil.toBean(shopJson, Shop.class);
        }
        // 2.2 缓存未命中，判断缓存中查询的数据是否是空字符串(isNotBlank把null和空字符串给排除了)
        if (shopJson != null){
            // 2.2.1 当前数据是空字符串（说明该数据是之前缓存的空对象），直接返回失败信息
            return null;
        }
        //3 如果缓存中不存在则查询数据库
        Shop shop = getById(id);
        //4 如果数据库中不存在则返回错误 404
        if(ObjectUtil.isAllEmpty(shop))
        {
            //方案二 将redis写入空值    防止缓存穿透
            stringRedisTemplate.opsForValue().set(key, "", RedisConstants.CACHE_NULL_TTL, TimeUnit.MINUTES);
            return null;
        }
        //5 如果数据库中存在则返回 并吧商铺数据写入redis
        stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(shop), RedisConstants.CACHE_SHOP_TTL, TimeUnit.MINUTES);
        return shop;
    }

    /**
     * 更新商铺信息
     */
    @Override
    public Dp_Result updateShop(Shop shop) {
        Long id = shop.getId();
        if(ObjectUtil.isEmpty(id))
        {
            return Dp_Result.fail("商铺id不能为空");
        }
        //1 更新数据库
        boolean result = updateById(shop);
        if(!result)
        {
            return Dp_Result.fail("更新商铺信息失败");
        }
        //2 删除缓存
        //，stringRedisTemplate.delete()方法返回的是Boolean类型（包装类），而不是基本类型boolean。
        // 因此，当使用==或!=直接比较Boolean对象和boolean基本类型时，可能会遇到自动拆箱的问题。
        result = Boolean.TRUE.equals(stringRedisTemplate.delete(RedisConstants.CACHE_SHOP_KEY + id));
        if(!result)
        {
            return Dp_Result.fail("删除缓存失败");
        }
        return Dp_Result.ok();
    }
}
