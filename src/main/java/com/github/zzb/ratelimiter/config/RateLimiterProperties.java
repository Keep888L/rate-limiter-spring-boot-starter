package com.github.zzb.ratelimiter.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 限流配置属性
 */
@ConfigurationProperties(prefix = "rate-limiter")
public class RateLimiterProperties {
    
    /**
     * 是否启用限流（默认 true）
     */
    private boolean enabled = true;
    
    /**
     * 默认限流算法
     */
    private String defaultAlgorithm = "TOKEN_BUCKET";
    
    /**
     * Redis 配置（分布式限流）
     */
    private RedisConfig redis = new RedisConfig();
    
    public static class RedisConfig {
        private String host = "localhost";
        private int port = 6379;
        private String password;
        private int database = 0;
        
        // Getters and Setters
        public String getHost() { return host; }
        public void setHost(String host) { this.host = host; }
        
        public int getPort() { return port; }
        public void setPort(int port) { this.port = port; }
        
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        
        public int getDatabase() { return database; }
        public void setDatabase(int database) { this.database = database; }
    }
    
    // Getters and Setters
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    
    public String getDefaultAlgorithm() { return defaultAlgorithm; }
    public void setDefaultAlgorithm(String defaultAlgorithm) { this.defaultAlgorithm = defaultAlgorithm; }
    
    public RedisConfig getRedis() { return redis; }
    public void setRedis(RedisConfig redis) { this.redis = redis; }
}