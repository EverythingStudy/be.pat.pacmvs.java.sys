# 认证服务API

<cite>
**本文引用的文件**
- [TokenController.java](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java)
- [SysLoginService.java](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java)
- [LoginAttemptService.java](file://staitech-auth/src/main/java/cn/staitech/auth/service/LoginAttemptService.java)
- [TokenService.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java)
- [AuthFilter.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/AuthFilter.java)
- [SecurityUtils.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java)
- [SecurityConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java)
- [TokenConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/TokenConstants.java)
- [R.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java)
- [AuthConfigProperties.java](file://staitech-auth/src/main/java/cn/staitech/auth/config/AuthConfigProperties.java)
- [LoginBody.java](file://staitech-auth/src/main/java/cn/staitech/auth/form/LoginBody.java)
- [RegisterBody.java](file://staitech-auth/src/main/java/cn/staitech/auth/form/RegisterBody.java)
- [PreAuthorizeAspect.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖分析](#依赖分析)
7. [性能考量](#性能考量)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介
本文件为认证服务API的权威接口文档，覆盖用户认证、令牌签发与刷新、权限校验、登出与注册等能力。文档面向开发者与运维人员，提供接口契约、调用流程、错误处理与安全注意事项，并阐述认证服务在微服务网关与各业务模块间的协作方式。

## 项目结构
认证服务位于独立模块中，围绕“控制器-服务-网关过滤器-安全工具”分层设计，配合统一响应体与安全常量，形成可扩展的认证体系。

```mermaid
graph TB
subgraph "认证服务(staitech-auth)"
C1["TokenController<br/>REST接口"]
S1["SysLoginService<br/>登录/注册/日志"]
S2["LoginAttemptService<br/>失败计数/锁定"]
end
subgraph "公共安全(staitech-common-security)"
T1["TokenService<br/>令牌创建/刷新/校验"]
U1["SecurityUtils<br/>上下文/工具"]
A1["PreAuthorizeAspect<br/>注解鉴权"]
end
subgraph "网关(staitech-gateway)"
F1["AuthFilter<br/>全局鉴权/透传用户信息"]
end
subgraph "公共核心(staitech-common-core)"
K1["SecurityConstants<br/>安全常量"]
K2["TokenConstants<br/>令牌常量"]
R1["R<T><br/>统一响应体"]
end
C1 --> S1
C1 --> T1
S1 --> U1
S1 --> K1
S1 --> R1
T1 --> K1
T1 --> K2
T1 --> U1
F1 --> T1
F1 --> K1
F1 --> K2
A1 --> U1
```

图表来源
- [TokenController.java:43-194](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L43-L194)
- [SysLoginService.java:55-509](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L55-L509)
- [LoginAttemptService.java:9-114](file://staitech-auth/src/main/java/cn/staitech/auth/service/LoginAttemptService.java#L9-L114)
- [TokenService.java:28-190](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L28-L190)
- [AuthFilter.java:31-159](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/AuthFilter.java#L31-L159)
- [SecurityUtils.java:22-163](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java#L22-L163)
- [SecurityConstants.java:8-45](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java#L8-L45)
- [TokenConstants.java:8-26](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/TokenConstants.java#L8-L26)
- [R.java:12-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L12-L120)

章节来源
- [TokenController.java:43-194](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L43-L194)
- [TokenService.java:28-190](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L28-L190)
- [AuthFilter.java:31-159](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/AuthFilter.java#L31-L159)

## 核心组件
- TokenController：对外暴露登录、登出、令牌刷新、注册、公钥获取、语言切换等REST接口，负责组装统一响应体R<T>。
- SysLoginService：实现登录校验、RSA解密、用户与机构有效性检查、失败次数统计与账户锁定、登录日志记录、密码过期检查等。
- LoginAttemptService：基于Redis的失败次数计数、账户锁定与解锁策略。
- TokenService：JWT令牌创建、用户信息缓存、令牌有效期刷新与校验。
- AuthFilter：网关层全局鉴权，校验令牌有效性并将用户信息透传至下游服务。
- SecurityUtils：获取当前登录用户、提取令牌、前后缀裁剪、密码加密与匹配。
- SecurityConstants/TokenConstants：统一的安全与令牌常量。
- R<T>：统一响应体，包含code/msg/data/encrypt等字段。
- PreAuthorizeAspect：基于注解的权限控制（RequiresLogin/RequiresRoles/RequiresPermissions/RequiresSpecialPermissions）。

章节来源
- [TokenController.java:43-194](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L43-L194)
- [SysLoginService.java:55-509](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L55-L509)
- [LoginAttemptService.java:9-114](file://staitech-auth/src/main/java/cn/staitech/auth/service/LoginAttemptService.java#L9-L114)
- [TokenService.java:28-190](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L28-L190)
- [AuthFilter.java:31-159](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/AuthFilter.java#L31-L159)
- [SecurityUtils.java:22-163](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java#L22-L163)
- [SecurityConstants.java:8-45](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java#L8-L45)
- [TokenConstants.java:8-26](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/TokenConstants.java#L8-L26)
- [R.java:12-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L12-L120)
- [PreAuthorizeAspect.java:25-149](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L25-L149)

## 架构总览
认证服务在微服务架构中的定位：
- 作为统一认证入口，提供登录、注册、令牌刷新、公钥获取等能力。
- 通过网关AuthFilter进行全局鉴权，校验JWT并在Redis中确认会话有效性。
- 下游业务服务通过注解式鉴权（PreAuthorizeAspect）实现细粒度权限控制。
- 统一响应体R<T>保证前后端契约一致。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Gateway as "网关AuthFilter"
participant Auth as "认证服务TokenController/SysLoginService"
participant Token as "TokenService"
participant Redis as "Redis"
Client->>Gateway : "携带令牌请求受保护资源"
Gateway->>Gateway : "校验令牌格式/前缀"
Gateway->>Redis : "根据user_key查询会话"
Redis-->>Gateway : "命中/未命中"
alt 未命中
Gateway-->>Client : "401 未授权"
else 命中
Gateway->>Gateway : "透传用户信息到下游"
Gateway->>Auth : "放行到认证服务"
Auth->>Token : "创建/刷新令牌"
Token->>Redis : "缓存用户信息"
Auth-->>Client : "返回统一响应体R<T>"
end
```

图表来源
- [AuthFilter.java:43-104](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/AuthFilter.java#L43-L104)
- [TokenService.java:47-185](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L47-L185)
- [TokenController.java:70-99](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L70-L99)

## 详细组件分析

### 登录接口
- 接口：POST /login
- 功能：接收用户名/密码，进行RSA解密与校验，调用远程用户服务获取用户信息，校验机构状态与有效期，生成JWT并缓存用户信息，返回access_token与过期秒数。
- 输入：LoginBody（username/password/language）
- 输出：R<LoginOut>（包含access_token/expires_in/loginState/passwordExpired等）
- 关键流程：
  - RSA解密密码并删除临时密钥对
  - 远程获取用户信息与机构信息
  - 校验账户状态、机构状态与有效期
  - 调用TokenService创建令牌并刷新缓存
  - 记录登录日志并可选检查密码过期

```mermaid
sequenceDiagram
participant C as "客户端"
participant TC as "TokenController"
participant LS as "SysLoginService"
participant RS as "RemoteUserService"
participant TS as "TokenService"
participant RD as "Redis"
C->>TC : "POST /login {username,password,language}"
TC->>LS : "login(username,password,request)"
LS->>RS : "getUserInfo(username,INNER)"
RS-->>LS : "LoginUser"
LS->>LS : "校验机构状态/有效期/账户状态"
LS-->>TC : "LoginUser"
TC->>TS : "createToken(LoginUser)"
TS->>RD : "缓存用户信息"
TS-->>TC : "{access_token,expires_in}"
TC-->>C : "R<LoginOut>"
```

图表来源
- [TokenController.java:70-99](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L70-L99)
- [SysLoginService.java:145-261](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L145-L261)
- [TokenService.java:47-72](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L47-L72)

章节来源
- [TokenController.java:70-99](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L70-L99)
- [SysLoginService.java:145-261](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L145-L261)
- [TokenService.java:47-72](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L47-L72)

### 登录验证接口
- 接口：POST userLoginVerify
- 功能：仅验证用户名/密码格式与有效性，不签发令牌。
- 输入：LoginBody
- 输出：R<String>（成功/失败消息）

章节来源
- [TokenController.java:57-68](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L57-L68)
- [SysLoginService.java:80-140](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L80-L140)

### 登出接口
- 接口：DELETE logout
- 功能：根据请求头令牌解析用户，调用TokenService删除缓存，记录登出日志。
- 输入：无（从请求头读取令牌）
- 输出：R<?>（成功）

章节来源
- [TokenController.java:122-141](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L122-L141)
- [TokenService.java:121-132](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L121-L132)

### 令牌刷新接口
- 接口：POST refresh
- 功能：刷新当前登录用户的令牌有效期。
- 输入：无（从请求头读取令牌）
- 输出：R<?>（成功）

章节来源
- [TokenController.java:143-153](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L143-L153)
- [TokenService.java:134-145](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L134-L145)

### 注册接口
- 接口：POST register
- 功能：校验用户名/密码长度后调用远程用户服务注册。
- 输入：RegisterBody
- 输出：R<?>（成功）

章节来源
- [TokenController.java:155-160](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L155-L160)
- [SysLoginService.java:288-313](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L288-L313)

### 获取公钥接口
- 接口：GET getPublicKey
- 功能：生成RSA密钥对，将私钥放入Redis，返回公钥给前端用于加密密码。
- 输入：username（需为字母数字）
- 输出：R<PublicKeyGetOut>

章节来源
- [TokenController.java:162-176](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L162-L176)
- [SysLoginService.java:351-364](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L351-L364)

### 语言切换接口
- 接口：GET /languageSwitching
- 功能：更新当前登录用户的语言设置并刷新令牌有效期。
- 输入：language（枚举：zh-cn/en-us）
- 输出：R<?>（成功）

章节来源
- [TokenController.java:178-192](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L178-L192)
- [TokenService.java:134-145](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L134-L145)

### 网关鉴权流程
- AuthFilter在网关层统一拦截请求，校验令牌格式与前缀，解析JWT并从Redis校验会话存在性，将用户信息透传至下游。
- 若令牌缺失、格式错误、已过期或Redis中无对应会话，直接返回401未授权。

```mermaid
flowchart TD
Start(["请求进入网关"]) --> GetToken["读取请求头令牌"]
GetToken --> HasToken{"令牌存在？"}
HasToken --> |否| Unauthorized["返回401 未授权"]
HasToken --> |是| TrimPrefix["裁剪Bearer前缀"]
TrimPrefix --> ParseJWT["解析JWT Claims"]
ParseJWT --> ValidClaims{"Claims有效？"}
ValidClaims --> |否| Unauthorized
ValidClaims --> |是| CheckRedis["Redis校验user_key"]
CheckRedis --> Exists{"存在会话？"}
Exists --> |否| Unauthorized
Exists --> |是| InjectHeaders["注入用户信息到请求头"]
InjectHeaders --> Continue["放行到下游服务"]
```

图表来源
- [AuthFilter.java:43-104](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/AuthFilter.java#L43-L104)

章节来源
- [AuthFilter.java:43-104](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/AuthFilter.java#L43-L104)

### 注解式权限控制
- PreAuthorizeAspect通过环绕通知拦截标注了RequiresLogin/RequiresRoles/RequiresPermissions/RequiresSpecialPermissions的方法，结合AuthUtil完成登录态与权限校验。
- 支持从请求参数中反射获取特殊ID（如specialId），用于特殊权限校验。

章节来源
- [PreAuthorizeAspect.java:25-149](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L25-L149)

## 依赖分析
- 控制器依赖服务与安全工具：TokenController依赖SysLoginService与TokenService，使用SecurityUtils与R<T>。
- 服务依赖远程用户/日志服务、Redis与配置：SysLoginService依赖RemoteUserService/RemoteLogService、RedisService与AuthConfigProperties。
- 网关依赖Redis与JWT工具：AuthFilter依赖JwtUtils与RedisService。
- 常量与统一响应体：SecurityConstants/TokenConstants/R<T>贯穿认证链路。

```mermaid
graph LR
TC["TokenController"] --> LS["SysLoginService"]
TC --> TS["TokenService"]
LS --> RS["RedisService"]
LS --> RC["RemoteUserService"]
LS --> RL["RemoteLogService"]
LS --> AC["AuthConfigProperties"]
TS --> RS
TS --> SC["SecurityConstants"]
TS --> TK["TokenConstants"]
AF["AuthFilter"] --> RS
AF --> SC
AF --> TK
SU["SecurityUtils"] --> SC
SU --> TK
```

图表来源
- [TokenController.java:47-55](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L47-L55)
- [SysLoginService.java:59-78](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L59-L78)
- [TokenService.java:28-31](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L28-L31)
- [AuthFilter.java:31-40](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/AuthFilter.java#L31-L40)
- [SecurityConstants.java:8-45](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java#L8-L45)
- [TokenConstants.java:8-26](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/TokenConstants.java#L8-L26)

章节来源
- [TokenController.java:47-55](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L47-L55)
- [SysLoginService.java:59-78](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L59-L78)
- [TokenService.java:28-31](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L28-L31)
- [AuthFilter.java:31-40](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/AuthFilter.java#L31-L40)

## 性能考量
- 令牌缓存：TokenService将用户信息以user_key与username为键缓存至Redis，避免重复查询，提升鉴权性能。
- 失败次数与锁定：LoginAttemptService基于Redis的失败计数与锁定，防止暴力破解，降低后端压力。
- JWT解析：网关层仅做JWT解析与Redis校验，减少下游服务重复校验成本。
- 建议：
  - 合理设置令牌过期时间与刷新阈值，平衡安全性与用户体验。
  - 使用连接池与合适的超时配置访问Redis，避免阻塞。
  - 对登录/注册等高并发接口进行限流与熔断保护。

## 故障排查指南
- 常见错误与处理
  - 令牌缺失/格式错误：网关返回401，提示令牌为空或前缀不正确。
  - 令牌解析失败/过期：网关返回401，提示令牌无法解析或已过期。
  - Redis中无会话：网关返回401，提示登录状态已过期。
  - 用户名/密码错误：登录接口返回失败，SysLoginService记录失败日志并可能触发账户锁定。
  - 密码长度/用户名长度不合法：登录接口返回失败。
  - 机构无效/过期：登录接口返回失败。
- 排查步骤
  - 检查请求头是否包含正确的Authorization前缀与Bearer令牌。
  - 校验Redis中是否存在以CacheConstants.LOGIN_TOKEN_KEY开头的user_key键。
  - 查看SysLogininfor日志与ES登录信息文档，定位失败原因。
  - 确认AuthConfigProperties中的密码重试次数与强制修改周期配置。

章节来源
- [AuthFilter.java:61-95](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/AuthFilter.java#L61-L95)
- [SysLoginService.java:80-140](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L80-L140)
- [LoginAttemptService.java:69-92](file://staitech-auth/src/main/java/cn/staitech/auth/service/LoginAttemptService.java#L69-L92)

## 结论
认证服务通过清晰的分层设计与统一的契约，实现了登录、令牌管理、权限控制与安全防护的闭环。结合网关鉴权与注解式权限，既能保障系统安全，又便于扩展与维护。建议在生产环境中完善监控告警、限流熔断与日志审计，持续优化令牌策略与失败防护。

## 附录

### 接口清单与契约

- POST /login
  - 请求体：LoginBody（username/password/language）
  - 成功响应：R<LoginOut>（access_token、expires_in、loginState、passwordExpired等）
  - 失败响应：R<?>（失败消息）
  - 安全要求：必须使用Bearer前缀的Authorization头

- POST userLoginVerify
  - 请求体：LoginBody
  - 成功响应：R<String>（验证通过）
  - 失败响应：R<String>（验证失败）

- DELETE /logout
  - 请求：Authorization头
  - 成功响应：R<?>（成功）

- POST /refresh
  - 请求：Authorization头
  - 成功响应：R<?>（成功）

- POST /register
  - 请求体：RegisterBody
  - 成功响应：R<?>（成功）

- GET /getPublicKey
  - 查询参数：userName（字母数字）
  - 成功响应：R<PublicKeyGetOut>（包含公钥）

- GET /languageSwitching
  - 查询参数：language（zh-cn/en-us）
  - 成功响应：R<?>（成功）

章节来源
- [TokenController.java:57-192](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L57-L192)
- [LoginBody.java:11-55](file://staitech-auth/src/main/java/cn/staitech/auth/form/LoginBody.java#L11-L55)
- [RegisterBody.java:8-12](file://staitech-auth/src/main/java/cn/staitech/auth/form/RegisterBody.java#L8-L12)

### 安全与最佳实践
- 传输安全：始终使用HTTPS，避免明文传输。
- 令牌安全：客户端妥善保存令牌，服务端严格校验前缀与格式，定期轮换密钥。
- 密码安全：使用RSA加密密码，服务端仅保留哈希；合理设置密码强度与过期策略。
- 防暴力破解：启用失败次数限制与账户锁定，结合验证码与IP白名单。
- 权限最小化：使用注解式权限控制，避免硬编码权限判断。
- 监控与审计：记录登录/登出/失败事件，定期审计异常行为。