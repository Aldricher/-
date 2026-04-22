package com.bf.controller.dp;

import com.bf.dto.dp_dto.SeckillVoucherIdBatchRequest;
import com.bf.dto.dp_dto.SeckillVoucherIdRequest;
import com.bf.entity.dp_entity.Voucher;
import com.bf.result.Dp_Result;
import com.bf.service.dp_service.IVoucherService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/voucher")
public class VoucherController {

    @Resource
    private IVoucherService voucherService;

    @PostMapping
    public Dp_Result addVoucher(@RequestBody Voucher voucher) {
        voucherService.save(voucher);
        return Dp_Result.ok(voucher.getId());
    }

    @PostMapping("seckill")
    public Dp_Result addSeckillVoucher(@RequestBody Voucher voucher) {
        voucherService.addSeckillVoucher(voucher);
        return Dp_Result.ok(voucher.getId());
    }

    @GetMapping("/list/{shopId}")
    public Dp_Result queryVoucherOfShop(@PathVariable("shopId") Long shopId) {
        return voucherService.queryVoucherOfShop(shopId);
    }

    @PostMapping("/subscribe")
    public Dp_Result subscribeVoucher(@RequestBody SeckillVoucherIdRequest request) {
        Long voucherId = parseLong(request == null ? null : request.getVoucherId());
        if (voucherId == null) {
            return Dp_Result.fail("优惠券ID不能为空");
        }
        return voucherService.subscribeVoucher(voucherId);
    }

    @PostMapping("/unsubscribe")
    public Dp_Result unsubscribeVoucher(@RequestBody SeckillVoucherIdRequest request) {
        Long voucherId = parseLong(request == null ? null : request.getVoucherId());
        if (voucherId == null) {
            return Dp_Result.fail("优惠券ID不能为空");
        }
        return voucherService.unsubscribeVoucher(voucherId);
    }

    @PostMapping("/get/subscribe/status")
    public Dp_Result getSubscribeStatus(@RequestBody SeckillVoucherIdRequest request) {
        Long voucherId = parseLong(request == null ? null : request.getVoucherId());
        if (voucherId == null) {
            return Dp_Result.fail("优惠券ID不能为空");
        }
        return voucherService.getSubscribeStatus(voucherId);
    }

    @PostMapping("/get/subscribe/status/batch")
    public Dp_Result getSubscribeStatusBatch(@RequestBody SeckillVoucherIdBatchRequest request) {
        List<String> rawList = request == null ? Collections.emptyList() : request.getVoucherIdList();
        List<Long> voucherIdList = rawList == null ? Collections.emptyList() :
                rawList.stream()
                        .map(this::parseLong)
                        .filter(id -> id != null)
                        .collect(Collectors.toList());
        return voucherService.getSubscribeStatusBatch(voucherIdList);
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
