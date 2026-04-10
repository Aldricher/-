--参数列表
--1.优惠券id
local voucherId = ARGV[1]
--2 用户id
local userId = ARGV[2]
--3.库存key
local stockKey = 'seckill:stock:' .. voucherId
--4.订单id
local orderKey = 'seckill:order:' .. voucherId
--5.判断库存是否充足
local stock =redis.call('get',stockKey)
if(tonumber(stock)<=0) then
    return 1
end
-- 判断用户是否下单
local isOrder = redis.call('sismember',orderKey,userId)
if(isOrder==1) then
    --用户已下单 返回2
    return 2
end
--扣减库存
redis.call('incrby',stockKey,-1)
--下单
redis.call('sadd',orderKey,userId)
return 0
