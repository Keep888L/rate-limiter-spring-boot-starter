package com.github.zzb.ratelimiter;

import java.lang.annotation.*;

/**
 * 限流注解 - 支持方法级限流控制
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimit {
    
    /**
     * 限流器名称（唯一标识）
     */
    String name() default "";
    
    /**
     * 限流算法：TOKEN_BUCKET(令牌桶) / SLIDING_WINDOW(滑动窗口) / FIXED_WINDOW(固定窗口)
     */
    Algorithm algorithm() default Algorithm.TOKEN_BUCKET;
    
    /**
     * 时间窗口内允许的最大请求数
     */
    int limit() default 100;
    
    /**
     * 时间窗口（秒）
     */
    int window() default 1;
    
    /**
     * 是否启用分布式限流（需要 Redis）
     */
    boolean distributed() default false;
    
    /**
     * 限流后的提示信息
     */
    String message() default "请求过于频繁，请稍后再试";
    
    enum Algorithm {
        TOKEN_BUCKET,    // 令牌桶（适合突发流量）
        SLIDING_WINDOW,  // 滑动窗口（精确控制）
        FIXED_WINDOW     // 固定窗口（简单高效）
    }
}