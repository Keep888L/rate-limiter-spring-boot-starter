package com.github.zzb.ratelimiter.algorithm;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 令牌桶算法实现
 * 原理：以固定速率向桶中添加令牌，请求时尝试获取令牌
 * 优点：允许突发流量，平滑限流
 */
public class TokenBucket {
    
    private final long capacity;           // 桶容量
    private final long refillRate;         // 每秒填充速率
    private final AtomicLong lastRefillTime;  // 上次填充时间
    private final ConcurrentHashMap<String, BucketState> buckets;
    
    public TokenBucket(long capacity, long refillRate) {
        this.capacity = capacity;
        this.refillRate = refillRate;
        this.lastRefillTime = new AtomicLong(System.currentTimeMillis());
        this.buckets = new ConcurrentHashMap<>();
    }
    
    /**
     * 尝试获取令牌
     * @param key 限流标识（如 IP、用户ID）
     * @return 是否允许请求
     */
    public boolean tryAcquire(String key) {
        BucketState state = buckets.computeIfAbsent(key, k -> new BucketState(capacity));
        refillTokens(state);
        return state.tokens.getAndDecrement() > 0;
    }
    
    /**
     * 补充令牌（基于时间流逝计算）
     */
    private void refillTokens(BucketState state) {
        long now = System.currentTimeMillis();
        long timeElapsed = now - state.lastRefillTime.get();
        
        if (timeElapsed > 0) {
            long tokensToAdd = (timeElapsed / 1000) * refillRate;
            long newTokens = Math.min(capacity, state.tokens.get() + tokensToAdd);
            state.tokens.set(newTokens);
            state.lastRefillTime.set(now);
        }
    }
    
    /**
     * 桶状态（每个 key 独立）
     */
    private static class BucketState {
        AtomicLong tokens;
        AtomicLong lastRefillTime;
        
        BucketState(long initialTokens) {
            this.tokens = new AtomicLong(initialTokens);
            this.lastRefillTime = new AtomicLong(System.currentTimeMillis());
        }
    }
}