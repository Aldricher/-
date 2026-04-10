package com.bf.service.dp_service.impl;

import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bf.result.Dp_Result;
import com.bf.entity.dp_entity.ShopType;
import com.bf.mapper.dp_mapper.ShopTypeMapper;
import com.bf.service.dp_service.IShopTypeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

import com.bf.constant.RedisConstants;
import static com.bf.constant.RedisConstants.*;


@Service
public class ShopTypeServiceImpl extends ServiceImpl<ShopTypeMapper, ShopType> implements IShopTypeService {
    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 查询店铺类型
     * @return
     */
    @Override
    public Dp_Result queryTypeList() {
        // 1、从Redis中查询店铺类型
        String key = RedisConstants.CACHE_SHOP_TYPE_KEY + UUID.randomUUID().toString(true);
        //TODO 此时都是用的string 存在redis中 后续改为 hash存储 店铺类型
        String shopTypeJSON = stringRedisTemplate.opsForValue().get(key);
        List<ShopType> typeList = null;
        //2 如果有 返回缓存中的数据
        if(StrUtil.isNotBlank(shopTypeJSON)){
            typeList = JSONUtil.toList(shopTypeJSON, ShopType.class);
            return Dp_Result.ok(typeList);
        }
        //3 如果缓存中没有，从数据库中查找
        typeList = list(new LambdaQueryWrapper<ShopType>()
                .orderByAsc(ShopType::getSort));
        //如果没有 返回错误
        if(ObjectUtil.isAllEmpty(typeList)){
            return Dp_Result.fail("没有找到店铺类型");
        }
        //5 如果有 返回数据库中的数据
        stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(typeList)
                , RedisConstants.CACHE_SHOP_TYPE_TTL, TimeUnit.MINUTES);
        return Dp_Result.ok(typeList);
    }
}
