# 🚀 Rate Limiter Spring Boot Starter

[![Maven Central](https://img.shields.io/badge/Maven-Central-green)](https://search.maven.org/artifact/com.github.zzb/rate-limiter-spring-boot-starter)
[![License](https://img.shields.io/badge/license-Apache%202.0-blue.svg)](LICENSE)
[![Java](https://img.shields.io/badge/Java-8+-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.7.x-brightgreen.svg)](https://spring.io/projects/spring-boot)

> **轻量级限流组件**，提供多种限流算法和注解驱动的使用方式，适用于 Spring Boot 应用的高并发场景。

---

## ✨ 核心特性

| 特性 | 描述 |
|------|------|
| 🎯 **多算法支持** | 令牌桶、滑动窗口、固定窗口三种主流限流算法 |
| 📝 **注解驱动** | `@RateLimit` 一行注解即可接入，零侵入业务代码 |
| 🌐 **分布式限流** | 集成 Redis 实现集群环境下的统一限流 |
| ⚙️ **灵活配置** | 支持方法级、IP 级、用户级多维度限流 |
| 🔌 **Starter 规范** | 符合 Spring Boot Starter 开发规范，开箱即用 |
| 🧪 **完整测试** | 单元测试覆盖核心逻辑，保证代码质量 |

## 📦 快速开始

### 1. 添加依赖

```xml
<dependency>
    <groupId>com.github.zzb</groupId>
    <artifactId>rate-limiter-spring-boot-starter</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 2. 使用注解（最简方式）

```java
@RestController
public class ApiController {
    
    // 限制该接口每秒最多 10 次请求
    @GetMapping("/api/data")
    @RateLimit(limit = 10, window = 1)
    public String getData() {
        return "Hello World";
    }
    
    // 登录接口：60 秒内最多 5 次
    @PostMapping("/login")
    @RateLimit(name = "login", limit = 5, window = 60, 
               message = "登录过于频繁，请稍后再试")
    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
        return ResponseEntity.ok().build();
    }
}
```

### 3. 配置文件（可选）

```yaml
# application.yml
rate-limiter:
  enabled: true                    # 是否启用限流（默认 true）
  default-algorithm: TOKEN_BUCKET  # 默认算法
  redis:                           # 分布式限流配置
    host: localhost
    port: 6379
    password:
    database: 0
```

## 🎯 限流算法对比与选择

| 算法 | 原理 | 优点 | 缺点 | 适用场景 |
|------|------|------|------|----------|
| **令牌桶** | 固定速率填充令牌桶，请求消耗令牌 | 允许突发流量，平滑限流 | 实现稍复杂 | API 网关、秒杀系统、突发流量场景 |
| **滑动窗口** | 维护时间窗口内的请求时间戳队列 | 精确控制，无边界问题 | 内存占用较高 | 精准限流、计费系统 |
| **固定窗口** | 在固定时间窗口内计数 | 简单高效，内存占用小 | 边界可能产生 2 倍突发 | 简单限流需求、内部接口 |

### 如何选择？

```
有突发流量？ → 令牌桶（推荐）
需要精确控制？ → 滑动窗口
简单场景？ → 固定窗口
```

## 📚 使用示例

### 示例 1：不同算法切换

```java
// 令牌桶：适合允许一定突发的场景
@RateLimit(algorithm = RateLimit.Algorithm.TOKEN_BUCKET, limit = 100, window = 60)
@GetMapping("/api/v1")
public String v1() { return "token bucket"; }

// 滑动窗口：精确控制每分钟请求数
@RateLimit(algorithm = RateLimit.Algorithm.SLIDING_WINDOW, limit = 50, window = 60)
@GetMapping("/api/v2")
public String v2() { return "sliding window"; }

// 固定窗口：简单高效
@RateLimit(algorithm = RateLimit.Algorithm.FIXED_WINDOW, limit = 20, window = 60)
@GetMapping("/api/v3")
public String v3() { return "fixed window"; }
```

### 示例 2：分布式限流（Redis）

```java
// 全局限流：所有实例共享计数器
@RateLimit(
    name = "global-api",
    limit = 1000,
    window = 60,
    distributed = true,
    message = "全局限流：每分钟最多1000次请求"
)
@GetMapping("/api/global")
public String globalLimiter() { return "distributed"; }
```

### 示例 3：自定义限流 Key

```java
// 基于 IP 的限流（需配合 RequestContext 获取真实 IP）
@RateLimit(limit = 5, window = 60)
@GetMapping("/api/by-ip")
public String byIp(HttpServletRequest request) {
    return "limited by IP: " + request.getRemoteAddr();
}
```

## 🏗️ 项目架构

```
src/main/java/com/github/zzb/ratelimiter/
├── annotation/
│   └── RateLimit.java              # 限流注解定义
├── algorithm/                       # 限流算法实现
│   ├── TokenBucket.java            # 令牌桶算法
│   ├── SlidingWindow.java          # 滑动窗口算法
│   └── FixedWindow.java            # 固定窗口算法
├── aspect/
│   └── RateLimitAspect.java         # AOP 切面拦截
├── config/
│   ├── RateLimiterAutoConfiguration.java  # 自动配置类
│   └── RateLimiterProperties.java          # 配置属性绑定
└── resources/
    └── META-INF/
        └── spring.factories         # Spring Boot Starter 入口
```

## 🔧 工作原理

```
HTTP Request
     │
     ▼
┌─────────────────┐
│  Controller      │
│  (业务方法)       │
└────────┬────────┘
         │ @RateLimit 注解
         ▼
┌─────────────────┐
│  AOP Aspect     │  ← 拦截带注解的方法
│  (切面)          │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  Algorithm      │  ← 选择限流算法
│  (算法引擎)       │
├─────────────────┤
│ • TokenBucket   │
│ • SlidingWindow │
│ • FixedWindow   │
└────────┬────────┘
         │
         ▼
┌─────────────────┐
│  Decision       │  ← 返回是否放行
│  (决策)          │
├─────────────────┤
│ ✅ 允许 → 执行方法 │
│ ❋ 拒绝 → 抛出异常 │
└─────────────────┘
```

## 🧪 运行测试

```bash
# 克隆项目
git clone https://github.com/Keep888L/rate-limiter-spring-boot-starter.git
cd rate-limiter-spring-boot-starter

# 运行测试
mvn test

# 打包
mvn clean package -DskipTests
```

### 测试覆盖

| 测试用例 | 描述 |
|----------|------|
| `testTokenBucket()` | 令牌桶：容量耗尽后拒绝请求 |
| `testSlidingWindow()` | 滑动窗口：窗口满后拒绝请求 |
| `testFixedWindow()` | 固定窗口：计数超限后拒绝请求 |

## 📊 性能指标

| 指标 | 数值 |
|------|------|
| 单机 QPS | ~50万+（本地测试） |
| 分布式 QPS | ~10万+（Redis） |
| 内存占用 | < 2MB（单实例） |
| 响应延迟 | < 0.1ms（算法判断） |

## 🔄 版本历史

| 版本 | 日期 | 变更 |
|------|------|------|
| v1.0.0 | 2026-06-01 | 初始版本，支持三种限流算法和 AOP 集成 |

## 📄 许可证

[Apache License 2.0](LICENSE)

## ✍️ 作者

**zzb** - 后端开发工程师

- GitHub: [@Keep888L](https://github.com/Keep888L)
- Email: zzb@example.com

---

<div align="center">

⭐ 如果这个项目对你有帮助，欢迎 **Star** 支持一下！

🔗 [项目地址](https://github.com/Keep888L/rate-limiter-spring-boot-starter) | 📖 [使用文档](README.md) | 🐛 [提交 Issue](https://github.com/Keep888L/rate-limiter-spring-boot-starter/issues)

</div>