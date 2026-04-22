package com.bf.service.dp_service;

import com.bf.result.Dp_Result;
import com.bf.entity.dp_entity.Voucher;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;


public interface IVoucherService extends IService<Voucher> {

    Dp_Result queryVoucherOfShop(Long shopId);

    void addSeckillVoucher(Voucher voucher);

    Dp_Result subscribeVoucher(Long voucherId);

    Dp_Result unsubscribeVoucher(Long voucherId);

    Dp_Result getSubscribeStatus(Long voucherId);

    Dp_Result getSubscribeStatusBatch(List<Long> voucherIdList);
}
