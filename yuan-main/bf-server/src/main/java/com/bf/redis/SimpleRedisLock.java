package com.bf.redis;

import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class SimpleRedisLock implements ILock {
    /**
     * 锁的名称
     */
    private String name;
    /**
     * key前缀
     */
    public static final String KEY_PREFIX = "lock:";
    /**
     * ID前缀
     */
    public static final String ID_PREFIX = UUID.randomUUID()+ "-";

    /**
     * 锁的Redis模板
     */
    private StringRedisTemplate redisTemplate;

    //加载lua脚本
    private static final DefaultRedisScript<Long> UNLOCK_SCRIPT;
    static {
        UNLOCK_SCRIPT = new DefaultRedisScript<>();
        UNLOCK_SCRIPT.setLocation(new ClassPathResource("lua/unlock.lua"));
        UNLOCK_SCRIPT.setResultType(Long.class);
    }

    public SimpleRedisLock(String name, StringRedisTemplate redisTemplate) {
        this.name = name;
        this.redisTemplate = redisTemplate;
    }
    @Override
    public boolean tryLock(long timeoutSec) {
        String currentThreadFlag  = ID_PREFIX+Thread.currentThread().getId();
        Boolean success = redisTemplate.opsForValue().setIfAbsent(KEY_PREFIX + name, currentThreadFlag, timeoutSec, TimeUnit.SECONDS);
        return Boolean.TRUE.equals(success);
    }

    @Override
    public void unlock() {
        //执行lua脚本
        redisTemplate.execute(UNLOCK_SCRIPT,//
                Collections.singletonList(KEY_PREFIX + name),//key
                ID_PREFIX+Thread.currentThread().getId());//threadFlag
//        //判断当前线程是否是加锁线程
//        //得到线程id
//        String currentThreadFlag  = ID_PREFIX+Thread.currentThread().getId();
//        //得到redis中的线程id
//        String redisThreadFlag  = redisTemplate.opsForValue().get(KEY_PREFIX + name);
//        if(currentThreadFlag.equals(redisThreadFlag))
//        {
//            //删除锁
//            redisTemplate.delete(KEY_PREFIX + name);
//        }
    }
}
