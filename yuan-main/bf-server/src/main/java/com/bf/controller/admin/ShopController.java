package com.bf.controller.admin;

import com.github.xiaoymin.knife4j.core.util.StrUtil;
import com.bf.result.Result;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import jakarta.annotation.Resource;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.*;

/**
 * 店铺管理
 */
@Slf4j
@RestController("adminShopController")// 指定当前类为admin的controller 如果两个类名相同同时注入默认会报ambiguous 可以用这种方式
@RequestMapping("/admin/shop")
@Api(tags = "店铺相关接口")
@ConditionalOnProperty(name = "sky.redis.enabled", havingValue = "true", matchIfMissing = true)
public class ShopController {

    public static final String KEY = "SHOP_STATUS";
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 设置营业状态
     * @param status
     * @return
     */
    @PutMapping("/{status}")
    @ApiOperation("设置营业状态")
    public Result setStatus(@PathVariable Integer status){
        log.info("设置营业状态:{}",status==1?"营业中":"打烊中");
        stringRedisTemplate.opsForValue().set(KEY, String.valueOf(status));
        return Result.success();
    }
    /**
     * 获取营业状态
     * @return
     */
    @GetMapping("/status")
    @ApiOperation("获取营业状态")
    public Result<Integer> getStatus(){
        log.info("获取营业状态");
        String statusStr = stringRedisTemplate.opsForValue().get(KEY);
        if(StrUtil.isBlank(statusStr)){
            return Result.error("店铺状态不存在");
        }
        Integer status = Integer.valueOf(statusStr);
        return Result.success(status);
    }
}