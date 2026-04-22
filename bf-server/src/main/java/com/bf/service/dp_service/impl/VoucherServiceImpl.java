package com.bf.service.dp_service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bf.constant.RedisConstants;
import com.bf.context.UserHolder;
import com.bf.dto.dp_dto.VoucherSubscribeStatusDTO;
import com.bf.entity.dp_entity.SeckillVoucher;
import com.bf.entity.dp_entity.Voucher;
import com.bf.entity.dp_entity.VoucherOrder;
import com.bf.mapper.dp_mapper.VoucherMapper;
import com.bf.mapper.dp_mapper.VoucherOrderMapper;
import com.bf.result.Dp_Result;
import com.bf.service.dp_service.ISeckillVoucherService;
import com.bf.service.dp_service.IVoucherService;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class VoucherServiceImpl extends ServiceImpl<VoucherMapper, Voucher> implements IVoucherService {

    @Resource
    private ISeckillVoucherService seckillVoucherService;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private VoucherOrderMapper voucherOrderMapper;

    @Override
    public Dp_Result queryVoucherOfShop(Long shopId) {
        List<Voucher> vouchers = getBaseMapper().queryVoucherOfShop(shopId);
        return Dp_Result.ok(vouchers);
    }

    @Override
    @Transactional
    public void addSeckillVoucher(Voucher voucher) {
        save(voucher);
        SeckillVoucher seckillVoucher = new SeckillVoucher();
        seckillVoucher.setVoucherId(voucher.getId());
        seckillVoucher.setStock(voucher.getStock());
        seckillVoucher.setBeginTime(voucher.getBeginTime());
        seckillVoucher.setEndTime(voucher.getEndTime());
        seckillVoucherService.save(seckillVoucher);
        stringRedisTemplate.opsForValue().set(
                RedisConstants.SECKILL_STOCK_KEY + voucher.getId(),
                voucher.getStock().toString()
        );
    }

    @Override
    public Dp_Result subscribeVoucher(Long voucherId) {
        Long userId = currentUserId();
        if (userId == null) {
            return Dp_Result.fail("请先登录");
        }
        if (isPurchased(userId, voucherId)) {
            return Dp_Result.ok(2);
        }
        String key = RedisConstants.VOUCHER_SUBSCRIBE_KEY + userId;
        stringRedisTemplate.opsForHash().put(key, voucherId.toString(), "1");
        return Dp_Result.ok(true);
    }

    @Override
    public Dp_Result unsubscribeVoucher(Long voucherId) {
        Long userId = currentUserId();
        if (userId == null) {
            return Dp_Result.fail("请先登录");
        }
        String key = RedisConstants.VOUCHER_SUBSCRIBE_KEY + userId;
        stringRedisTemplate.opsForHash().delete(key, voucherId.toString());
        return Dp_Result.ok(true);
    }

    @Override
    public Dp_Result getSubscribeStatus(Long voucherId) {
        Long userId = currentUserId();
        if (userId == null) {
            return Dp_Result.fail("请先登录");
        }
        if (isPurchased(userId, voucherId)) {
            return Dp_Result.ok(2);
        }
        String key = RedisConstants.VOUCHER_SUBSCRIBE_KEY + userId;
        Object status = stringRedisTemplate.opsForHash().get(key, voucherId.toString());
        return Dp_Result.ok("1".equals(status) ? 1 : 0);
    }

    @Override
    public Dp_Result getSubscribeStatusBatch(List<Long> voucherIdList) {
        Long userId = currentUserId();
        if (userId == null) {
            return Dp_Result.fail("请先登录");
        }
        if (voucherIdList == null || voucherIdList.isEmpty()) {
            return Dp_Result.ok(Collections.emptyList());
        }

        Set<Long> purchasedVoucherIdSet = voucherOrderMapper.selectList(new LambdaQueryWrapper<VoucherOrder>()
                        .select(VoucherOrder::getVoucherId)
                        .eq(VoucherOrder::getUserId, userId)
                        .in(VoucherOrder::getVoucherId, voucherIdList))
                .stream()
                .map(VoucherOrder::getVoucherId)
                .collect(Collectors.toSet());

        String subscribeKey = RedisConstants.VOUCHER_SUBSCRIBE_KEY + userId;
        List<VoucherSubscribeStatusDTO> result = voucherIdList.stream()
                .map(voucherId -> {
                    if (purchasedVoucherIdSet.contains(voucherId)) {
                        return new VoucherSubscribeStatusDTO(voucherId, 2);
                    }
                    Object status = stringRedisTemplate.opsForHash().get(subscribeKey, voucherId.toString());
                    return new VoucherSubscribeStatusDTO(voucherId, "1".equals(status) ? 1 : 0);
                })
                .collect(Collectors.toList());

        return Dp_Result.ok(result);
    }

    private boolean isPurchased(Long userId, Long voucherId) {
        Long count = voucherOrderMapper.selectCount(new LambdaQueryWrapper<VoucherOrder>()
                .eq(VoucherOrder::getUserId, userId)
                .eq(VoucherOrder::getVoucherId, voucherId));
        return count != null && count > 0;
    }

    private Long currentUserId() {
        return UserHolder.getUser() == null ? null : UserHolder.getUser().getId();
    }
}
