# Redis缓存模块 (staitech-common-redis)

<cite>
**本文档引用的文件**
- [RedisService.java](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/service/RedisService.java)
- [RedisConfig.java](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/configure/RedisConfig.java)
- [FastJson2JsonRedisSerializer.java](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/configure/FastJson2JsonRedisSerializer.java)
- [CacheConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/CacheConstants.java)
- [Constants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/Constants.java)
- [DictUtils.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/DictUtils.java)
- [TokenService.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java)
- [spring.factories](file://staitech-common/staitech-common-redis/src/main/resources/META-INF/spring.factories)
- [pom.xml](file://staitech-common/staitech-common-redis/pom.xml)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构概览](#架构概览)
5. [详细组件分析](#详细组件分析)
6. [依赖分析](#依赖分析)
7. [性能考虑](#性能考虑)
8. [故障排除指南](#故障排除指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介
Redis缓存模块是Staitech系统中的核心缓存基础设施，提供了完整的Redis缓存解决方案。该模块基于Spring Data Redis构建，包含了高性能的RedisService缓存服务、灵活的序列化配置和完善的缓存管理功能。

本模块的主要目标是：
- 提供统一的Redis缓存访问接口
- 支持多种数据类型的缓存操作（字符串、对象、集合、哈希）
- 实现高效的序列化机制
- 提供缓存生命周期管理
- 支持缓存穿透和缓存雪崩防护

## 项目结构
Redis缓存模块采用清晰的分层架构设计，主要包含以下核心目录结构：

```mermaid
graph TB
subgraph "Redis缓存模块结构"
A[src/main/java/cn/staitech/common/redis]
B[service/RedisService.java]
C[configure/RedisConfig.java]
D[configure/FastJson2JsonRedisSerializer.java]
E[src/main/resources/META-INF]
F[spring.factories]
G[依赖配置]
H[pom.xml]
end
A --> B
A --> C
A --> D
E --> F
G --> H
```

**图表来源**
- [RedisService.java:1-257](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/service/RedisService.java#L1-L257)
- [RedisConfig.java:1-41](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/configure/RedisConfig.java#L1-L41)

**章节来源**
- [spring.factories:1-6](file://staitech-common/staitech-common-redis/src/main/resources/META-INF/spring.factories#L1-L6)
- [pom.xml:1-33](file://staitech-common/staitech-common-redis/pom.xml#L1-L33)

## 核心组件
Redis缓存模块包含三个核心组件，每个组件都有明确的职责分工：

### RedisService缓存服务
RedisService是整个缓存模块的核心，提供了丰富的缓存操作接口，支持多种数据类型的操作。

### RedisConfig配置类
RedisConfig负责Redis连接和序列化的配置，确保缓存服务的正确初始化和高效运行。

### FastJson2JsonRedisSerializer序列化器
FastJson2JsonRedisSerializer实现了自定义的JSON序列化机制，提供高性能的对象序列化和反序列化能力。

**章节来源**
- [RedisService.java:23-26](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/service/RedisService.java#L23-L26)
- [RedisConfig.java:18-39](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/configure/RedisConfig.java#L18-L39)
- [FastJson2JsonRedisSerializer.java:15-26](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/configure/FastJson2JsonRedisSerializer.java#L15-L26)

## 架构概览
Redis缓存模块采用分层架构设计，各组件之间通过清晰的接口进行交互：

```mermaid
graph TB
subgraph "应用层"
A[业务服务层]
B[控制器层]
end
subgraph "缓存服务层"
C[RedisService]
D[缓存操作接口]
end
subgraph "配置层"
E[RedisConfig]
F[序列化配置]
G[连接池配置]
end
subgraph "序列化层"
H[FastJson2JsonRedisSerializer]
I[JSON序列化器]
end
subgraph "Redis服务器"
J[(Redis实例)]
end
A --> C
B --> C
C --> E
E --> F
F --> H
H --> I
I --> J
```

**图表来源**
- [RedisService.java:23-26](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/service/RedisService.java#L23-L26)
- [RedisConfig.java:20-39](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/configure/RedisConfig.java#L20-L39)
- [FastJson2JsonRedisSerializer.java:15-48](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/configure/FastJson2JsonRedisSerializer.java#L15-L48)

## 详细组件分析

### RedisService缓存服务详解

RedisService提供了完整的Redis缓存操作接口，支持以下主要功能：

#### 字符串缓存操作
- `setCacheObject`: 设置基本对象缓存（字符串、整数、实体类等）
- `getCacheObject`: 获取缓存对象
- `deleteObject`: 删除单个或多个对象

#### 集合缓存操作
- `setCacheList`: 缓存List数据
- `getCacheList`: 获取缓存的List对象
- `setCacheSet`: 缓存Set数据
- `getCacheSet`: 获取缓存的Set对象

#### 对象缓存操作
- `setCacheMap`: 缓存Map数据
- `getCacheMap`: 获取缓存的Map对象
- `setCacheMapValue`: 向Hash中存入数据
- `getCacheMapValue`: 获取Hash中的数据

#### 生命周期管理
- `expire`: 设置缓存有效时间
- `getExpire`: 获取缓存剩余时间
- `hasKey`: 检查缓存是否存在
- `keys`: 批量获取缓存键

```mermaid
classDiagram
class RedisService {
+RedisTemplate redisTemplate
+setCacheObject(key, value)
+setCacheObject(key, value, timeout, timeUnit)
+getCacheObject(key)
+deleteObject(key)
+deleteObject(collection)
+setCacheList(key, dataList)
+getCacheList(key)
+setCacheSet(key, dataSet)
+getCacheSet(key)
+setCacheMap(key, dataMap)
+getCacheMap(key)
+setCacheMapValue(key, hKey, value)
+getCacheMapValue(key, hKey)
+getMultiCacheMapValue(key, hKeys)
+expire(key, timeout)
+expire(key, timeout, unit)
+getExpire(key)
+hasKey(key)
+keys(pattern)
}
class RedisTemplate {
+opsForValue()
+opsForList()
+opsForSet()
+opsForHash()
+delete(key)
+keys(pattern)
+expire(key, timeout, unit)
}
RedisService --> RedisTemplate : "使用"
```

**图表来源**
- [RedisService.java:23-256](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/service/RedisService.java#L23-L256)

**章节来源**
- [RedisService.java:28-256](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/service/RedisService.java#L28-L256)

### RedisConfig配置类深度解析

RedisConfig负责Redis连接和序列化的整体配置，确保缓存服务的正确初始化：

#### 连接配置
- 使用`RedisConnectionFactory`建立Redis连接
- 配置`RedisTemplate`作为核心缓存操作接口

#### 序列化配置
- `StringRedisSerializer`: 用于Redis键的序列化
- `FastJson2JsonRedisSerializer`: 用于Redis值的序列化

#### 连接池设置
- 通过Spring Data Redis自动配置连接池
- 支持Lettuce连接工厂的连接验证

```mermaid
sequenceDiagram
participant App as 应用程序
participant Config as RedisConfig
participant Template as RedisTemplate
participant Serializer as FastJson2JsonRedisSerializer
participant Redis as Redis服务器
App->>Config : 初始化Redis配置
Config->>Template : 创建RedisTemplate实例
Config->>Serializer : 创建FastJson2序列化器
Template->>Template : 设置键序列化器
Template->>Template : 设置值序列化器
Template->>Template : 设置Hash键序列化器
Template->>Template : 设置Hash值序列化器
Template->>Redis : 建立连接
Redis-->>Template : 连接成功
Template-->>App : 配置完成
```

**图表来源**
- [RedisConfig.java:20-39](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/configure/RedisConfig.java#L20-L39)

**章节来源**
- [RedisConfig.java:18-40](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/configure/RedisConfig.java#L18-L40)

### FastJson2JsonRedisSerializer序列化器实现

FastJson2JsonRedisSerializer是自定义的JSON序列化器，实现了高性能的对象序列化：

#### 序列化机制
- 使用Fastjson2库进行JSON转换
- 支持类名信息的序列化和反序列化
- 采用UTF-8字符集编码

#### 核心功能
- `serialize`: 将对象序列化为字节数组
- `deserialize`: 将字节数组反序列化为对象
- 支持null值处理

```mermaid
flowchart TD
Start([序列化开始]) --> CheckNull{"对象是否为空?"}
CheckNull --> |是| ReturnEmpty["返回空字节数组"]
CheckNull --> |否| ToString["使用Fastjson2转换为JSON字符串"]
ToString --> AddClassInfo["添加类名信息"]
AddClassInfo --> Encode["使用UTF-8编码"]
Encode --> End([序列化完成])
ReturnEmpty --> End
```

**图表来源**
- [FastJson2JsonRedisSerializer.java:28-48](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/configure/FastJson2JsonRedisSerializer.java#L28-L48)

**章节来源**
- [FastJson2JsonRedisSerializer.java:15-49](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/configure/FastJson2JsonRedisSerializer.java#L15-L49)

## 依赖分析

### 组件依赖关系

```mermaid
graph TB
subgraph "外部依赖"
A[Spring Boot Starter Redis]
B[Fastjson2]
C[Lettuce Connection Factory]
end
subgraph "内部模块"
D[staitech-common-core]
E[staitech-common-security]
end
subgraph "Redis模块"
F[RedisService]
G[RedisConfig]
H[FastJson2JsonRedisSerializer]
end
A --> F
A --> G
B --> H
C --> G
D --> F
D --> G
E --> F
E --> G
```

**图表来源**
- [pom.xml:18-31](file://staitech-common/staitech-common-redis/pom.xml#L18-L31)
- [spring.factories:1-3](file://staitech-common/staitech-common-redis/src/main/resources/META-INF/spring.factories#L1-L3)

### 使用示例分析

#### TokenService中的缓存使用
TokenService展示了Redis缓存在认证系统中的典型应用场景：

```mermaid
sequenceDiagram
participant Client as 客户端
participant TokenService as TokenService
participant RedisService as RedisService
participant Redis as Redis缓存
Client->>TokenService : 创建令牌
TokenService->>TokenService : 生成用户信息
TokenService->>RedisService : setCacheObject(userKey, loginUser)
RedisService->>Redis : 存储用户信息
Redis-->>RedisService : 存储成功
RedisService-->>TokenService : 返回结果
TokenService->>RedisService : setCacheObject(userNameKey, userKey)
RedisService->>Redis : 存储用户名映射
Redis-->>RedisService : 存储成功
RedisService-->>TokenService : 返回结果
TokenService-->>Client : 返回令牌
```

**图表来源**
- [TokenService.java:154-183](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L154-L183)

**章节来源**
- [TokenService.java:19-189](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L19-L189)

### 缓存常量配置

缓存模块提供了统一的常量配置，确保缓存行为的一致性：

#### 缓存有效期配置
- `EXPIRATION`: 默认缓存有效期为240分钟
- `REFRESH_TIME`: 默认刷新时间为120分钟

#### 缓存键前缀
- `LOGIN_TOKEN_KEY`: 登录令牌缓存前缀
- `SYS_DICT_KEY`: 系统字典缓存前缀
- `SYS_CONFIG_KEY`: 系统配置缓存前缀

**章节来源**
- [CacheConstants.java:8-24](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/CacheConstants.java#L8-L24)
- [Constants.java:108-124](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/Constants.java#L108-L124)

## 性能考虑

### 序列化性能优化
- 使用Fastjson2库提供高性能的JSON序列化
- 自定义序列化器减少不必要的类型信息存储
- UTF-8字符集确保国际化的兼容性

### 连接池优化
- Spring Data Redis自动配置连接池
- 支持Lettuce连接工厂的连接验证
- 动态调整连接池大小以适应不同负载

### 缓存策略优化
- 批量操作支持减少网络往返次数
- 智能过期时间管理避免缓存雪崩
- 原子性操作保证数据一致性

## 故障排除指南

### 常见问题及解决方案

#### 序列化异常
**问题**: 对象序列化失败
**解决方案**: 
- 检查对象是否实现了正确的序列化接口
- 确保Fastjson2依赖版本兼容
- 验证类名信息的可序列化性

#### 连接超时
**问题**: Redis连接超时
**解决方案**:
- 检查Redis服务器状态
- 调整连接池配置参数
- 验证网络连通性

#### 缓存穿透
**问题**: 查询不存在的数据导致缓存穿透
**解决方案**:
- 实施缓存空值策略
- 使用布隆过滤器预过滤
- 设置合理的缓存过期时间

#### 缓存雪崩
**问题**: 大量缓存同时过期导致系统压力
**解决方案**:
- 添加随机抖动时间
- 实施分布式锁防止并发重建
- 设置不同的过期时间策略

**章节来源**
- [FastJson2JsonRedisSerializer.java:28-48](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/configure/FastJson2JsonRedisSerializer.java#L28-L48)
- [RedisConfig.java:20-39](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/configure/RedisConfig.java#L20-L39)

## 结论

Redis缓存模块通过精心设计的架构和完善的配置，为Staitech系统提供了高性能、可靠的缓存解决方案。模块的主要优势包括：

1. **功能完整性**: 支持多种数据类型的缓存操作
2. **性能优化**: 采用高效的序列化机制和连接池配置
3. **易于使用**: 提供简洁的API接口和自动配置
4. **扩展性强**: 支持自定义序列化器和配置选项

该模块为系统的高可用性和高性能提供了坚实的缓存基础，是现代Java应用开发中Redis集成的最佳实践之一。

## 附录

### 最佳实践指南

#### 缓存Key设计原则
- 使用有意义的命名空间前缀
- 避免使用特殊字符和空格
- 考虑Key的长度限制
- 实施Key的版本控制

#### 缓存更新策略
- 采用读写分离策略
- 实施缓存失效和更新机制
- 使用分布式锁防止竞态条件
- 考虑缓存预热策略

#### 性能优化建议
- 合理设置缓存过期时间
- 使用批量操作减少网络开销
- 实施缓存分片策略
- 监控缓存命中率和性能指标