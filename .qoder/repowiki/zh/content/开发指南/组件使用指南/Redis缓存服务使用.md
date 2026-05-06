# Redis缓存服务使用

<cite>
**本文引用的文件**
- [RedisService.java](file://staitech-common\staitech-common-redis\src\main\java\cn\staitech\common\redis\service\RedisService.java)
- [RedisConfig.java](file://staitech-common\staitech-common-redis\src\main\java\cn\staitech\common\redis\configure\RedisConfig.java)
- [FastJson2JsonRedisSerializer.java](file://staitech-common\staitech-common-redis\src\main\java\cn\staitech\common\redis\configure\FastJson2JsonRedisSerializer.java)
- [CacheConstants.java](file://staitech-common\staitech-common-core\src\main\java\cn\staitech\common\core\constant\CacheConstants.java)
- [Constants.java](file://staitech-common\staitech-common-core\src\main\java\cn\staitech\common\core\constant\Constants.java)
- [LoginAttemptService.java](file://staitech-auth\src\main\java\cn\staitech\auth\service\LoginAttemptService.java)
- [TokenService.java](file://staitech-common\staitech-common-security\src\main\java\cn\staitech\common\security\service\TokenService.java)
- [ValidateCodeServiceImpl.java](file://staitech-gateway\src\main\java\cn\staitech\gateway\service\impl\ValidateCodeServiceImpl.java)
- [SysUserServiceImpl.java](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\service\impl\SysUserServiceImpl.java)
- [pom.xml（staitech-common-redis）](file://staitech-common\staitech-common-redis\pom.xml)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖分析](#依赖分析)
7. [性能考虑](#性能考虑)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介
本指南面向开发者，系统讲解基于Spring Data Redis封装的RedisService缓存工具类的使用方法与最佳实践。内容涵盖：
- RedisService核心接口：数据存储（set、get、exists）、删除（del）、过期设置（expire）、批量操作（批量get/set）、集合操作（list、set、hash）。
- RedisConfig配置类与自定义序列化器FastJson2JsonRedisSerializer的使用说明。
- 缓存策略最佳实践：缓存穿透、缓存雪崩、缓存击穿的解决方案。
- 实际业务场景示例：用户信息缓存、权限数据缓存、验证码缓存、配置参数缓存。

## 项目结构
Redis缓存能力由独立的公共模块提供，包含配置、序列化器与服务工具类，并在各业务模块中按需使用。

```mermaid
graph TB
subgraph "公共模块"
RC["RedisConfig<br/>RedisTemplate配置"]
FS["FastJson2JsonRedisSerializer<br/>自定义序列化器"]
RS["RedisService<br/>缓存工具类"]
end
subgraph "业务模块"
AUTH["认证模块"]
SEC["安全模块"]
GW["网关模块"]
SYS["系统模块"]
end
RC --> RS
FS --> RC
RS --> AUTH
RS --> SEC
RS --> GW
RS --> SYS
```

图表来源
- [RedisConfig.java:16-40](file://staitech-common\staitech-common-redis\src\main\java\cn\staitech\common\redis\configure\RedisConfig.java#L16-L40)
- [FastJson2JsonRedisSerializer.java:15-49](file://staitech-common\staitech-common-redis\src\main\java\cn\staitech\common\redis\configure\FastJson2JsonRedisSerializer.java#L15-L49)
- [RedisService.java:23-26](file://staitech-common\staitech-common-redis\src\main\java\cn\staitech\common\redis\service\RedisService.java#L23-L26)

章节来源
- [pom.xml（staitech-common-redis）:18-32](file://staitech-common\staitech-common-redis\pom.xml#L18-L32)

## 核心组件
- RedisService：对Spring Data Redis的RedisTemplate进行二次封装，提供统一的缓存操作接口，覆盖基础对象、List、Set、Hash以及键匹配等常用场景。
- RedisConfig：定义RedisTemplate实例，设置键值序列化策略，启用Spring Cache注解。
- FastJson2JsonRedisSerializer：自定义JSON序列化器，支持类名写入与自动类型识别，确保对象序列化与反序列化的稳定性。

章节来源
- [RedisService.java:23-26](file://staitech-common\staitech-common-redis\src\main\java\cn\staitech\common\redis\service\RedisService.java#L23-L26)
- [RedisConfig.java:20-39](file://staitech-common\staitech-common-redis\src\main\java\cn\staitech\common\redis\configure\RedisConfig.java#L20-L39)
- [FastJson2JsonRedisSerializer.java:15-49](file://staitech-common\staitech-common-redis\src\main\java\cn\staitech\common\redis\configure\FastJson2JsonRedisSerializer.java#L15-L49)

## 架构总览
RedisService通过RedisTemplate与Redis建立连接，RedisConfig负责初始化模板与序列化策略。业务模块通过注入RedisService完成缓存读写。

```mermaid
sequenceDiagram
participant Biz as "业务模块"
participant RS as "RedisService"
participant RT as "RedisTemplate"
participant RD as "Redis"
Biz->>RS : 调用缓存接口如 set/get/expire
RS->>RT : 封装操作opsForValue/opsForList/opsForSet/opsForHash
RT->>RD : 执行命令SET/GET/EXPIRE/DEL 等
RD-->>RT : 返回结果
RT-->>RS : 返回结果
RS-->>Biz : 返回结果
```

图表来源
- [RedisService.java:34-50](file://staitech-common\staitech-common-redis\src\main\java\cn\staitech\common\redis\service\RedisService.java#L34-L50)
- [RedisService.java:105-109](file://staitech-common\staitech-common-redis\src\main\java\cn\staitech\common\redis\service\RedisService.java#L105-L109)
- [RedisService.java:72-75](file://staitech-common\staitech-common-redis\src\main\java\cn\staitech\common\redis\service\RedisService.java#L72-L75)

## 详细组件分析

### RedisService 接口与使用
- 数据存储与读取
  - 基础对象：setCacheObject、getCacheObject、deleteObject
  - 过期设置：expire、getExpire
  - 键存在性：hasKey
- 批量与集合
  - 批量读取：getMultiCacheMapValue
  - 列表：setCacheList、getCacheList
  - 集合：setCacheSet、getCacheSet
  - 哈希：setCacheMap、getCacheMap、setCacheMapValue、getCacheMapValue
  - 键匹配：keys(pattern)

```mermaid
classDiagram
class RedisService {
+setCacheObject(key, value)
+setCacheObject(key, value, timeout, unit)
+getCacheObject(key)
+deleteObject(key)
+deleteObject(collection)
+expire(key, timeout)
+expire(key, timeout, unit)
+getExpire(key)
+hasKey(key)
+setCacheList(key, dataList)
+getCacheList(key)
+setCacheSet(key, dataSet)
+getCacheSet(key)
+setCacheMap(key, dataMap)
+getCacheMap(key)
+setCacheMapValue(key, hKey, value)
+getCacheMapValue(key, hKey)
+getMultiCacheMapValue(key, hKeys)
+keys(pattern)
}
```

图表来源
- [RedisService.java:23-256](file://staitech-common\staitech-common-redis\src\main\java\cn\staitech\common\redis\service\RedisService.java#L23-L256)

章节来源
- [RedisService.java:28-130](file://staitech-common\staitech-common-redis\src\main\java\cn\staitech\common\redis\service\RedisService.java#L28-L130)
- [RedisService.java:132-256](file://staitech-common\staitech-common-redis\src\main\java\cn\staitech\common\redis\service\RedisService.java#L132-L256)

### RedisConfig 与 FastJson2JsonRedisSerializer
- RedisConfig
  - 创建RedisTemplate实例，设置连接工厂。
  - 使用StringRedisSerializer作为key与hashKey的序列化器，保证键可读性。
  - 使用FastJson2JsonRedisSerializer作为value与hashValue的序列化器，提升对象序列化效率与兼容性。
  - 启用@EnableCaching以支持Spring缓存注解。
- FastJson2JsonRedisSerializer
  - serialize：将对象转为JSON字符串并写入字节数组，保留类信息以便反序列化。
  - deserialize：从字节数组解析为指定类型对象，支持自动类型识别。

```mermaid
classDiagram
class RedisConfig {
+redisTemplate(connectionFactory) RedisTemplate
}
class FastJson2JsonRedisSerializer {
+serialize(t) byte[]
+deserialize(bytes) T
}
RedisConfig --> FastJson2JsonRedisSerializer : "使用"
```

图表来源
- [RedisConfig.java:20-39](file://staitech-common\staitech-common-redis\src\main\java\cn\staitech\common\redis\configure\RedisConfig.java#L20-L39)
- [FastJson2JsonRedisSerializer.java:15-49](file://staitech-common\staitech-common-redis\src\main\java\cn\staitech\common\redis\configure\FastJson2JsonRedisSerializer.java#L15-L49)

章节来源
- [RedisConfig.java:16-40](file://staitech-common\staitech-common-redis\src\main\java\cn\staitech\common\redis\configure\RedisConfig.java#L16-L40)
- [FastJson2JsonRedisSerializer.java:22-48](file://staitech-common\staitech-common-redis\src\main\java\cn\staitech\common\redis\configure\FastJson2JsonRedisSerializer.java#L22-L48)

### 缓存策略最佳实践
- 缓存穿透
  - 现象：查询不存在的数据导致缓存与数据库同时缺失。
  - 方案：缓存空值或默认值，并设置短 TTL；校验参数合法性；布隆过滤器预筛。
- 缓存雪崩
  - 现象：大量缓存同时过期，瞬时压力冲击数据库。
  - 方案：差异化过期时间（加随机抖动）；热点数据永不过期或常驻；多级缓存（本地+Redis）。
- 缓存击穿
  - 现象：热点Key过期瞬间高并发访问。
  - 方案：互斥锁（热点Key加分布式锁）；热点Key预热；逻辑过期（延迟双删/异步更新）。

### 实际业务场景示例

#### 用户信息缓存
- 典型流程：登录后将用户信息写入缓存，设置合理过期时间；后续接口优先从缓存读取；更新用户信息时同步清理相关缓存键。
- 关键接口参考：
  - 写入：setCacheObject(key, value, expire, TimeUnit)
  - 查询：getCacheObject(key)
  - 删除：deleteObject(key)
- 参考实现位置
  - [SysUserServiceImpl.java:93](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\service\impl\SysUserServiceImpl.java#L93)

章节来源
- [SysUserServiceImpl.java:93](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\service\impl\SysUserServiceImpl.java#L93)

#### 权限数据缓存
- 典型流程：用户登录成功后，将用户权限与令牌关联缓存；同一用户并发登录时，旧令牌对应的缓存先清理再写入新令牌。
- 关键接口参考：
  - 写入：setCacheObject(userKey, loginUser, expire, TimeUnit)
  - 关联写入：setCacheObject(userNameKey, userKey, expire, TimeUnit)
  - 查询：getCacheObject(userNameKey)
  - 删除：deleteObject(keys)
- 参考实现位置
  - [TokenService.java:160-185](file://staitech-common\staitech-common-security\src\main\java\cn\staitech\common\security\service\TokenService.java#L160-L185)

章节来源
- [TokenService.java:160-185](file://staitech-common\staitech-common-security\src\main\java\cn\staitech\common\security\service\TokenService.java#L160-L185)

#### 验证码缓存
- 典型流程：生成验证码时写入Redis并设置短期过期；提交校验时读取并立即删除，避免重复使用。
- 关键接口参考：
  - 写入：setCacheObject(verifyKey, code, expiration, TimeUnit)
  - 读取：getCacheObject(verifyKey)
  - 删除：deleteObject(verifyKey)
- 参考实现位置
  - [ValidateCodeServiceImpl.java:77-117](file://staitech-gateway\src\main\java\cn\staitech\gateway\service\impl\ValidateCodeServiceImpl.java#L77-L117)

章节来源
- [ValidateCodeServiceImpl.java:77-117](file://staitech-gateway\src\main\java\cn\staitech\gateway\service\impl\ValidateCodeServiceImpl.java#L77-L117)

#### 登录尝试次数与账户锁定
- 典型流程：登录失败计数写入Redis并设置过期；超过阈值则写入锁定键；解锁时清理计数与锁定键。
- 关键接口参考：
  - 计数写入：setCacheObject(key, count, ttl, TimeUnit)
  - 计数读取：getCacheObject(key)
  - 删除计数：deleteObject(key)
  - 锁定写入：setCacheObject(lockKey, true)
  - 锁定读取：getCacheObject(lockKey)
  - 解锁清理：deleteObject(lockKey)
- 参考实现位置
  - [LoginAttemptService.java:33-92](file://staitech-auth\src\main\java\cn\staitech\auth\service\LoginAttemptService.java#L33-L92)

章节来源
- [LoginAttemptService.java:33-92](file://staitech-auth\src\main\java\cn\staitech\auth\service\LoginAttemptService.java#L33-L92)

#### 配置参数缓存
- 常量定义
  - 配置缓存键前缀：SYS_CONFIG_KEY
  - 字典缓存键前缀：SYS_DICT_KEY
- 使用建议：按模块前缀隔离键空间；设置合理的过期与刷新策略；变更配置时主动失效相关键。

章节来源
- [Constants.java:118-124](file://staitech-common\staitech-common-core\src\main\java\cn\staitech\common\core\constant\Constants.java#L118-L124)

## 依赖分析
- 模块依赖
  - 业务模块依赖staitech-common-redis以获得RedisService与Redis配置。
  - RedisService依赖RedisTemplate，RedisTemplate依赖Redis连接工厂。
- 序列化链路
  - RedisConfig设置序列化器，FastJson2JsonRedisSerializer负责对象序列化与反序列化。

```mermaid
graph LR
POM["pom.xml(staitech-common-redis)"] --> DEP1["spring-boot-starter-data-redis"]
POM --> DEP2["staitech-common-core"]
RC["RedisConfig"] --> RT["RedisTemplate"]
FS["FastJson2JsonRedisSerializer"] --> RC
RS["RedisService"] --> RT
```

图表来源
- [pom.xml（staitech-common-redis）:18-32](file://staitech-common\staitech-common-redis\pom.xml#L18-L32)
- [RedisConfig.java:20-39](file://staitech-common\staitech-common-redis\src\main\java\cn\staitech\common\redis\configure\RedisConfig.java#L20-L39)

章节来源
- [pom.xml（staitech-common-redis）:18-32](file://staitech-common\staitech-common-redis\pom.xml#L18-L32)

## 性能考虑
- 序列化性能：使用Fastjson2序列化器减少序列化开销，同时保留类信息便于反序列化。
- 键设计：使用前缀隔离不同业务域，避免键冲突与误删。
- 过期策略：为不同数据设置差异化过期时间，避免集中过期引发雪崩。
- 批量操作：优先使用批量读写接口，降低网络往返次数。
- 缓存命中：热点数据可考虑本地缓存+Redis双层缓存，进一步降低延迟。

## 故障排查指南
- 常见问题
  - 反序列化失败：确认FastJson2JsonRedisSerializer的泛型类型与存储对象一致。
  - 键过期不生效：检查RedisConfig中key/value序列化器设置是否正确。
  - 缓存穿透：核查空值缓存与参数校验逻辑。
  - 缓存雪崩：检查过期时间是否带随机抖动。
  - 缓存击穿：确认热点Key的互斥锁或预热机制是否生效。
- 诊断步骤
  - 使用keys(pattern)定位键空间。
  - 使用getExpire(key)检查过期时间。
  - 在业务日志中打印缓存键与过期时间，辅助定位问题。

章节来源
- [RedisService.java:252-255](file://staitech-common\staitech-common-redis\src\main\java\cn\staitech\common\redis\service\RedisService.java#L252-L255)
- [CacheConstants.java:10-24](file://staitech-common\staitech-common-core\src\main\java\cn\staitech\common\core\constant\CacheConstants.java#L10-L24)

## 结论
通过RedisService与RedisConfig的组合，项目实现了统一、易用且高性能的Redis缓存能力。结合FastJson2JsonRedisSerializer，既能保证序列化效率，又能确保对象类型的稳定反序列化。配合缓存穿透、雪崩、击穿的治理策略与典型业务场景的落地实践，可显著提升系统的稳定性与用户体验。

## 附录
- 常用键前缀与过期时间建议
  - 登录令牌：LOGIN_TOKEN_KEY（结合业务过期时间）
  - 验证码：CAPTCHA_CODE_KEY + uuid（短期过期）
  - 配置参数：SYS_CONFIG_KEY（按模块前缀隔离）
  - 字典数据：SYS_DICT_KEY（按字典类型隔离）

章节来源
- [CacheConstants.java:20-24](file://staitech-common\staitech-common-core\src\main\java\cn\staitech\common\core\constant\CacheConstants.java#L20-L24)
- [Constants.java:106-124](file://staitech-common\staitech-common-core\src\main\java\cn\staitech\common\core\constant\Constants.java#L106-L124)