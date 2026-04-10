package com.bf.controller.user;



import com.github.xiaoymin.knife4j.core.util.StrUtil;
import com.bf.constant.StatusConstant;
import com.bf.entity.Dish;
import com.bf.result.Result;
import com.bf.service.takeout_service.DishService;
import com.bf.vo.DishVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.alibaba.fastjson.JSON;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.bf.constant.RedisConstants.*;

@RestController("userDishController")
@RequestMapping("/user/dish")
@Slf4j
@Api(tags = "C端-菜品浏览接口")
public class DishController {
    @Resource
    private DishService dishService;
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 根据分类id查询菜品
     *
     * @param categoryId
     * @return
     */
    @GetMapping("/list")
    @ApiOperation("根据分类id查询菜品")
    public Result<List<DishVO>> list(Long categoryId) {
        // 先从 Redis 中获取缓存数据
        String key = DISH_KEY + categoryId;
        String json = stringRedisTemplate.opsForValue().get(key);
        // 缓存存在（包括空列表标记）
        if (json != null) {
            if (StrUtil.isBlank(json)) {
                return Result.success(Collections.emptyList());
            }
            return Result.success(JSON.parseArray(json, DishVO.class));
        }
        // 缓存不存在，查询数据库
        Dish dish = new Dish();
        dish.setCategoryId(categoryId);
        dish.setStatus(StatusConstant.ENABLE);//查询起售中的菜品
        List<DishVO> list = dishService.listWithFlavor(dish);

        // 防止缓存穿透：根据数据是否为空，设置不同的过期时间
        if (list == null || list.isEmpty()) {
            // 空列表：缓存空字符串并设置较短过期时间（20 分钟）
            stringRedisTemplate.opsForValue().set(key, "", CACHE_NULL_TTL, TimeUnit.MINUTES);
        } else {
            // 正常数据：缓存并设置较长过期时间（30 分钟）
            stringRedisTemplate.opsForValue().set(key, JSON.toJSONString(list), CACHE_ENTRY_TTL, TimeUnit.MINUTES);
        }

        return Result.success(list);
    }

}
