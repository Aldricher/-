package com.bf.advisor;

import jakarta.annotation.PreDestroy;
import org.springframework.ai.chat.client.advisor.api.AdvisedRequest;
import org.springframework.ai.chat.client.advisor.api.AdvisedResponse;
import org.springframework.ai.chat.client.advisor.api.StreamAroundAdvisor;
import org.springframework.ai.chat.client.advisor.api.StreamAroundAdvisorChain;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.LongAdder;


/**
 * 高并发限流 Advisor
 *
 * 设计要点：
 *  1. LongAdder 替代 AtomicLong —— 分段累加减少 CAS 竞争，高并发写入吞吐更高
 *  2. volatile windowStart 保证时间窗口对所有线程可见
 *  3. synchronized 只在窗口重置时使用（double-check），粒度极小
 *  4. 定时清理过期 Bucket，防止内存泄漏
 *  5. getOrder() = MIN_VALUE，最先执行，在记忆/RAG Advisor 之前拦截
 */
public class RateLimitAdvisor implements StreamAroundAdvisor {

    private final int maxRequests;
    private final long windowMillis;

    // 每个 sessionId 对应一个计数桶
    private final ConcurrentHashMap<String, Bucket> buckets = new ConcurrentHashMap<>();

    // 守护线程定时清理过期 Bucket 用单线程
    private final ScheduledExecutorService cleaner = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "rate-limit-cleaner");
        t.setDaemon(true);//设置守护线程
        return t;
    });

    public RateLimitAdvisor(int maxRequests, long windowMillis) {
        this.maxRequests = maxRequests;
        this.windowMillis = windowMillis;
        cleaner.scheduleAtFixedRate(
                this::cleanExpired, //执行的任务
                windowMillis, //初始延迟
                windowMillis, //周期
                TimeUnit.MILLISECONDS
        );
    }

    @Override
    public Flux<AdvisedResponse> aroundStream(AdvisedRequest request, StreamAroundAdvisorChain chain) {
        // 获取当前会话的 sessionId
        String sessionId = (String) request.advisorParams()
                .getOrDefault("chat_memory_conversation_id", "anonymous");

        // computeIfAbsent 是原子操作，高并发下不会重复创建 Bucket
//        “根据sessionId从buckets这个 Map 里找对应的Bucket（计数桶）：
//        如果找到了，直接返回这个 Bucket；
//        如果没找到，就新建一个 Bucket，存入 Map 后再返回。”
        Bucket bucket = buckets.computeIfAbsent(sessionId, k -> new Bucket());
        bucket.checkAndIncrement();

        return chain.nextAroundStream(request);
    }

    @Override
    public String getName() {
        return "RateLimitAdvisor";
    }

    @Override
    public int getOrder() {
        return Integer.MIN_VALUE;
    }

    @PreDestroy
    public void destroy() {
        cleaner.shutdown();
    }

    // 清理超过 2 个窗口周期未活动的 Bucket
    private void cleanExpired() {
        long now = System.currentTimeMillis();
        buckets.entrySet().removeIf(e -> now - e.getValue().windowStart > windowMillis * 2);
    }

    /**
     * 单个 session 的计数桶
     *
     * LongAdder vs AtomicLong：
     *   高并发写多读少时，LongAdder 内部分段（Striped64），
     *   每个线程优先更新自己的 cell，最后 sum() 汇总，
     *   比 AtomicLong 的单点 CAS 竞争小得多。
     */
    // 1. 定义Bucket为RateLimitAdvisor的私有内部类
// 作用：每个Bucket对应一个用户（sessionId），封装该用户的限流计数和时间窗口
    private class Bucket {
        // 2. 声明LongAdder类型的计数器（核心）
        // LongAdder：高并发下比AtomicLong性能更好的累加器，内部分段存储减少CAS竞争
        private final LongAdder counter = new LongAdder();

        // 3. 声明volatile修饰的窗口起始时间
        // volatile作用：保证windowStart的修改对所有线程立即可见，避免多线程数据不一致
        // 初始值：创建Bucket时的当前时间（即用户第一次请求的时间）
        private volatile long windowStart = System.currentTimeMillis();

        // 4. 核心方法：检查请求次数并累加计数（限流的核心逻辑）
        void checkAndIncrement() {
            // 5. 获取当前系统时间（毫秒），作为判断时间窗口的基准
            long now = System.currentTimeMillis();

            // 6. 第一层检查：判断当前时间是否超出限流窗口（比如超过1分钟）
            // 举例：windowMillis=60000（1分钟），如果now - windowStart > 60000，说明窗口过期
            if (now - windowStart > windowMillis) {
                // 7. 加锁：synchronized(this)锁定当前Bucket对象
                // 作用：保证同一时间只有一个线程能执行窗口重置操作，避免多线程重复重置
                // 锁粒度：仅锁定当前用户的Bucket，不影响其他用户，性能高
                synchronized (this) {
                    // 8. 第二层检查（double-check）：再次判断窗口是否过期
                    // 原因：多线程场景下，可能有线程在等待锁时，窗口已经被其他线程重置了
                    // 比如：线程A先进入锁并重置窗口，线程B拿到锁后发现窗口已更新，就不会重复重置
                    if (now - windowStart > windowMillis) {
                        // 9. 重置计数器：将当前用户的请求计数清零
                        counter.reset();
                        // 10. 更新窗口起始时间为当前时间，开启新的限流窗口
                        windowStart = now;
                    }
                }
            }

            // 11. 累加计数：当前请求次数+1
            // LongAdder的increment()是原子操作，高并发下无锁，性能远高于AtomicLong.incrementAndGet()
            counter.increment();

            // 12. 获取当前总计数：sum()会汇总LongAdder所有分段的计数，得到最终请求次数
            // 注意：sum()是近似值（高并发下可能有极微小误差），但限流场景完全可接受
            long count = counter.sum();

            // 13. 判断是否超过限流阈值（比如maxRequests=10）
            if (count > maxRequests) {
                // 14. 计数回退：如果超限，把刚才加的1减回去
                // 原因：避免计数永远增长（比如用户超限后，计数一直停在11，下次窗口内第一个请求就又超限）
                counter.decrement();
                // 15. 抛出运行时异常，拦截当前请求
                // 异常信息：友好提示用户限流规则（比如“每60秒最多10次”）
                throw new RuntimeException(
                        String.format("请求过于频繁，每 %d 秒最多 %d 次，请稍后再试",
                                windowMillis / 1000, maxRequests));
            }
        }
    }
}
