package com.bf.service.dp_service.impl;

import com.bf.entity.dp_entity.SeckillVoucher;
import com.bf.mapper.dp_mapper.SeckillVoucherMapper;
import com.bf.service.dp_service.ISeckillVoucherService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 秒杀优惠券表，与优惠券是一对一关系 服务实现类
 * </p>
 *

 */
@Service
public class SeckillVoucherServiceImpl extends ServiceImpl<SeckillVoucherMapper, SeckillVoucher> implements ISeckillVoucherService {

}
