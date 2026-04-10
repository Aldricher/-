package com.bf.service.dp_service;

import com.bf.result.Dp_Result;
import com.bf.entity.dp_entity.Shop;
import com.baomidou.mybatisplus.extension.service.IService;


public interface IShopService extends IService<Shop> {

    Dp_Result queryById(Long id);

    Dp_Result updateShop(Shop shop);
}
