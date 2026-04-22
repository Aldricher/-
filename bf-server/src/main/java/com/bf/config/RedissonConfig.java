package com.bf.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RedissonConfig {

    @Value("${sky.redis.host}")
    private String host;
    
    @Value("${sky.redis.port}")
    private String port;
    
    @Value("${sky.redis.password:}")
    private String password;

    @Bean
    public RedissonClient redissonClient() {
        Config config = new Config();
        config.useSingleServer()
              .setAddress("redis://" + this.host + ":" + this.port)
              .setPassword(password.isEmpty() ? null : password);
        return Redisson.create(config);
    }
}
