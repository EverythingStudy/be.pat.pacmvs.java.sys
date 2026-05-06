# 认证授权API

<cite>
**本文引用的文件**
- [TokenController.java](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java)
- [SysLoginService.java](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java)
- [TokenService.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java)
- [JwtUtils.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/JwtUtils.java)
- [SecurityConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java)
- [TokenConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/TokenConstants.java)
- [CacheConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/CacheConstants.java)
- [AuthFilter.java](file://staitech-gateway/filter/AuthFilter.java)
- [PreAuthorizeAspect.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java)
- [RequiresLogin.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresLogin.java)
- [RequiresPermissions.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresPermissions.java)
- [RequiresRoles.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresRoles.java)
- [AuthUtil.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthUtil.java)
- [bootstrap.yml](file://staitech-auth/src/main/resources/bootstrap.yml)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能与安全特性](#性能与安全特性)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录：接口清单与示例](#附录接口清单与示例)

## 简介
本文件面向认证授权模块的API接口文档，聚焦以下核心能力：
- 用户登录、注册、登出、令牌刷新
- JWT令牌的生成、验证与刷新机制
- 权限注解体系：@RequiresLogin、@RequiresPermissions、@RequiresRoles 的参数与使用场景
- 认证中间件与网关过滤器的安全策略
- 请求头设置、令牌格式与有效期管理
- 成功与失败的统一响应结构
- 常见问题排查与最佳实践

## 项目结构
认证授权相关代码主要分布在如下模块：
- 认证服务模块（staitech-auth）：提供登录、注册、令牌刷新、RSA公钥获取等接口
- 安全通用模块（staitech-common-security）：提供注解鉴权、TokenService、全局拦截器等
- 核心工具模块（staitech-common-core）：提供JWT工具、常量定义等
- 网关模块（staitech-gateway）：提供全局认证过滤器

```mermaid
graph TB
subgraph "认证服务(staitech-auth)"
TC["TokenController<br/>登录/注册/刷新/登出"]
SLS["SysLoginService<br/>登录校验/注册/公钥获取"]
end
subgraph "安全通用(staitech-common-security)"
TS["TokenService<br/>令牌创建/刷新/读取"]
PA["PreAuthorizeAspect<br/>注解鉴权切面"]
AU["AuthUtil<br/>鉴权工具"]
end
subgraph "核心工具(staitech-common-core)"
JW["JwtUtils<br/>JWT编解码"]
SC["SecurityConstants<br/>安全常量"]
TK["TokenConstants<br/>令牌常量"]
CC["CacheConstants<br/>缓存常量"]
end
subgraph "网关(staitech-gateway)"
AF["AuthFilter<br/>全局认证过滤器"]
end
TC --> SLS
TC --> TS
SLS --> TS
TS --> JW
TS --> CC
AF --> JW
AF --> CC
PA --> AU
```

图表来源
- [TokenController.java:43-194](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L43-L194)
- [SysLoginService.java:55-509](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L55-L509)
- [TokenService.java:28-190](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L28-L190)
- [JwtUtils.java:16-124](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/JwtUtils.java#L16-L124)
- [SecurityConstants.java:8-45](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java#L8-L45)
- [TokenConstants.java:8-26](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/TokenConstants.java#L8-L26)
- [CacheConstants.java:8-25](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/CacheConstants.java#L8-L25)
- [AuthFilter.java:31-159](file://staitech-gateway/filter/AuthFilter.java#L31-L159)
- [PreAuthorizeAspect.java:25-149](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L25-L149)
- [AuthUtil.java:14-158](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthUtil.java#L14-L158)

章节来源
- [TokenController.java:43-194](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L43-L194)
- [SysLoginService.java:55-509](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L55-L509)
- [TokenService.java:28-190](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L28-L190)
- [JwtUtils.java:16-124](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/JwtUtils.java#L16-L124)
- [SecurityConstants.java:8-45](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java#L8-L45)
- [TokenConstants.java:8-26](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/TokenConstants.java#L8-L26)
- [CacheConstants.java:8-25](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/CacheConstants.java#L8-L25)
- [AuthFilter.java:31-159](file://staitech-gateway/filter/AuthFilter.java#L31-L159)
- [PreAuthorizeAspect.java:25-149](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L25-L149)
- [AuthUtil.java:14-158](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthUtil.java#L14-L158)

## 核心组件
- TokenController：对外暴露登录、注册、刷新、登出、获取RSA公钥等REST接口
- SysLoginService：负责登录校验、注册、RSA公钥下发、登录日志记录与密码过期检查
- TokenService：负责JWT令牌的创建、刷新、读取与缓存（Redis）
- JwtUtils：封装JWT的签名、解析、载荷提取
- AuthFilter：网关全局过滤器，校验Authorization头、解析JWT并注入用户上下文
- PreAuthorizeAspect：基于注解的鉴权切面，支持@RequiresLogin/@RequiresPermissions/@RequiresRoles
- AuthUtil：鉴权工具入口，封装角色/权限校验与会话注销
- 常量类：SecurityConstants（请求头、载荷键）、TokenConstants（头名、前缀、密钥）、CacheConstants（过期与刷新阈值）

章节来源
- [TokenController.java:43-194](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L43-L194)
- [SysLoginService.java:55-509](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L55-L509)
- [TokenService.java:28-190](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L28-L190)
- [JwtUtils.java:16-124](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/JwtUtils.java#L16-L124)
- [AuthFilter.java:31-159](file://staitech-gateway/filter/AuthFilter.java#L31-L159)
- [PreAuthorizeAspect.java:25-149](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L25-L149)
- [AuthUtil.java:14-158](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthUtil.java#L14-L158)
- [SecurityConstants.java:8-45](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java#L8-L45)
- [TokenConstants.java:8-26](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/TokenConstants.java#L8-L26)
- [CacheConstants.java:8-25](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/CacheConstants.java#L8-L25)

## 架构总览
下图展示从客户端到认证服务、网关过滤器、JWT解析与Redis缓存的整体流程。

```mermaid
sequenceDiagram
participant C as "客户端"
participant G as "网关过滤器(AuthFilter)"
participant A as "认证服务(TokenController)"
participant S as "登录服务(SysLoginService)"
participant T as "令牌服务(TokenService)"
participant J as "JWT工具(JwtUtils)"
participant R as "Redis缓存"
C->>G : "HTTP请求(含Authorization头)"
G->>G : "校验白名单/提取Token"
G->>J : "解析JWT并校验签名"
J-->>G : "Claims(用户标识/用户名/用户ID)"
G->>R : "按user_key查询在线状态"
R-->>G : "命中/未命中"
alt "未登录或过期"
G-->>C : "401 未授权"
else "已登录"
G->>C : "注入用户上下文头并放行"
C->>A : "调用登录/刷新/登出等接口"
A->>S : "登录校验/注册/公钥获取"
S->>T : "创建/刷新令牌"
T->>J : "生成JWT"
T->>R : "写入Redis(user_key/username)"
J-->>A : "access_token + expires_in"
A-->>C : "统一响应"
end
```

图表来源
- [AuthFilter.java:43-104](file://staitech-gateway/filter/AuthFilter.java#L43-L104)
- [JwtUtils.java:26-41](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/JwtUtils.java#L26-L41)
- [TokenService.java:47-72](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L47-L72)
- [TokenController.java:70-99](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L70-L99)

## 详细组件分析

### 1) 登录/注册/登出/刷新/公钥获取
- 登录接口
  - 方法：POST /login
  - 输入：用户名、密码（经RSA公钥加密后传输）
  - 输出：access_token、expires_in、登录状态
  - 行为：校验用户信息、生成JWT、写入Redis、记录登录日志、可选密码过期提示
- 注册接口
  - 方法：POST /register
  - 输入：用户名、密码
  - 输出：统一响应
- 刷新接口
  - 方法：POST /refresh
  - 输入：Authorization头
  - 行为：若存在登录态，延长Redis中的令牌有效期
- 登出接口
  - 方法：DELETE /logout
  - 输入：Authorization头
  - 行为：根据token注销，清理Redis缓存，记录登出日志
- 公钥获取接口
  - 方法：GET /getPublicKey?userName=...
  - 行为：生成RSA密钥对，公钥返回给客户端，私钥放入Redis并限时缓存

章节来源
- [TokenController.java:57-176](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L57-L176)
- [SysLoginService.java:80-364](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L80-L364)

### 2) JWT令牌生成与验证
- 令牌生成
  - 步骤：TokenService为登录用户生成随机token，写入Redis；同时构造JWT载荷（user_key、user_id、username），使用固定密钥签名生成access_token
  - 载荷键：由SecurityConstants定义
  - 密钥：TokenConstants.SECRET
- 令牌验证
  - 网关过滤器：AuthFilter从Authorization头读取Bearer Token，去除前缀后解析JWT，校验签名与必要字段，并检查Redis中的在线状态
  - 服务端内部：TokenService通过JwtUtils.getUserKey/getId/getName从JWT中提取用户标识，再从Redis读取LoginUser

```mermaid
flowchart TD
Start(["开始"]) --> Parse["解析JWT载荷"]
Parse --> ClaimsOK{"Claims有效？"}
ClaimsOK --> |否| Fail["返回401"]
ClaimsOK --> |是| GetKeys["提取user_key/user_id/username"]
GetKeys --> CheckRedis["Redis中是否存在user_key键"]
CheckRedis --> Exists{"存在且未过期？"}
Exists --> |否| Expired["返回401-登录状态已过期"]
Exists --> |是| Inject["注入用户上下文头并放行"]
Inject --> End(["结束"])
```

图表来源
- [AuthFilter.java:65-103](file://staitech-gateway/filter/AuthFilter.java#L65-L103)
- [JwtUtils.java:38-110](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/JwtUtils.java#L38-L110)
- [TokenService.java:99-110](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L99-L110)

章节来源
- [TokenService.java:47-72](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L47-L72)
- [JwtUtils.java:26-110](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/JwtUtils.java#L26-L110)
- [AuthFilter.java:65-103](file://staitech-gateway/filter/AuthFilter.java#L65-L103)

### 3) 令牌有效期与自动刷新
- 过期时间：CacheConstants.EXPIRATION（分钟）
- 刷新阈值：CacheConstants.REFRESH_TIME（提前120分钟触发刷新）
- 刷新策略：
  - 登录时：写入Redis，建立user_key与username双向映射
  - 访问时：当剩余有效期小于等于阈值，自动刷新Redis过期时间
  - 显式刷新：调用/refresh接口，延长当前登录态

章节来源
- [CacheConstants.java:10-24](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/CacheConstants.java#L10-L24)
- [TokenService.java:134-185](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L134-L185)

### 4) 权限注解与鉴权切面
- @RequiresLogin：标注方法需已登录
- @RequiresPermissions：标注所需权限码数组，支持逻辑AND/OR
- @RequiresRoles：标注所需角色标识数组，支持逻辑AND/OR
- 切面PreAuthorizeAspect在方法执行前读取注解并委托AuthUtil进行校验
- AuthUtil封装具体校验逻辑（角色/权限/登录态），未满足条件将抛出对应异常

```mermaid
classDiagram
class PreAuthorizeAspect {
+pointcut()
+around(joinPoint) Object
+checkMethodAnnotation(method, specialId) void
}
class AuthUtil {
+checkLogin() void
+checkRole(RequiresRoles) void
+checkPermi(RequiresPermissions) void
+checkSpecialPermi(RequiresSpecialPermissions, Long) void
+hasRole(String) boolean
+hasPermi(String) boolean
+logout() void
+logoutByToken(String) void
+verifyLoginUserExpire(LoginUser) void
}
class RequiresLogin
class RequiresPermissions {
+value() String[]
+logical() Logical
}
class RequiresRoles {
+value() String[]
+logical() Logical
}
PreAuthorizeAspect --> AuthUtil : "调用鉴权"
RequiresLogin <.. PreAuthorizeAspect : "被扫描"
RequiresPermissions <.. PreAuthorizeAspect : "被扫描"
RequiresRoles <.. PreAuthorizeAspect : "被扫描"
```

图表来源
- [PreAuthorizeAspect.java:25-149](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L25-L149)
- [AuthUtil.java:14-158](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthUtil.java#L14-L158)
- [RequiresLogin.java:8-18](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresLogin.java#L8-L18)
- [RequiresPermissions.java:8-25](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresPermissions.java#L8-L25)
- [RequiresRoles.java:8-25](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresRoles.java#L8-L25)

章节来源
- [PreAuthorizeAspect.java:25-149](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L25-L149)
- [AuthUtil.java:14-158](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthUtil.java#L14-L158)
- [RequiresLogin.java:8-18](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresLogin.java#L8-L18)
- [RequiresPermissions.java:8-25](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresPermissions.java#L8-L25)
- [RequiresRoles.java:8-25](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresRoles.java#L8-L25)

### 5) 认证中间件与安全策略
- 请求头规范
  - Authorization: Bearer {access_token}
  - 网关过滤器会裁剪前缀，仅接受标准Bearer格式
- 网关侧策略
  - 白名单跳过校验
  - 解析JWT并校验签名
  - 校验Redis在线状态
  - 注入用户上下文头（user_key、user_id、username）
- 服务侧策略
  - TokenService统一管理令牌生命周期与Redis缓存
  - 登录/刷新/登出均与Redis状态保持一致

章节来源
- [TokenConstants.java:13-18](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/TokenConstants.java#L13-L18)
- [AuthFilter.java:134-153](file://staitech-gateway/filter/AuthFilter.java#L134-L153)
- [SecurityConstants.java:23-43](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java#L23-L43)
- [TokenService.java:121-132](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L121-L132)

## 依赖关系分析
- TokenController依赖SysLoginService与TokenService
- SysLoginService依赖远程用户/日志服务、Redis、JWT工具
- TokenService依赖JwtUtils与RedisService
- AuthFilter依赖JwtUtils与RedisService
- PreAuthorizeAspect依赖AuthUtil与注解

```mermaid
graph LR
TC["TokenController"] --> SLS["SysLoginService"]
TC --> TS["TokenService"]
SLS --> TS
TS --> JW["JwtUtils"]
AF["AuthFilter"] --> JW
AF --> CC["CacheConstants"]
PA["PreAuthorizeAspect"] --> AU["AuthUtil"]
```

图表来源
- [TokenController.java:47-55](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L47-L55)
- [SysLoginService.java:55-78](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L55-L78)
- [TokenService.java:28-44](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L28-L44)
- [JwtUtils.java:16-29](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/JwtUtils.java#L16-L29)
- [AuthFilter.java:31-44](file://staitech-gateway/filter/AuthFilter.java#L31-L44)
- [PreAuthorizeAspect.java:25-49](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L25-L49)
- [AuthUtil.java:14-18](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthUtil.java#L14-L18)

章节来源
- [TokenController.java:47-55](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L47-L55)
- [SysLoginService.java:55-78](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L55-L78)
- [TokenService.java:28-44](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L28-L44)
- [JwtUtils.java:16-29](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/JwtUtils.java#L16-L29)
- [AuthFilter.java:31-44](file://staitech-gateway/filter/AuthFilter.java#L31-L44)
- [PreAuthorizeAspect.java:25-49](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L25-L49)
- [AuthUtil.java:14-18](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthUtil.java#L14-L18)

## 性能与安全特性
- 性能
  - JWT无状态，避免数据库频繁查询
  - Redis缓存用户态，减少重复解析与查询
  - 到期前自动刷新，降低频繁登录开销
- 安全
  - 固定密钥签名，网关与服务端共享同一密钥
  - 登录态以user_key为键，支持按用户维度快速清理
  - 白名单机制配合网关过滤器，仅对受保护资源校验
  - 登录失败计数与封禁策略由业务侧控制

[本节为通用指导，不直接分析具体文件]

## 故障排查指南
- 401 未授权
  - 无Authorization头或格式错误：确认请求头为“Bearer {token}”
  - JWT无法解析或签名不正确：核对密钥与签名算法
  - 登录状态已过期：调用/refresh或重新登录
- 登录失败
  - 用户名/密码长度不符、用户不存在、账户被禁用、密码错误次数超限
  - 可通过登录日志定位原因
- 注解鉴权失败
  - 确认方法上注解参数与用户实际角色/权限匹配
  - 检查逻辑AND/OR是否符合预期

章节来源
- [AuthFilter.java:61-95](file://staitech-gateway/filter/AuthFilter.java#L61-L95)
- [SysLoginService.java:80-140](file://staitech-auth/src/main/java/cn/staitech/auth/service/SysLoginService.java#L80-L140)
- [PreAuthorizeAspect.java:123-147](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L123-L147)

## 结论
本认证授权方案采用JWT+Redis的组合，结合网关过滤器与注解切面实现前后端一体化的安全控制。通过标准化的请求头、严格的令牌校验与自动刷新机制，既保证了安全性也兼顾了性能与易用性。建议在生产环境统一管理密钥、合理设置过期与刷新阈值，并完善登录失败策略与审计日志。

[本节为总结，不直接分析具体文件]

## 附录：接口清单与示例

### 接口清单
- POST /login
  - 功能：用户登录
  - 请求体：用户名、密码（RSA加密）
  - 响应：access_token、expires_in、登录状态
- POST /refresh
  - 功能：刷新令牌有效期
  - 请求头：Authorization: Bearer {token}
  - 响应：统一响应
- DELETE /logout
  - 功能：用户登出
  - 请求头：Authorization: Bearer {token}
  - 响应：统一响应
- POST /register
  - 功能：用户注册
  - 请求体：用户名、密码
  - 响应：统一响应
- GET /getPublicKey?userName={用户名}
  - 功能：获取RSA公钥
  - 响应：公钥信息

章节来源
- [TokenController.java:57-176](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L57-L176)
- [bootstrap.yml:1-39](file://staitech-auth/src/main/resources/bootstrap.yml#L1-L39)

### 请求头与令牌格式
- Authorization: Bearer {access_token}
- 令牌载荷包含：user_key、user_id、username
- 密钥与前缀：TokenConstants.SECRET、TokenConstants.PREFIX

章节来源
- [TokenConstants.java:13-23](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/TokenConstants.java#L13-L23)
- [SecurityConstants.java:13-38](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java#L13-L38)

### 统一响应结构
- 成功：包含业务数据与消息
- 失败：包含错误码与消息
- 建议：客户端统一解析R对象的code/msg/data字段

章节来源
- [TokenController.java:57-176](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L57-L176)