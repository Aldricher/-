package com.bf.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
public class WelcomeController {

    @GetMapping("/")
    public Map<String, Object> welcome() {
        Map<String, Object> result = new HashMap<>();
        result.put("status", "success");
        result.put("message", "博客美食平台API服务正在运行");
        result.put("timestamp", LocalDateTime.now().toString());
        result.put("available_endpoints", new String[]{
            "/shop - 商铺信息",
            "/blog - 博客信息",
            "/user - 用户相关",
            "/admin/employee - 管理员相关",
            "/voucher - 优惠券相关"
        });
        return result;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        Map<String, String> result = new HashMap<>();
        result.put("status", "UP");
        result.put("service", "Blog Food Platform");
        return result;
    }
}
