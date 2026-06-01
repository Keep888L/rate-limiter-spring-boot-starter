package com.github.zzb.ratelimiter.algorithm;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.LinkedBlockingDeque;

/**
 * 滑动窗口算法实现
 * 原理：维护一个时间窗口内的请求时间戳队列
 * 优点：比固定窗口更精确，避免边界突发问题
 */
public class SlidingWindow {
    
    private final int maxRequests;         // 最大请求数
    private final long windowSizeMs;      // 窗口大小（毫秒）
    private final ConcurrentHashMap<String, LinkedBlockingDeque<Long>> windows;
    
    public SlidingWindow(int maxRequests, int windowSeconds) {
        this.maxRequests = maxRequests;
        this.windowSizeMs = windowSeconds * 1000L;
        this.windows = new ConcurrentHashMap<>();
    }
    
    /**
     * 尝试获取许可
     * @param key 限流标识
     * @return 是否允许请求
     */
    public boolean tryAcquire(String key) {
        LinkedBlockingDeque<Long> window = windows.computeIfAbsent(key, 
            k -> new LinkedBlockingDeque<>());
        
        synchronized (window) {
            long now = System.currentTimeMillis();
            long windowStart = now - windowSizeMs;
            
            // 移除过期的时间戳
            while (!window.isEmpty() && window.peekFirst() < windowStart) {
                window.pollFirst();
            }
            
            // 检查是否超过限制
            if (window.size() < maxRequests) {
                window.addLast(now);
                return true;
            }
            return false;
        }
    }
}