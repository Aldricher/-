package com.bf.service.dp_service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.bf.result.Dp_Result;
import com.bf.entity.dp_entity.SeckillVoucher;
import com.bf.entity.dp_entity.VoucherOrder;
import com.bf.mapper.dp_mapper.VoucherOrderMapper;
import com.bf.service.dp_service.ISeckillVoucherService;
import com.bf.service.dp_service.IVoucherOrderService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bf.context.UserHolder;
import com.bf.utils.RedisIdWorker;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RedissonClient;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;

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
    private RedissonClient redissonClient;

    @Resource
    private RabbitTemplate rabbitTemplate ;

    //加载lua脚本
    private static final DefaultRedisScript<Long> SECKILL_SCRIPT;
    static {
        SECKILL_SCRIPT = new DefaultRedisScript<>();
        SECKILL_SCRIPT.setLocation(new ClassPathResource("lua/seckill.lua"));
        SECKILL_SCRIPT.setResultType(Long.class);
    }
    /**
     * 处理订单
     * @param voucherOrder
     */
    @Transactional
    public void handleVoucherOrder(VoucherOrder voucherOrder) {
        //5.1得到userid
        Long userId = voucherOrder.getUserId();
        Long voucherId = voucherOrder.getVoucherId();
        //5.2 根据优惠卷id 和用户id查询订单
        int count = (int) this.count(new LambdaQueryWrapper<VoucherOrder>()
                .eq(VoucherOrder::getUserId, userId)
                .eq(VoucherOrder::getVoucherId, voucherId));
        //5.3 判断是否存在订单
        if(count>0){
            log.info("用户已下过订单, userId: {}, voucherId: {}", userId, voucherId);
            return;
        }
        // 5、秒杀券合法，则秒杀券抢购成功，秒杀券库存数量减一
        boolean flag = seckillVoucherService.update(new LambdaUpdateWrapper<SeckillVoucher>()
                .eq(SeckillVoucher::getVoucherId, voucherId)
                .gt(SeckillVoucher::getStock, 0)
                .setSql("stock = stock -1"));
        if (!flag){
            throw new RuntimeException("秒杀券扣减失败");
        }
        // 存在就返回异常
        // 6、秒杀成功，创建对应的订单，并保存到数据库
        flag = this.save(voucherOrder);
        if (!flag){
            throw new RuntimeException("创建秒杀券订单失败");
        }
    }
    /**
     * 抢购秒杀券
     *
     * @param voucherId
     * @return
     */
    @Transactional
    @Override
    public Dp_Result seckillVoucher(Long voucherId) {
        // 1、执行Lua脚本，判断用户是否具有秒杀资格
        Long result = null;
        try {
            result = stringRedisTemplate.execute(
                    SECKILL_SCRIPT,
                    Collections.emptyList(),
                    voucherId.toString(),
                    UserHolder.getUser().getId().toString()
            );
        } catch (Exception e) {
            log.error("Lua脚本执行失败");
            throw new RuntimeException(e);
        }
        //判断库存是否充足
        if(result!=0){
            return Dp_Result.fail(result==1?"库存不足":"重复下单");
        }
        // 有购买资格 将优惠卷id 用户id 和订单id 存入阻塞队列
        Long orderId = redisIdWorker.nextId("order");
        //存入阻塞队列
        VoucherOrder voucherOrder = new VoucherOrder();
        voucherOrder.setId(orderId);
        voucherOrder.setUserId(UserHolder.getUser().getId());
        voucherOrder.setVoucherId(voucherId);
//        orderTasks.add(voucherOrder);
        // 发送消息到MQ
        rabbitTemplate.convertAndSend("seckill.direct","seckill.order",voucherOrder);
        // 索取锁成功，创建代理对象，使用代理对象调用第三方事务方法， 防止事务失效
//        IVoucherOrderService proxy = (IVoucherOrderService) AopContext.currentProxy();
//        this.proxy = proxy;
        return Dp_Result.ok(orderId);
    }
