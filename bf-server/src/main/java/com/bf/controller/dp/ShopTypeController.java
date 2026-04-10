package com.bf.controller.dp;


import com.bf.result.Dp_Result;
import com.bf.service.dp_service.IShopTypeService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.annotation.Resource;


@RestController
@RequestMapping("/shop-type")
public class ShopTypeController {
    @Resource
    private IShopTypeService typeService;

    /**
     * 查询店铺类型列表
     * @return 店铺类型列表
     */
    @GetMapping("list")
    public Dp_Result queryTypeList() {
        return typeService.queryTypeList();
    }
}
