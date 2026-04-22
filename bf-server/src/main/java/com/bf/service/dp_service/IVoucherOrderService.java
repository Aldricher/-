package com.bf.service.dp_service;

import com.bf.result.Dp_Result;
import com.bf.entity.dp_entity.VoucherOrder;
import com.baomidou.mybatisplus.extension.service.IService;


public interface IVoucherOrderService extends IService<VoucherOrder> {

    Dp_Result issueSeckillAccessToken(Long voucherId);

    Dp_Result seckillVoucher(Long voucherId, String accessToken);

    Dp_Result getSeckillOrderId(Long orderId);

    Dp_Result getSeckillOrderIdByVoucherId(Long voucherId);

    Dp_Result cancelVoucherOrder(Long voucherId);

//    void createVoucherOrder(VoucherOrder voucherOrder);
}
