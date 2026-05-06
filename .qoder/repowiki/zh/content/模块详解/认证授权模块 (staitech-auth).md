# 认证授权模块 (staitech-auth)

<cite>
**本文引用的文件**
- [TokenController.java](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java)
- [SysLoginService.java](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java)
- [LoginAttemptService.java](file://staitech-auth/src/main/java/cn/staitech/auth/service/LoginAttemptService.java)
- [AuthConfigProperties.java](file://staitech-auth/src/main/java/cn/staitech/auth/config/AuthConfigProperties.java)
- [LoginBody.java](file://staitech-auth/src/main/java/cn/staitech/auth/form/LoginBody.java)
- [LanguageUtils.java](file://staitech-auth/src/main/java/cn/staitech/auth/util/LanguageUtils.java)
- [MessageSource.java](file://staitech-auth/src/main/java/cn/staitech/auth/util/MessageSource.java)
- [bootstrap.yml](file://staitech-auth/src/main/resources/bootstrap.yml)
- [messages_zh.properties](file://staitech-auth/src/main/resources/messages/messages_zh.properties)
- [messages_en.properties](file://staitech-auth/src/main/resources/messages/messages_en.properties)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能与安全考量](#性能与安全考量)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介
本文件面向认证授权模块（staitech-auth），系统性阐述以下主题：
- JWT 令牌管理机制与 TokenController 接口设计
- 用户认证流程与 SysLoginService 的登录实现
- 登录尝试限制机制与 LoginAttemptService 的策略
- 认证配置项、安全拦截器、异常处理与国际化支持
- 完整的 API 接口文档、配置示例与最佳实践
- 与系统模块的集成方式与数据传递机制

## 项目结构
staitech-auth 模块采用标准的分层结构：
- controller 层：对外暴露 REST 接口，负责请求接收、响应封装与业务编排
- service 层：实现登录、登出、刷新、注册、公钥获取等核心业务逻辑
- config/form/util 层：配置读取、表单模型、国际化与语言工具
- resources：国际化资源与应用配置

```mermaid
graph TB
subgraph "认证授权模块(staitech-auth)"
C["控制器<br/>TokenController"]
S["服务<br/>SysLoginService"]
L["服务<br/>LoginAttemptService"]
CFG["配置<br/>AuthConfigProperties"]
F["表单模型<br/>LoginBody"]
U["工具<br/>LanguageUtils / MessageSource"]
R["资源<br/>messages/*.properties / bootstrap.yml"]
end
C --> S
C --> L
C --> CFG
C --> F
C --> U
S --> CFG
S --> R
L --> CFG
U --> R
```

图示来源
- [TokenController.java:1-194](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L1-L194)
- [SysLoginService.java:1-509](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L1-L509)
- [LoginAttemptService.java:1-114](file://staitech-auth/src/main/java/cn/staitech/auth/service/LoginAttemptService.java#L1-L114)
- [AuthConfigProperties.java:1-24](file://staitech-auth/src/main/java/cn/staitech/auth/config/AuthConfigProperties.java#L1-L24)
- [LoginBody.java:1-55](file://staitech-auth/src/main/java/cn/staitech/auth/form/LoginBody.java#L1-L55)
- [LanguageUtils.java:1-25](file://staitech-auth/src/main/java/cn/staitech/auth/util/LanguageUtils.java#L1-L25)
- [MessageSource.java:1-73](file://staitech-auth/src/main/java/cn/staitech/auth/util/MessageSource.java#L1-L73)
- [bootstrap.yml:1-39](file://staitech-auth/src/main/resources/bootstrap.yml#L1-L39)

章节来源
- [TokenController.java:1-194](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L1-L194)
- [SysLoginService.java:1-509](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L1-L509)
- [LoginAttemptService.java:1-114](file://staitech-auth/src/main/java/cn/staitech/auth/service/LoginAttemptService.java#L1-L114)
- [AuthConfigProperties.java:1-24](file://staitech-auth/src/main/java/cn/staitech/auth/config/AuthConfigProperties.java#L1-L24)
- [LoginBody.java:1-55](file://staitech-auth/src/main/java/cn/staitech/auth/form/LoginBody.java#L1-L55)
- [LanguageUtils.java:1-25](file://staitech-auth/src/main/java/cn/staitech/auth/util/LanguageUtils.java#L1-L25)
- [MessageSource.java:1-73](file://staitech-auth/src/main/java/cn/staitech/auth/util/MessageSource.java#L1-L73)
- [bootstrap.yml:1-39](file://staitech-auth/src/main/resources/bootstrap.yml#L1-L39)

## 核心组件
- TokenController：提供登录、登出、刷新、注册、公钥获取、语言切换等接口，统一返回 R<T> 结构体，并集成日志审计与国际化消息
- SysLoginService：实现登录校验、RSA 解密、机构授权校验、登录失败计数与账户锁定联动、密码过期检查、登录日志记录与 ES 存储
- LoginAttemptService：基于 Redis 的登录失败计数、账户锁定、剩余尝试次数计算与阈值控制
- AuthConfigProperties：认证相关配置（密码重试次数、强制修改周期）
- LoginBody：登录请求体模型
- LanguageUtils / MessageSource：语言识别与国际化消息获取
- bootstrap.yml 与 messages_*：国际化资源与应用配置

章节来源
- [TokenController.java:1-194](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L1-L194)
- [SysLoginService.java:1-509](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L1-L509)
- [LoginAttemptService.java:1-114](file://staitech-auth/src/main/java/cn/staitech/auth/service/LoginAttemptService.java#L1-L114)
- [AuthConfigProperties.java:1-24](file://staitech-auth/src/main/java/cn/staitech/auth/config/AuthConfigProperties.java#L1-L24)
- [LoginBody.java:1-55](file://staitech-auth/src/main/java/cn/staitech/auth/form/LoginBody.java#L1-L55)
- [LanguageUtils.java:1-25](file://staitech-auth/src/main/java/cn/staitech/auth/util/LanguageUtils.java#L1-L25)
- [MessageSource.java:1-73](file://staitech-auth/src/main/java/cn/staitech/auth/util/MessageSource.java#L1-L73)
- [bootstrap.yml:1-39](file://staitech-auth/src/main/resources/bootstrap.yml#L1-L39)

## 架构总览
认证授权模块围绕“控制器-服务-配置-工具-资源”的层次化设计展开，结合 Redis 实现登录尝试限制，通过远程服务调用与日志审计服务完成跨模块协作。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Ctrl as "TokenController"
participant Svc as "SysLoginService"
participant Attempt as "LoginAttemptService"
participant Redis as "Redis"
participant Remote as "远程用户/日志服务"
participant ES as "登录信息ES"
Client->>Ctrl : POST "/login"
Ctrl->>Svc : login(username, password, request)
Svc->>Redis : 获取RSA密钥对(用户名前缀)
Svc->>Svc : RSA解密密码并删除缓存键
Svc->>Remote : getUserInfo(username, INNER)
Remote-->>Svc : 返回LoginUser
Svc->>Svc : 校验机构授权与状态
Svc->>Svc : 校验密码并记录登录日志
Svc-->>Ctrl : 返回LoginUser
Ctrl->>Ctrl : createToken(LoginUser)
Ctrl->>ES : 保存登录信息文档
Ctrl-->>Client : R<LoginOut>
Note over Client,ES : 登录成功后可调用刷新/登出接口
```

图示来源
- [TokenController.java:70-99](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L70-L99)
- [SysLoginService.java:145-261](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L145-L261)
- [SysLoginService.java:323-343](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L323-L343)

## 详细组件分析

### TokenController 接口设计
- 登录接口
  - 路径：POST /login
  - 请求体：LoginBody（用户名、密码、语言）
  - 返回：R<LoginOut>，包含访问令牌、过期时长与登录状态
  - 行为：RSA 解密密码、远程获取用户信息、机构授权校验、生成令牌、写入登录审计、检查密码过期
- 登录校验接口
  - 路径：POST userLoginVerify
  - 请求体：LoginBody
  - 返回：R<String>，通过/失败消息（国际化）
- 刷新接口
  - 路径：POST /refresh
  - 行为：刷新令牌有效期
- 登出接口
  - 路径：DELETE /logout
  - 行为：根据令牌注销、记录登出日志
- 注册接口
  - 路径：POST /register
  - 请求体：RegisterBody
  - 行为：注册新用户
- 公钥获取接口
  - 路径：GET /getPublicKey?userName=...
  - 行为：生成RSA密钥对，公钥返回，私钥以用户名前缀缓存至Redis
- 语言切换接口
  - 路径：GET /languageSwitching?language=...
  - 行为：更新当前登录用户语言并刷新令牌

章节来源
- [TokenController.java:57-194](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L57-L194)
- [LoginBody.java:1-55](file://staitech-auth/src/main/java/cn/staitech/auth/form/LoginBody.java#L1-L55)

### SysLoginService 登录逻辑实现
- RSA 解密与缓存清理
  - 从 Redis 读取用户名前缀的私钥，解密前端传来的密码，随后删除该键，避免重放
- 参数校验
  - 用户名/密码非空校验、长度范围校验
- 远程用户信息获取
  - 调用远程用户服务获取 LoginUser，处理失败与空数据场景
- 机构授权与状态校验
  - 非 admin 用户需校验所属机构存在、启用且未过期
- 密码校验与失败计数
  - 使用安全工具匹配密码；失败则递增失败计数，达阈值触发账户禁用并记录审计
- 登录成功与失败日志
  - 写入本地日志实体与 ES 文档，包含浏览器、IP、时间戳等
- 密码过期检查
  - 基于用户上次修改时间与配置的强制修改周期，返回过期标记与提示

```mermaid
flowchart TD
Start(["进入登录流程"]) --> LoadKey["从Redis加载RSA私钥"]
LoadKey --> Decrypt["RSA解密密码并删除缓存键"]
Decrypt --> Validate["参数与长度校验"]
Validate --> GetUser["远程获取用户信息"]
GetUser --> CheckOrg{"是否满足机构授权与状态"}
CheckOrg --> |否| Fail["记录失败并抛出异常"]
CheckOrg --> |是| MatchPwd{"密码匹配？"}
MatchPwd --> |否| IncFail["递增失败计数并处理锁定/禁用"]
IncFail --> Throw["抛出异常"]
MatchPwd --> |是| Record["记录登录成功日志"]
Record --> Done(["返回LoginUser"])
Fail --> Throw
```

图示来源
- [SysLoginService.java:80-140](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L80-L140)
- [SysLoginService.java:145-261](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L145-L261)
- [SysLoginService.java:263-279](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L263-L279)
- [SysLoginService.java:323-343](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L323-L343)

章节来源
- [SysLoginService.java:1-509](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L1-L509)

### LoginAttemptService 登录尝试限制机制
- 失败计数
  - 使用用户名前缀键存储失败次数，24 小时过期
- 账户锁定
  - 达到最大重试次数后设置锁定键，阻止后续登录
- 剩余尝试次数
  - 基于配置的最大重试次数与当前失败次数计算
- 解锁
  - 支持手动解锁并清除失败计数

```mermaid
classDiagram
class LoginAttemptService {
+incrementFailCount(username) int
+getFailCount(username) int
+resetFailCount(username) void
+isAccountLocked(username) boolean
+lockAccount(username) void
+unlockAccount(username) void
+getRemainingAttempts(username) int
+getMaxRetryTimes() int
}
```

图示来源
- [LoginAttemptService.java:1-114](file://staitech-auth/src/main/java/cn/staitech/auth/service/LoginAttemptService.java#L1-L114)

章节来源
- [LoginAttemptService.java:1-114](file://staitech-auth/src/main/java/cn/staitech/auth/service/LoginAttemptService.java#L1-L114)

### 认证配置与安全拦截器
- 配置项
  - auth-config.passwordRetryTimes：密码错误最大重试次数（默认5）
  - auth-config.forcePasswordChangePeriod：强制修改周期（天，默认90）
- 安全拦截器
  - 通过公共模块的安全拦截器实现全局预授权与内部调用校验（如 InnerAuth、PreAuthorize）
- 异常处理
  - 统一由全局异常处理器捕获并返回 R 结构体，保证接口一致性
- 国际化
  - 通过 MessageSource 与 bootstrap.yml 的 messages 配置实现多语言支持

章节来源
- [AuthConfigProperties.java:1-24](file://staitech-auth/src/main/java/cn/staitech/auth/config/AuthConfigProperties.java#L1-L24)
- [bootstrap.yml:7-11](file://staitech-auth/src/main/resources/bootstrap.yml#L7-L11)
- [MessageSource.java:1-73](file://staitech-auth/src/main/java/cn/staitech/auth/util/MessageSource.java#L1-L73)
- [messages_zh.properties:1-25](file://staitech-auth/src/main/resources/messages/messages_zh.properties#L1-L25)
- [messages_en.properties:1-25](file://staitech-auth/src/main/resources/messages/messages_en.properties#L1-L25)

### API 接口文档
- 登录
  - 方法：POST
  - 路径：/login
  - 请求体：LoginBody
  - 响应：R<LoginOut>
- 登录校验
  - 方法：POST
  - 路径：userLoginVerify
  - 请求体：LoginBody
  - 响应：R<String>
- 刷新
  - 方法：POST
  - 路径：/refresh
  - 响应：R<Void>
- 登出
  - 方法：DELETE
  - 路径：/logout
  - 响应：R<Void>
- 注册
  - 方法：POST
  - 路径：/register
  - 请求体：RegisterBody
  - 响应：R<Void>
- 获取公钥
  - 方法：GET
  - 路径：/getPublicKey?userName=...
  - 响应：R<PublicKeyGetOut>
- 语言切换
  - 方法：GET
  - 路径：/languageSwitching?language=...
  - 响应：R<Void>

章节来源
- [TokenController.java:57-194](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L57-L194)

## 依赖关系分析
- 控制器依赖服务与配置，服务依赖远程用户/日志服务与 Redis
- 工具类依赖国际化资源与请求上下文
- 配置通过 Nacos 动态刷新，确保运行时调整生效

```mermaid
graph LR
Ctrl["TokenController"] --> Svc["SysLoginService"]
Ctrl --> Attempt["LoginAttemptService"]
Ctrl --> Cfg["AuthConfigProperties"]
Svc --> Cfg
Svc --> Redis["RedisService"]
Svc --> RemoteUser["RemoteUserService"]
Svc --> RemoteLog["RemoteLogService"]
Svc --> ESRepo["LoginInfoLogESRepository"]
Utils["LanguageUtils / MessageSource"] --> Msg["messages/*.properties"]
Boot["bootstrap.yml"] --> Msg
```

图示来源
- [TokenController.java:1-194](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L1-L194)
- [SysLoginService.java:1-509](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L1-L509)
- [LoginAttemptService.java:1-114](file://staitech-auth/src/main/java/cn/staitech/auth/service/LoginAttemptService.java#L1-L114)
- [AuthConfigProperties.java:1-24](file://staitech-auth/src/main/java/cn/staitech/auth/config/AuthConfigProperties.java#L1-L24)
- [bootstrap.yml:1-39](file://staitech-auth/src/main/resources/bootstrap.yml#L1-L39)

章节来源
- [TokenController.java:1-194](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L1-L194)
- [SysLoginService.java:1-509](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L1-L509)
- [LoginAttemptService.java:1-114](file://staitech-auth/src/main/java/cn/staitech/auth/service/LoginAttemptService.java#L1-L114)
- [AuthConfigProperties.java:1-24](file://staitech-auth/src/main/java/cn/staitech/auth/config/AuthConfigProperties.java#L1-L24)
- [bootstrap.yml:1-39](file://staitech-auth/src/main/resources/bootstrap.yml#L1-L39)

## 性能与安全考量
- 性能
  - Redis 缓存用于失败计数与RSA私钥，降低数据库压力
  - 登录日志同时写入 ES 与远程日志服务，注意异步化与限流
- 安全
  - 密码必须经 RSA 解密并在使用后立即删除私钥缓存
  - 登录失败计数与账户锁定策略防止暴力破解
  - 机构授权与状态校验确保最小权限原则
- 可靠性
  - 远程服务调用失败时进行异常捕获与降级处理
  - 国际化消息集中管理，便于维护与扩展

## 故障排查指南
- 常见问题与定位
  - 用户名/密码错误：检查参数长度与范围、确认远程用户是否存在
  - 机构授权失败：确认机构存在、启用且未过期
  - 账户被锁定：检查 Redis 中的失败计数与锁定键
  - 国际化消息缺失：核对 messages/*.properties 与 bootstrap.yml 的 basename 配置
- 关键日志与审计
  - 登录/登出/注册均会记录日志并写入 ES，便于追踪

章节来源
- [SysLoginService.java:323-343](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L323-L343)
- [bootstrap.yml:7-11](file://staitech-auth/src/main/resources/bootstrap.yml#L7-L11)
- [messages_zh.properties:1-25](file://staitech-auth/src/main/resources/messages/messages_zh.properties#L1-L25)
- [messages_en.properties:1-25](file://staitech-auth/src/main/resources/messages/messages_en.properties#L1-L25)

## 结论
staitech-auth 模块通过清晰的分层设计与完善的认证策略，实现了安全、可扩展的登录与授权能力。结合 Redis 的失败计数与锁定、RSA 的密码保护、ES 的审计日志以及多语言国际化支持，为上层系统提供了可靠的认证基础。

## 附录
- 配置示例（bootstrap.yml）
  - 消息资源：messages/messages，编码 UTF-8，缓存秒数 3600
  - Nacos 配置中心：按环境与命名空间加载共享配置
- 国际化资源
  - messages_zh.properties 与 messages_en.properties 提供中英文消息键值
- 最佳实践
  - 前端在登录前先调用获取公钥接口，再使用公钥加密密码
  - 登录成功后及时刷新令牌，避免过期
  - 对登录失败进行限速与告警，防止攻击