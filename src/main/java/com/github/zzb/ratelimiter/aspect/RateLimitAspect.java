package com.github.zzb.ratelimiter.aspect;

import com.github.zzb.ratelimiter.RateLimit;
import com.github.zzb.ratelimiter.algorithm.FixedWindow;
import com.github.zzb.ratelimiter.algorithm.SlidingWindow;
import com.github.zzb.ratelimiter.algorithm.TokenBucket;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * 限流切面 - 拦截 @RateLimit 注解的方法
 */
@Aspect
@Component
public class RateLimitAspect {
    
    private final TokenBucket tokenBucket;
    private final SlidingWindow slidingWindow;
    private final FixedWindow fixedWindow;
    
    public RateLimitAspect() {
        // 初始化算法实例（实际应从配置读取）
        this.tokenBucket = new TokenBucket(100, 10);  // 容量100，每秒填充10个
        this.slidingWindow = new SlidingWindow(100, 1); // 1秒内最多100次
        this.fixedWindow = new FixedWindow(100, 1);    // 1秒内最多100次
    }
    
    @Around("@annotation(rateLimit)")
    public Object around(ProceedingJoinPoint joinPoint, RateLimit rateLimit) throws Throwable {
        String key = buildKey(rateLimit, joinPoint);
        
        boolean allowed = false;
        switch (rateLimit.algorithm()) {
            case TOKEN_BUCKET:
                allowed = tokenBucket.tryAcquire(key);
                break;
            case SLIDING_WINDOW:
                allowed = slidingWindow.tryAcquire(key);
                break;
            case FIXED_WINDOW:
                allowed = fixedWindow.tryAcquire(key);
                break;
        }
        
        if (!allowed) {
            throw new RuntimeException(rateLimit.message());
        }
        
        return joinPoint.proceed();
    }
    
    /**
     * 构建限流 Key
     */
    private String buildKey(RateLimit rateLimit, ProceedingJoinPoint joinPoint) {
        if (!rateLimit.name().isEmpty()) {
            return rateLimit.name();
        }
        
        // 默认使用 方法签名 + IP（简化版，实际应从 RequestContext 获取 IP）
        String methodName = joinPoint.getSignature().toLongString();
        return methodName;
    }
}