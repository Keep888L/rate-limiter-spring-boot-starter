package com.github.zzb.ratelimiter.algorithm;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 固定窗口算法实现
 * 原理：在固定时间窗口内计数，窗口结束后重置
 * 优点：实现简单，内存占用小
 * 缺点：窗口边界可能产生 2 倍流量突发
 */
public class FixedWindow {
    
    private final int maxRequests;        // 最大请求数
    private final long windowSizeMs;      // 窗口大小（毫秒）
    private final ConcurrentHashMap<String, WindowState> windows;
    
    public FixedWindow(int maxRequests, int windowSeconds) {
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
        long now = System.currentTimeMillis();
        WindowState state = windows.computeIfAbsent(key, k -> new WindowState(now, new AtomicLong(0)));
        
        synchronized (state) {
            // 检查是否进入新窗口
            if (now - state.windowStart.get() > windowSizeMs) {
                state.windowStart.set(now);
                state.counter.set(0);
            }
            
            // 检查是否超过限制
            if (state.counter.get() < maxRequests) {
                state.counter.incrementAndGet();
                return true;
            }
            return false;
        }
    }
    
    /**
     * 窗口状态
     */
    private static class WindowState {
        AtomicLong windowStart;  // 窗口开始时间
        AtomicLong counter;      // 当前窗口请求计数
        
        WindowState(long windowStart, AtomicLong counter) {
            this.windowStart = new AtomicLong(windowStart);
            this.counter = counter;
        }
    }
}