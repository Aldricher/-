package com.bf.service.dp_service;

import com.bf.result.Dp_Result;
import com.bf.entity.dp_entity.VoucherOrder;
import com.baomidou.mybatisplus.extension.service.IService;


public interface IVoucherOrderService extends IService<VoucherOrder> {

    Dp_Result seckillVoucher(Long voucherId);

//    void createVoucherOrder(VoucherOrder voucherOrder);
}
