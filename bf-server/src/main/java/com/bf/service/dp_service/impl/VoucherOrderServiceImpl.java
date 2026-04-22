package com.bf.service.dp_service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bf.constant.RedisConstants;
import com.bf.context.UserHolder;
import com.bf.entity.dp_entity.SeckillVoucher;
import com.bf.entity.dp_entity.VoucherOrder;
import com.bf.mapper.dp_mapper.VoucherOrderMapper;
import com.bf.result.Dp_Result;
import com.bf.service.dp_service.ISeckillVoucherService;
import com.bf.service.dp_service.IVoucherOrderService;
import com.bf.utils.RedisIdWorker;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class VoucherOrderServiceImpl extends ServiceImpl<VoucherOrderMapper, VoucherOrder> implements IVoucherOrderService {

    @Resource
    private ISeckillVoucherService seckillVoucherService;

    @Resource
    private RedisIdWorker redisIdWorker;

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    @Resource
    private RabbitTemplate rabbitTemplate;

    private static final DefaultRedisScript<Long> SECKILL_SCRIPT;

    static {
        SECKILL_SCRIPT = new DefaultRedisScript<>();
        SECKILL_SCRIPT.setLocation(new ClassPathResource("lua/seckill.lua"));
        SECKILL_SCRIPT.setResultType(Long.class);
    }

    @Override
    public Dp_Result issueSeckillAccessToken(Long voucherId) {
        Long userId = currentUserId();
        if (userId == null) {
            return Dp_Result.fail("请先登录");
        }

        SeckillVoucher voucher = seckillVoucherService.getById(voucherId);
        if (voucher == null) {
            return Dp_Result.fail("秒杀券不存在");
        }

        LocalDateTime now = LocalDateTime.now();
        if (voucher.getBeginTime() != null && voucher.getBeginTime().isAfter(now)) {
            return Dp_Result.fail("秒杀尚未开始");
        }
        if (voucher.getEndTime() != null && voucher.getEndTime().isBefore(now)) {
            return Dp_Result.fail("秒杀已结束");
        }

        String accessToken = UUID.randomUUID().toString().replace("-", "");
        String tokenKey = RedisConstants.SECKILL_TOKEN_KEY + voucherId + ":" + userId;
        stringRedisTemplate.opsForValue().set(
                tokenKey,
                accessToken,
                RedisConstants.SECKILL_TOKEN_TTL,
                TimeUnit.MINUTES
        );
        return Dp_Result.ok(accessToken);
    }

    @Override
    public Dp_Result seckillVoucher(Long voucherId, String accessToken) {
        Long userId = currentUserId();
        if (userId == null) {
            return Dp_Result.fail("请先登录");
        }
        if (accessToken == null || accessToken.isBlank()) {
            return Dp_Result.fail("秒杀令牌不能为空");
        }

        String tokenKey = RedisConstants.SECKILL_TOKEN_KEY + voucherId + ":" + userId;
        String tokenFromRedis = stringRedisTemplate.opsForValue().get(tokenKey);
        if (!Objects.equals(tokenFromRedis, accessToken)) {
            return Dp_Result.fail("秒杀令牌无效，请重试");
        }
        stringRedisTemplate.delete(tokenKey);

        // Redis 鍙兘琚竻鐞嗭紝缂撳瓨涓嶅瓨鍦ㄦ椂浠庢暟鎹簱鍥炲～搴撳瓨
        String stockKey = RedisConstants.SECKILL_STOCK_KEY + voucherId;
        if (!Boolean.TRUE.equals(stringRedisTemplate.hasKey(stockKey))) {
            SeckillVoucher seckillVoucher = seckillVoucherService.getById(voucherId);
            if (seckillVoucher == null) {
                return Dp_Result.fail("绉掓潃鍒镐笉瀛樺湪");
            }
            stringRedisTemplate.opsForValue().setIfAbsent(
                    stockKey,
                    String.valueOf(seckillVoucher.getStock())
            );
        }

        Long result;
        try {
            result = stringRedisTemplate.execute(
                    SECKILL_SCRIPT,
                    Collections.emptyList(),
                    voucherId.toString(),
                    userId.toString()
            );
        } catch (Exception e) {
            log.error("Lua脚本执行失败", e);
            return Dp_Result.fail("秒杀失败，请稍后重试");
        }

        if (result == null) {
            return Dp_Result.fail("秒杀失败，请稍后重试");
        }
        if (result != 0) {
            return Dp_Result.fail(result == 1 ? "库存不足" : "重复下单");
        }

        Long orderId = redisIdWorker.nextId("order");
        VoucherOrder voucherOrder = new VoucherOrder();
        voucherOrder.setId(orderId);
        voucherOrder.setUserId(userId);
        voucherOrder.setVoucherId(voucherId);
        try {
            rabbitTemplate.convertAndSend("seckill.direct", "seckill.order", voucherOrder);
        } catch (AmqpException e) {
            log.warn("RabbitMQ不可用，降级为同步下单. voucherId={}, userId={}", voucherId, userId, e);
            handleVoucherOrder(voucherOrder);
        }
        return Dp_Result.ok(orderId);
    }

    @Override
    public Dp_Result getSeckillOrderId(Long orderId) {
        Long userId = currentUserId();
        if (userId == null) {
            return Dp_Result.fail("请先登录");
        }
        VoucherOrder voucherOrder = this.getById(orderId);
        if (voucherOrder == null || !userId.equals(voucherOrder.getUserId())) {
            return Dp_Result.ok();
        }
        return Dp_Result.ok(voucherOrder.getId());
    }

    @Override
    public Dp_Result getSeckillOrderIdByVoucherId(Long voucherId) {
        Long userId = currentUserId();
        if (userId == null) {
            return Dp_Result.fail("请先登录");
        }
        VoucherOrder voucherOrder = this.getOne(new LambdaQueryWrapper<VoucherOrder>()
                .eq(VoucherOrder::getUserId, userId)
                .eq(VoucherOrder::getVoucherId, voucherId)
                .orderByDesc(VoucherOrder::getCreateTime)
                .last("limit 1"));
        if (voucherOrder == null) {
            return Dp_Result.ok();
        }
        return Dp_Result.ok(voucherOrder.getId());
    }

    @Transactional
    @Override
    public Dp_Result cancelVoucherOrder(Long voucherId) {
        Long userId = currentUserId();
        if (userId == null) {
            return Dp_Result.fail("请先登录");
        }

        VoucherOrder voucherOrder = this.getOne(new LambdaQueryWrapper<VoucherOrder>()
                .eq(VoucherOrder::getUserId, userId)
                .eq(VoucherOrder::getVoucherId, voucherId)
                .orderByDesc(VoucherOrder::getCreateTime)
                .last("limit 1"));
        if (voucherOrder == null) {
            return Dp_Result.ok(false);
        }

        boolean removed = this.removeById(voucherOrder.getId());
        if (!removed) {
            return Dp_Result.ok(false);
        }

        boolean updated = seckillVoucherService.update(new LambdaUpdateWrapper<SeckillVoucher>()
                .eq(SeckillVoucher::getVoucherId, voucherId)
                .setSql("stock = stock + 1"));
        if (!updated) {
            throw new RuntimeException("取消失败，库存回滚失败");
        }

        stringRedisTemplate.opsForValue().increment(RedisConstants.SECKILL_STOCK_KEY + voucherId);
        stringRedisTemplate.opsForSet().remove(RedisConstants.SECKILL_ORDER_KEY + voucherId, userId.toString());
        return Dp_Result.ok(true);
    }

    @Transactional
    public void handleVoucherOrder(VoucherOrder voucherOrder) {
        Long userId = voucherOrder.getUserId();
        Long voucherId = voucherOrder.getVoucherId();

        int count = (int) this.count(new LambdaQueryWrapper<VoucherOrder>()
                .eq(VoucherOrder::getUserId, userId)
                .eq(VoucherOrder::getVoucherId, voucherId));
        if (count > 0) {
            log.info("重复下单 userId: {}, voucherId: {}", userId, voucherId);
            return;
        }

        boolean updated = seckillVoucherService.update(new LambdaUpdateWrapper<SeckillVoucher>()
                .eq(SeckillVoucher::getVoucherId, voucherId)
                .gt(SeckillVoucher::getStock, 0)
                .setSql("stock = stock - 1"));
        if (!updated) {
            throw new RuntimeException("秒杀券扣减失败");
        }

        boolean saved = this.save(voucherOrder);
        if (!saved) {
            throw new RuntimeException("创建秒杀订单失败");
        }
    }

    private Long currentUserId() {
        return UserHolder.getUser() == null ? null : UserHolder.getUser().getId();
    }
}
