package com.bf.constant;

public class RedisConstants {
    /**
     * 订单号前缀
     */
    public static final String ORDER_KEY="User:order";
    /**
     * 菜品号前缀
     */
    public static final String DISH_KEY="User:dish";
    /**
     * 解决缓存返回空列表的穿透过期时间
     */
    public static final Long CACHE_NULL_TTL=20L;
    /**
     * 解决缓存返回正常数据的穿透过期时间
     */
     public static final Long CACHE_ENTRY_TTL=30L;
     /**
      * 套餐号前缀
      */
     public static final String SET_MEAL_KEY="User:set_meal";
     /**
      * 订单催单键前缀
      */
     public static final String ORDER_REMINDER_KEY="Order:Reminder:";
     /**
      * 订单催单键过期时间 (5 分钟)
      */
     public static final Long ORDER_REMINDER_TTL=300L; // 单位：秒

    //下面是dp的常量
    public static final String LOGIN_CODE_KEY = "login:code:";
    public static final Long LOGIN_CODE_TTL = 2L;
    public static final String LOGIN_USER_KEY = "login:token:";
    public static final Long LOGIN_USER_TTL = 36000L;

    public static final Long dp_CACHE_NULL_TTL = 2L;

    public static final Long CACHE_SHOP_TTL = 30L;
    public static final String CACHE_SHOP_KEY = "cache:shop:";
    public static final Long CACHE_SHOP_TYPE_TTL=36000L;
    public static final String CACHE_SHOP_TYPE_KEY = "cache:shop:type:";

    public static final String LOCK_SHOP_KEY = "lock:shop:";
    public static final Long LOCK_SHOP_TTL = 10L;
     public static final String SECKILL_VOUCHER_ORDER =  "order";
     public static final String SECKILL_STOCK_KEY = "seckill:stock:";
     public static final String SECKILL_ORDER_KEY = "seckill:order:";
     public static final String SECKILL_TOKEN_KEY = "seckill:token:";
     public static final Long SECKILL_TOKEN_TTL = 2L;
     public static final String VOUCHER_SUBSCRIBE_KEY = "voucher:subscribe:";
     public static final String BLOG_LIKED_KEY = "blog:liked:";
    public static final String FEED_KEY = "feed:user:";
    public static final String SHOP_GEO_KEY = "shop:geo:";
    public static final String USER_SIGN_KEY = "sign:";
    public static final String FOLLOW_KEY = "follow:user:";


}
