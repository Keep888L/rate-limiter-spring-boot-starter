# Rate Limiter Spring Boot Starter

[![Maven Central](https://img.shields.io/maven-central/v/com.github.zzb/rate-limiter-spring-boot-starter)](https://search.maven.org/artifact/com.github.zzb/rate-limiter-spring-boot-starter)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue)](LICENSE)

轻量级限流组件，提供多种限流算法和注解驱动的使用方式，适用于 Spring Boot 应用。

## ✨ 特性

- ✅ **多种限流算法**：令牌桶、滑动窗口、固定窗口
- ✅ **注解驱动**：通过 `@RateLimit` 注解快速接入
- ✅ **分布式支持**：集成 Redis 实现集群限流
- ✅ **灵活配置**：支持方法级、IP 级、用户级限流
- ✅ **低侵入**：基于 Spring AOP，对业务代码无侵入

## 📦 快速开始

### 1. 添加依赖

```xml
<dependency>
    <groupId>com.github.zzb</groupId>
    <artifactId>rate-limiter-spring-boot-starter</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 2. 使用注解

```java
@RestController
public class ApiController {
    
    @GetMapping("/api/data")
    @RateLimit(limit = 10, window = 1, algorithm = RateLimit.Algorithm.TOKEN_BUCKET)
    public String getData() {
        return "Hello World";
    }
}
```

### 3. 配置（可选）

```yaml
# application.yml
rate-limiter:
  enabled: true
  redis:
    host: localhost
    port: 6379
```

## 🎯 限流算法对比

| 算法 | 优点 | 缺点 | 适用场景 |
|------|------|------|----------|
| 令牌桶 | 允许突发流量，平滑限流 | 实现稍复杂 | API 网关、秒杀 |
| 滑动窗口 | 精确控制，无边界问题 | 内存占用较高 | 精准限流场景 |
| 固定窗口 | 简单高效 | 边界突发问题 | 简单限流需求 |

## 📚 使用示例

### 示例 1：接口限流

```java
@RateLimit(name = "api.login", limit = 5, window = 60)
@PostMapping("/login")
public ResponseEntity<?> login(@RequestBody LoginRequest req) {
    // 60秒内最多5次登录尝试
}
```

### 示例 2：分布式限流

```java
@RateLimit(
    limit = 1000, 
    window = 60, 
    distributed = true,
    message = "全局限流：每分钟最多1000次请求"
)
@GetMapping("/api/resource")
public String getResource() {
    return "resource";
}
```

## 🏗️ 项目结构

```
src/main/java/com/github/zzb/ratelimiter/
├── annotation/          # 限流注解
├── algorithm/            # 限流算法实现
│   ├── TokenBucket.java
│   ├── SlidingWindow.java
│   └── FixedWindow.java
├── aspect/              # AOP 切面
├── config/              # 自动配置
└── properties/          # 配置属性
```

## 🧪 测试

```bash
mvn test
```

## 📄 许可证

Apache License 2.0

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！

## ✍️ 作者

**zzb** - Backend Developer

- GitHub: [@zzb](https://github.com/zzb)
- Email: zzb@example.com

---

⭐ 如果这个项目对你有帮助，欢迎 Star！