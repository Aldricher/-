package com.bf.service.dp_service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bf.entity.dp_entity.ShopType;
import com.bf.mapper.dp_mapper.ShopTypeMapper;
import com.bf.result.Dp_Result;
import com.bf.service.dp_service.IShopTypeService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.bf.constant.RedisConstants.CACHE_SHOP_TYPE_KEY;
import static com.bf.constant.RedisConstants.CACHE_SHOP_TYPE_TTL;

@Slf4j
@Service
public class ShopTypeServiceImpl extends ServiceImpl<ShopTypeMapper, ShopType> implements IShopTypeService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Dp_Result queryTypeList() {
        String key = CACHE_SHOP_TYPE_KEY;
        try {
            String shopTypeJson = stringRedisTemplate.opsForValue().get(key);
            if (StrUtil.isNotBlank(shopTypeJson)) {
                return Dp_Result.ok(JSONUtil.toList(shopTypeJson, ShopType.class));
            }
        } catch (Exception e) {
            log.warn("query shop type from redis failed, fallback to db", e);
        }

        List<ShopType> typeList = list(new LambdaQueryWrapper<ShopType>()
                .orderByAsc(ShopType::getSort));
        if (ObjectUtil.isAllEmpty(typeList)) {
            return Dp_Result.fail("没有找到店铺类型");
        }

        try {
            stringRedisTemplate.opsForValue().set(
                    key,
                    JSONUtil.toJsonStr(typeList),
                    CACHE_SHOP_TYPE_TTL,
                    TimeUnit.MINUTES
            );
        } catch (Exception e) {
            log.warn("write shop type cache to redis failed", e);
        }

        return Dp_Result.ok(typeList);
    }
}
