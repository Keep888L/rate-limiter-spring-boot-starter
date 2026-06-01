package com.github.zzb.ratelimiter;

import com.github.zzb.ratelimiter.algorithm.FixedWindow;
import com.github.zzb.ratelimiter.algorithm.SlidingWindow;
import com.github.zzb.ratelimiter.algorithm.TokenBucket;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import static org.junit.Assert.*;

@RunWith(SpringRunner.class)
@SpringBootTest
public class RateLimiterTest {
    
    @Autowired(required = false)
    private TokenBucket tokenBucket;
    
    @Autowired(required = false)
    private SlidingWindow slidingWindow;
    
    @Autowired(required = false)
    private FixedWindow fixedWindow;
    
    @Test
    public void testTokenBucket() {
        TokenBucket bucket = new TokenBucket(10, 5);
        
        // 前10次应该成功
        for (int i = 0; i < 10; i++) {
            assertTrue(bucket.tryAcquire("test-key"));
        }
        
        // 第11次应该失败
        assertFalse(bucket.tryAcquire("test-key"));
    }
    
    @Test
    public void testSlidingWindow() {
        SlidingWindow window = new SlidingWindow(5, 1);
        
        // 前5次应该成功
        for (int i = 0; i < 5; i++) {
            assertTrue(window.tryAcquire("test-key"));
        }
        
        // 第6次应该失败
        assertFalse(window.tryAcquire("test-key"));
    }
    
    @Test
    public void testFixedWindow() {
        FixedWindow window = new FixedWindow(5, 1);
        
        // 前5次应该成功
        for (int i = 0; i < 5; i++) {
            assertTrue(window.tryAcquire("test-key"));
        }
        
        // 第6次应该失败
        assertFalse(window.tryAcquire("test-key"));
    }
}