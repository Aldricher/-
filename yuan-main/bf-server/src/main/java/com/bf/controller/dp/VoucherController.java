package com.bf.controller.dp;


import com.bf.result.Dp_Result;
import com.bf.entity.dp_entity.Voucher;
import com.bf.service.dp_service.IVoucherService;
import org.springframework.web.bind.annotation.*;

import jakarta.annotation.Resource;


@RestController
@RequestMapping("/voucher")
public class VoucherController {

    @Resource
    private IVoucherService voucherService;

    /**
     * 新增普通券
     * @param voucher 优惠券信息
     * @return 优惠券id
     */
    @PostMapping
    public Dp_Result addVoucher(@RequestBody Voucher voucher) {
        voucherService.save(voucher);
        return Dp_Result.ok(voucher.getId());
    }

    /**
     * 新增秒杀券
     * @param voucher 优惠券信息，包含秒杀信息
     * @return 优惠券id
     */
    @PostMapping("seckill")
    public Dp_Result addSeckillVoucher(@RequestBody Voucher voucher) {
        //TODO 记得添加优惠券库存
        voucherService.addSeckillVoucher(voucher);
        return Dp_Result.ok(voucher.getId());
    }

    /**
     * 查询店铺的优惠券列表
     * @param shopId 店铺id
     * @return 优惠券列表
     */
    @GetMapping("/list/{shopId}")
    public Dp_Result queryVoucherOfShop(@PathVariable("shopId") Long shopId) {
       return voucherService.queryVoucherOfShop(shopId);
    }
}
