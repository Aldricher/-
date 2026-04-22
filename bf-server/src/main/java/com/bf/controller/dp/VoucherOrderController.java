package com.bf.controller.dp;


import com.bf.dto.dp_dto.SeckillOrderIdRequest;
import com.bf.dto.dp_dto.SeckillVoucherIdRequest;
import com.bf.result.Dp_Result;
import com.bf.service.dp_service.IVoucherOrderService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/voucher-order")
public class VoucherOrderController {
    @Resource
    private IVoucherOrderService voucherOrderService;

    @GetMapping("seckill/token/{id}")
    public Dp_Result issueSeckillAccessToken(@PathVariable("id") Long voucherId) {
        return voucherOrderService.issueSeckillAccessToken(voucherId);
    }

    @PostMapping("seckill/{id}")
    public Dp_Result seckillVoucher(@PathVariable("id") Long voucherId,
                                    @RequestParam(value = "accessToken", required = false) String accessToken) {
        return voucherOrderService.seckillVoucher(voucherId, accessToken);
    }

    @PostMapping("get/seckill/voucher/order-id")
    public Dp_Result getSeckillOrderId(@RequestBody SeckillOrderIdRequest request) {
        Long orderId = parseLong(request == null ? null : request.getOrderId());
        if (orderId == null) {
            return Dp_Result.fail("订单ID不能为空");
        }
        return voucherOrderService.getSeckillOrderId(orderId);
    }

    @PostMapping("get/seckill/voucher/order-id/by/voucher-id")
    public Dp_Result getSeckillOrderIdByVoucherId(@RequestBody SeckillVoucherIdRequest request) {
        Long voucherId = parseLong(request == null ? null : request.getVoucherId());
        if (voucherId == null) {
            return Dp_Result.fail("优惠券ID不能为空");
        }
        return voucherOrderService.getSeckillOrderIdByVoucherId(voucherId);
    }

    @PostMapping("cancel")
    public Dp_Result cancelVoucherOrder(@RequestBody SeckillVoucherIdRequest request) {
        Long voucherId = parseLong(request == null ? null : request.getVoucherId());
        if (voucherId == null) {
            return Dp_Result.fail("优惠券ID不能为空");
        }
        return voucherOrderService.cancelVoucherOrder(voucherId);
    }

    private Long parseLong(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return Long.valueOf(value.trim());
        } catch (NumberFormatException ignored) {
            return null;
        }
    }
}
