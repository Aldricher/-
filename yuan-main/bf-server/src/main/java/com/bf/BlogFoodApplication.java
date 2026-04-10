package com.bf;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@EnableAspectJAutoProxy(exposeProxy = true)//开启aspectj动态代理，暴露代理对象
@EnableTransactionManagement //开启注解方式的事务管理
@Slf4j
@EnableCaching//开启缓存功能
@EnableScheduling//开启定时任务功能
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
public class BlogFoodApplication {
    public static void main(String[] args) {
        SpringApplication.run(BlogFoodApplication.class, args);
        log.info("server started");
    }
}