//    /**
//     * 创建秒杀券订单
//     * @return
//     */
//    @Transactional
//    @Override
//    public void createVoucherOrder(VoucherOrder voucherOrder) {
//        //5.2 根据优惠卷id 和用户id查询订单
//        int count = (int) this.count(new LambdaQueryWrapper<VoucherOrder>()
//                .eq(VoucherOrder::getUserId, voucherOrder.getUserId())
//                .eq(VoucherOrder::getVoucherId, voucherOrder.getVoucherId()));
//        //5.3 判断是否存在订单
//        if(count>0){
//            log.info("用户已下过订单, userId: {}, voucherId: {}", voucherOrder.getUserId(), voucherOrder.getVoucherId());
//            return;
//        }
//        // 5、秒杀券合法，则秒杀券抢购成功，秒杀券库存数量减一
//        boolean flag = seckillVoucherService.update(new LambdaUpdateWrapper<SeckillVoucher>()
//                .eq(SeckillVoucher::getVoucherId, voucherOrder.getVoucherId())
//                .gt(SeckillVoucher::getStock, 0)
//                .setSql("stock = stock -1"));
//        if (!flag){
//            throw new RuntimeException("秒杀券扣减失败");
//        }
//        // 存在就返回异常
//        // 6、秒杀成功，创建对应的订单，并保存到数据库
//        flag = this.save(voucherOrder);
//        if (!flag){
//            throw new RuntimeException("创建秒杀券订单失败");
//        }
//
//    }



//    /**
//     * 抢购秒杀券
//     *
//     * @param voucherId
//     * @return
//     */
//    @Transactional
//    @Override
//    public Dp_Result seckillVoucher(Long voucherId) {
//            // 1、查询秒杀券
//            SeckillVoucher voucher = seckillVoucherService.getById(voucherId);
//            // 2、判断秒杀券是否合法
//            if (voucher.getBeginTime().isAfter(LocalDateTime.now())) {
//                // 秒杀券的开始时间在当前时间之后
//                return Dp_Result.fail("秒杀尚未开始");
//            }
//            if (voucher.getEndTime().isBefore(LocalDateTime.now())) {
//                // 秒杀券的结束时间在当前时间之前
//                return Dp_Result.fail("秒杀已结束");
//            }
//            if (voucher.getStock() < 1) {
//                return Dp_Result.fail("秒杀券已抢空");
//            }
//            //5.1得到userid
//            Long userId = UserHolder.getUser().getId();
//            //创建订单 使用分布式锁 锁超时释放出现的超卖问题
////            SimpleRedisLock lock = new SimpleRedisLock( "order:"+userId+voucherId,stringRedisTemplate);
//            RLock lock = redissonClient.getLock(SECKILL_VOUCHER_ORDER + userId + voucherId);
//            //尝试获取锁
//            boolean isLock = lock.tryLock();
//            if (!isLock){
//                return Dp_Result.fail("订单已存在");
//            }
//            try {
//                // 创建代理对象，使用代理对象调用第三方事务方法， 防止事务失效
//                IVoucherOrderService proxy = (IVoucherOrderService) AopContext.currentProxy();
//                return proxy.createVoucherOrder(userId, voucherId);
//            }
//            finally {
//                // 释放锁
//                lock.unlock();
//            }
//    //        synchronized (userId.toString().intern())
//    //        {
//    //            // 创建代理对象，使用代理对象调用第三方事务方法， 防止事务失效
//    //            IVoucherOrderService proxy = (IVoucherOrderService) AopContext.currentProxy();
//    //            return proxy.createVoucherOrder(userId, voucherId);
//    //        }
//        }
//    /**
//     * 创建秒杀券订单
//     * @param userId
//     * @param voucherId
//     * @return
//     */
//    @Transactional
//    @Override
//    public Dp_Result createVoucherOrder(Long userId, Long voucherId) {
//        //5.2 根据优惠卷id 和用户id查询订单
//        int count = (int) this.count(new LambdaQueryWrapper<VoucherOrder>()
//                .eq(VoucherOrder::getUserId, userId));
//        //5.3 判断是否存在订单
//        if(count>0){
//            return Dp_Result.fail("用户已下过订单");
//        }
//        // 5、秒杀券合法，则秒杀券抢购成功，秒杀券库存数量减一
//        boolean flag = seckillVoucherService.update(new LambdaUpdateWrapper<SeckillVoucher>()
//                .eq(SeckillVoucher::getVoucherId, voucherId)
//                .gt(SeckillVoucher::getStock, 0)
//                .setSql("stock = stock -1"));
//        if (!flag){
//            throw new RuntimeException("秒杀券扣减失败");
//        }
//        // 存在就返回异常
//        // 6、秒杀成功，创建对应的订单，并保存到数据库
//        VoucherOrder voucherOrder = new VoucherOrder();
//        long orderId = redisIdWorker.nextId(SECKILL_VOUCHER_ORDER);
//        voucherOrder.setId(orderId);
//        voucherOrder.setUserId(userId);
//        voucherOrder.setVoucherId(voucherOrder.getId());
//        flag = this.save(voucherOrder);
//        if (!flag){
//            throw new RuntimeException("创建秒杀券订单失败");
//        }
//        // 返回订单id
//        return Dp_Result.ok(orderId);
//    }
}

