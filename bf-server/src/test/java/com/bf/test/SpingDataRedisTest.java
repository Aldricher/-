package com.bf.test;

import com.bf.constant.RedisConstants;
import com.bf.service.dp_service.impl.ShopServiceImpl;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.redis.core.*;

import java.util.concurrent.TimeUnit;


//记得每次项目启动前都注视掉这个不然每次启动都会进行这个测试类
@SpringBootTest
public class SpingDataRedisTest {


    @Resource
    private ShopServiceImpl shopServiceImpl;

    /**
     * 预热店铺数据
     */
    @Test
    public void testSaveShopToCache(){
        shopServiceImpl.saveShop2Redis(1L, RedisConstants.LOCK_SHOP_TTL);
    }

//    @Test
//    public void testRedis() {
//        System.out.println("redisTemplate:"+redisTemplate);
//        ValueOperations valueOperations = redisTemplate.opsForValue();//String操作
//        HashOperations hashOperations = redisTemplate.opsForHash();//Hash操作
//        SetOperations setOperations = redisTemplate.opsForSet();//Set操作
//        ListOperations listOperations = redisTemplate.opsForList();//List操作
//        ZSetOperations zSetOperations = redisTemplate.opsForZSet();//ZSet操作
//
//    }
//    /**
//     * String操作
//     */
//    @Test
//    public void testString() {
//        //set get setex setnx 分别演示
//        redisTemplate.opsForValue().set("city","北京");
//        String city=(String) redisTemplate.opsForValue().get("city");
//        System.out.println(city);
//        redisTemplate.opsForValue().set("name","sb",1, TimeUnit.MINUTES);
//        redisTemplate.opsForValue().setIfAbsent("city","上海");
//    }
//    /**
//     * Hash操作
//     */
//    @Test
//    public void testHash() {
//
//        //hset hget hdel hkeys hvals
//        redisTemplate.opsForHash().put("user:1","name","张三");//添加
//        redisTemplate.opsForHash().put("user:1","age",18);
//        redisTemplate.opsForHash().put("user:1","sex","男");
//        System.out.println(redisTemplate.opsForHash().entries("user:1"));//获取所有
//        System.out.println(redisTemplate.opsForHash().get("user:1","name"));//获取
//        System.out.println(redisTemplate.opsForHash().hasKey("user:1","name"));//判断key是否存在
//        System.out.println(redisTemplate.opsForHash().values("user:1"));//获取所有value
//        System.out.println(redisTemplate.opsForHash().keys("user:1"));//获取所有key
//        System.out.println(redisTemplate.opsForHash().size("user:1"));//获取长度
//        redisTemplate.opsForHash().delete("user:1","name","age");//删除
//
//    }
}
