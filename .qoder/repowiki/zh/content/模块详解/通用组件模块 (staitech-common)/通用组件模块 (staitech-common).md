# 通用组件模块 (staitech-common)

<cite>
**本文引用的文件**
- [R.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java)
- [BaseController.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/controller/BaseController.java)
- [SecurityUtils.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java)
- [RedisService.java](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/service/RedisService.java)
- [LogAspect.java](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/aspect/LogAspect.java)
- [PreAuthorizeAspect.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java)
- [DataScopeAspect.java](file://staitech-common/staitech-common-datascope/src/main/java/cn/staitech/common/datascope/aspect/DataScopeAspect.java)
- [Master.java](file://staitech-common/staitech-common-datasource/src/main/java/cn/staitech/common/datasource/annotation/Master.java)
- [Slave.java](file://staitech-common/staitech-common-datasource/src/main/java/cn/staitech/common/datasource/annotation/Slave.java)
- [SwaggerAutoConfiguration.java](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java)
- [Constants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/Constants.java)
- [RedisConfig.java](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/configure/RedisConfig.java)
- [RequiresPermissions.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresPermissions.java)
- [DataScope.java](file://staitech-common/staitech-common-datascope/src/main/java/cn/staitech/common/datascope/annotation/DataScope.java)
- [pom.xml](file://staitech-common/pom.xml)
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
本文件面向“通用组件模块（staitech-common）”，系统性梳理并说明以下组件的设计理念与使用方法：
- 统一响应包装 R<T>
- 控制器基类 BaseController
- 安全工具类 SecurityUtils
- Redis 缓存服务 RedisService
- 日志切面 LogAspect
- 安全认证组件（基于注解鉴权 PreAuthorizeAspect）
- 数据权限组件（DataScopeAspect）
- 多数据源组件（Master/Slave 注解）
- Swagger 文档组件（SwaggerAutoConfiguration）

文档同时提供组件配置要点、扩展接口说明、集成示例思路、最佳实践与性能优化建议，帮助开发者快速落地与稳定运行。

## 项目结构
staitech-common 作为聚合模块，按功能拆分为多个子模块，每个子模块聚焦单一能力域：
- core：统一响应、基础控制器、常量、工具类等
- security：注解鉴权、拦截器、Token 服务、安全工具类
- redis：Redis 配置与通用缓存服务
- log：操作日志切面、异步日志服务、ES 存储
- datascope：数据权限切面
- datasource：主从数据源注解
- swagger：Swagger 自动配置

```mermaid
graph TB
subgraph "通用组件模块"
CORE["core<br/>统一响应/控制器/常量/工具"]
SEC["security<br/>注解鉴权/拦截器/安全工具"]
REDIS["redis<br/>Redis配置/缓存服务"]
LOG["log<br/>日志切面/异步日志/ES"]
DATASCOPE["datascope<br/>数据权限切面"]
DATASOURCE["datasource<br/>主从数据源注解"]
SWAGGER["swagger<br/>Swagger自动配置"]
end
CORE --> SEC
CORE --> REDIS
CORE --> LOG
CORE --> DATASCOPE
CORE --> DATASOURCE
CORE --> SWAGGER
```

图表来源
- [pom.xml:11-18](file://staitech-common/pom.xml#L11-L18)

章节来源
- [pom.xml:11-18](file://staitech-common/pom.xml#L11-L18)

## 核心组件
本节聚焦六大核心组件：统一响应、控制器基类、安全工具、Redis 缓存、日志切面、注解鉴权。

- 统一响应 R<T>
  - 设计目标：标准化接口返回结构，统一状态码与消息语义，支持泛型数据封装与可选加密字段。
  - 关键点：提供成功/失败的静态工厂方法，内部含 code/msg/data/encrypt 字段，便于前端统一处理。
  - 参考路径：[R.java:12-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L12-L120)

- 控制器基类 BaseController
  - 设计目标：统一处理分页、表格数据封装、Ajax 结果返回、日期绑定等。
  - 关键点：提供 startPage/clearPage/getDataTable/toAjax/success/error 等便捷方法，减少重复代码。
  - 参考路径：[BaseController.java:23-115](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/controller/BaseController.java#L23-L115)

- 安全工具类 SecurityUtils
  - 设计目标：从上下文中获取登录用户、角色、组织机构、Token 等，提供密码加密与匹配。
  - 关键点：结合 SecurityContextHolder 与 ServletUtils，屏蔽外部依赖，提供 isAdmin/encryptPassword/matchesPassword 等常用方法。
  - 参考路径：[SecurityUtils.java:22-163](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java#L22-L163)

- Redis 缓存服务 RedisService
  - 设计目标：围绕 RedisTemplate 提供常用缓存操作，覆盖 String/List/Set/Hash 等多种数据结构。
  - 关键点：支持过期时间设置、批量删除、keys 查询、多类型读写，满足高并发场景下的缓存需求。
  - 参考路径：[RedisService.java:23-257](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/service/RedisService.java#L23-L257)

- 日志切面 LogAspect
  - 设计目标：基于 AOP 记录操作日志，包括请求/响应参数、异常信息、用户信息、IP 地址、URL、方法等，并异步入库与 ES 写入。
  - 关键点：通过注解 @Log 控制是否保存请求/响应数据，过滤敏感对象（如文件、请求/响应对象），异步落库避免阻塞。
  - 参考路径：[LogAspect.java:45-280](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/aspect/LogAspect.java#L45-L280)

- 注解鉴权 PreAuthorizeAspect
  - 设计目标：基于注解进行登录、角色、权限与特殊权限校验，环绕切入目标方法。
  - 关键点：通过反射解析入参中的特殊标识（如 specialId），结合 AuthUtil 完成鉴权，支持 AND/OR 逻辑组合。
  - 参考路径：[PreAuthorizeAspect.java:28-149](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L28-L149)

章节来源
- [R.java:12-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L12-L120)
- [BaseController.java:23-115](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/controller/BaseController.java#L23-L115)
- [SecurityUtils.java:22-163](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java#L22-L163)
- [RedisService.java:23-257](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/service/RedisService.java#L23-L257)
- [LogAspect.java:45-280](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/aspect/LogAspect.java#L45-L280)
- [PreAuthorizeAspect.java:28-149](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L28-L149)

## 架构总览
下图展示通用组件模块各子模块之间的交互关系与职责边界，以及与业务模块的协作方式。

```mermaid
graph TB
CLIENT["客户端/网关"] --> CTRL["控制器层(BaseController)"]
CTRL --> SVC["业务服务层"]
SVC --> AUTH["安全工具(SecurityUtils)"]
SVC --> CACHE["缓存服务(RedisService)"]
SVC --> LOGA["日志切面(LogAspect)"]
SVC --> DS["数据权限(DataScopeAspect)"]
SVC --> DSRC["多数据源注解(Master/Slave)"]
AUTH --> TOKEN["Token/上下文"]
CACHE --> REDIS["Redis"]
LOGA --> DB["数据库/ES"]
subgraph "通用组件"
CTRL
AUTH
CACHE
LOGA
DS
DSRC
end
```

图表来源
- [BaseController.java:23-115](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/controller/BaseController.java#L23-L115)
- [SecurityUtils.java:22-163](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java#L22-L163)
- [RedisService.java:23-257](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/service/RedisService.java#L23-L257)
- [LogAspect.java:45-280](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/aspect/LogAspect.java#L45-L280)
- [DataScopeAspect.java:24-129](file://staitech-common/staitech-common-datascope/src/main/java/cn/staitech/common/datascope/aspect/DataScopeAspect.java#L24-L129)
- [Master.java:18-22](file://staitech-common/staitech-common-datasource/src/main/java/cn/staitech/common/datasource/annotation/Master.java#L18-L22)
- [Slave.java:18-22](file://staitech-common/staitech-common-datasource/src/main/java/cn/staitech/common/datasource/annotation/Slave.java#L18-L22)

## 详细组件分析

### 统一响应 R<T> 设计与使用
- 设计要点
  - 泛型封装：统一返回 data 字段，便于强类型消费。
  - 状态码常量：继承 Constants 中 SUCCESS/FAIL，保持前后端一致。
  - 加密字段：可选的 encrypt 字段，配合接口加解密策略使用。
- 使用建议
  - 控制器层统一返回 R<T>/AjaxResult，避免分散的返回体。
  - 失败场景优先使用 R.fail(code,msg)，便于前端识别与提示。
- 参考路径
  - [R.java:12-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L12-L120)
  - [Constants.java:48-53](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/Constants.java#L48-L53)

```mermaid
classDiagram
class R_T_ {
+int code
+String msg
+T data
+String encrypt
+ok() R_T_
+ok(data) R_T_
+fail() R_T_
+fail(code,msg) R_T_
}
```

图表来源
- [R.java:12-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L12-L120)

章节来源
- [R.java:12-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L12-L120)
- [Constants.java:48-53](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/Constants.java#L48-L53)

### 控制器基类 BaseController
- 设计要点
  - 统一分页：startPage/clearPage 与 PageHelper 协作，避免线程变量污染。
  - 表格封装：getDataTable 自动填充 total/rows/code/msg。
  - Ajax 结果：toAjax 支持布尔与影响行数两种返回。
  - 日期绑定：自动将字符串转为 Date，提升兼容性。
- 使用建议
  - 所有控制器继承 BaseController，复用统一分页与返回封装。
  - 分页查询务必在查询前调用 startPage，在查询后清理 clearPage。
- 参考路径
  - [BaseController.java:23-115](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/controller/BaseController.java#L23-L115)

```mermaid
flowchart TD
Start(["进入控制器方法"]) --> Bind["initBinder 绑定日期"]
Bind --> Page["startPage 启动分页"]
Page --> Query["执行业务查询"]
Query --> Wrap["getDataTable 包装表格数据"]
Wrap --> End(["返回 AjaxResult"])
```

图表来源
- [BaseController.java:29-65](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/controller/BaseController.java#L29-L65)

章节来源
- [BaseController.java:23-115](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/controller/BaseController.java#L23-L115)

### 安全工具类 SecurityUtils
- 设计要点
  - 上下文获取：从 SecurityContextHolder 获取 LoginUser、角色、组织机构等。
  - Token 处理：支持从 Header 获取并裁剪前缀，适配不同前端配置。
  - 密码处理：BCrypt 加密与匹配，保证密码安全。
  - 管理员判定：isAdmin 快速判断内置管理员。
- 使用建议
  - 在业务方法中通过 SecurityUtils.get() 获取用户信息，避免直接依赖上下文。
  - 密码入库前必须加密，比较时使用 matchesPassword。
- 参考路径
  - [SecurityUtils.java:22-163](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java#L22-L163)

```mermaid
sequenceDiagram
participant C as "控制器"
participant S as "SecurityUtils"
participant CTX as "SecurityContextHolder"
participant U as "LoginUser"
C->>S : getLoginUser()
S->>CTX : get(LOGIN_USER, LoginUser.class)
CTX-->>S : LoginUser
S-->>C : LoginUser
```

图表来源
- [SecurityUtils.java:91-94](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java#L91-L94)

章节来源
- [SecurityUtils.java:22-163](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java#L22-L163)

### Redis 缓存服务 RedisService
- 设计要点
  - 多数据结构：Value/List/Set/Hash 操作封装，支持泛型读取与写入。
  - 过期控制：统一 expire/getExpire 接口，支持秒级与自定义单位。
  - 批量操作：deleteObject 支持集合批量删除，keys 支持通配查询。
  - 序列化：RedisConfig 使用 FastJson2 与 String 序列化，兼顾性能与可读性。
- 使用建议
  - 缓存 Key 命名规范：使用 Constants 中的前缀常量，避免冲突。
  - 敏感数据建议开启过期时间，避免内存泄漏。
- 参考路径
  - [RedisService.java:23-257](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/service/RedisService.java#L23-L257)
  - [RedisConfig.java:18-41](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/configure/RedisConfig.java#L18-L41)

```mermaid
classDiagram
class RedisService {
+setCacheObject(key,value)
+setCacheObject(key,value,timeout,timeUnit)
+expire(key,timeout)
+getCacheObject(key)
+deleteObject(key)
+setCacheList(key,dataList)
+getCacheList(key)
+setCacheSet(key,dataSet)
+getCacheSet(key)
+setCacheMap(key,dataMap)
+getCacheMap(key)
+setCacheMapValue(key,hKey,value)
+getCacheMapValue(key,hKey)
+keys(pattern)
}
```

图表来源
- [RedisService.java:23-257](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/service/RedisService.java#L23-L257)

章节来源
- [RedisService.java:23-257](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/service/RedisService.java#L23-L257)
- [RedisConfig.java:18-41](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/configure/RedisConfig.java#L18-L41)

### 日志切面 LogAspect
- 设计要点
  - 切点：基于 @Log 注解，支持返回后与异常后两类增强。
  - 数据采集：自动获取 IP、URL、方法、请求方式、用户信息、请求/响应参数、异常信息。
  - 异步落库：通过 AsyncLogService 异步写入数据库，降低主流程开销。
  - ES 写入：将操作日志同步写入 ES，支持检索与审计。
- 使用建议
  - 对关键业务方法添加 @Log 注解，合理选择 isSaveRequestData/isSaveResponseData。
  - 避免记录大对象或敏感字段，必要时在切面中过滤。
- 参考路径
  - [LogAspect.java:45-280](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/aspect/LogAspect.java#L45-L280)

```mermaid
sequenceDiagram
participant C as "控制器"
participant A as "LogAspect"
participant S as "AsyncLogService"
participant ES as "OperLogESRepository"
C->>A : 方法调用
A->>A : 解析注解与请求参数
A->>S : 异步保存操作日志
A->>ES : 写入ES文档
A-->>C : 返回结果
A->>A : 捕获异常并记录
```

图表来源
- [LogAspect.java:58-123](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/aspect/LogAspect.java#L58-L123)

章节来源
- [LogAspect.java:45-280](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/aspect/LogAspect.java#L45-L280)

### 注解鉴权 PreAuthorizeAspect
- 设计要点
  - 切点：拦截 RequiresLogin/RequiresPermissions/RequiresRoles/RequiresSpecialPermissions 注解。
  - 反射解析：从入参中提取特殊标识（如 specialId），用于特殊权限校验。
  - 鉴权执行：调用 AuthUtil 完成登录态、角色、权限与特殊权限校验。
- 使用建议
  - 对需要权限控制的接口添加相应注解，避免硬编码校验逻辑。
  - logical 属性支持 AND/OR 组合，按需配置。
- 参考路径
  - [PreAuthorizeAspect.java:28-149](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L28-L149)
  - [RequiresPermissions.java:15-25](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresPermissions.java#L15-L25)

```mermaid
flowchart TD
Enter(["方法调用"]) --> Parse["@annotation 解析"]
Parse --> Reflect["反射获取入参字段"]
Reflect --> CheckLogin{"@RequiresLogin?"}
CheckLogin --> |是| AuthLogin["AuthUtil.checkLogin()"]
CheckLogin --> |否| CheckRole{"@RequiresRoles?"}
AuthLogin --> CheckRole
CheckRole --> |是| AuthRole["AuthUtil.checkRole()"]
CheckRole --> |否| CheckPermi{"@RequiresPermissions?"}
AuthRole --> CheckPermi
CheckPermi --> |是| AuthPermi["AuthUtil.checkPermi()"]
CheckPermi --> |否| CheckSpecial{"@RequiresSpecialPermissions?"}
AuthPermi --> CheckSpecial
CheckSpecial --> |是| AuthSpecial["AuthUtil.checkSpecialPermi(specialId)"]
CheckSpecial --> |否| Proceed["执行原方法"]
AuthSpecial --> Proceed
```

图表来源
- [PreAuthorizeAspect.java:58-147](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L58-L147)

章节来源
- [PreAuthorizeAspect.java:28-149](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L28-L149)
- [RequiresPermissions.java:15-25](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresPermissions.java#L15-L25)

### 数据权限组件 DataScopeAspect
- 设计要点
  - 切点：拦截标注 @DataScope 的方法，前置增强。
  - 角色维度：支持全部、自定义、部门、部门及以下、仅本人五种数据范围。
  - SQL 拼接：根据用户角色动态拼接 dataScope 条件，注入到 BaseEntity.params 中。
- 使用建议
  - Mapper 层 SQL 中读取 params.dataScope 并拼接到 where 条件。
  - 注意清理旧条件，避免重复叠加。
- 参考路径
  - [DataScopeAspect.java:24-129](file://staitech-common/staitech-common-datascope/src/main/java/cn/staitech/common/datascope/aspect/DataScopeAspect.java#L24-L129)
  - [DataScope.java:17-28](file://staitech-common/staitech-common-datascope/src/main/java/cn/staitech/common/datascope/annotation/DataScope.java#L17-L28)

```mermaid
flowchart TD
Before(["方法前置"]) --> GetUser["获取当前登录用户"]
GetUser --> IsAdmin{"是否管理员?"}
IsAdmin --> |是| Skip["跳过数据权限过滤"]
IsAdmin --> |否| BuildSQL["遍历角色构建dataScope SQL"]
BuildSQL --> Inject["注入到BaseEntity.params.dataScope"]
Inject --> Proceed["继续执行方法"]
```

图表来源
- [DataScopeAspect.java:55-116](file://staitech-common/staitech-common-datascope/src/main/java/cn/staitech/common/datascope/aspect/DataScopeAspect.java#L55-L116)

章节来源
- [DataScopeAspect.java:24-129](file://staitech-common/staitech-common-datascope/src/main/java/cn/staitech/common/datascope/aspect/DataScopeAspect.java#L24-L129)
- [DataScope.java:17-28](file://staitech-common/staitech-common-datascope/src/main/java/cn/staitech/common/datascope/annotation/DataScope.java#L17-L28)

### 多数据源组件 Master/Slave
- 设计要点
  - 注解封装：@Master/@Slave 基于 Dynamic-DS 的 @DS("master"/"slave") 实现。
  - 使用方式：在 Service/Controller 方法上标注，切换到对应数据源。
- 使用建议
  - 读写分离：写操作标注 @Master，读操作标注 @Slave。
  - 配置中心：确保 application.yml 中已正确配置 master/slave 数据源。
- 参考路径
  - [Master.java:18-22](file://staitech-common/staitech-common-datasource/src/main/java/cn/staitech/common/datasource/annotation/Master.java#L18-L22)
  - [Slave.java:18-22](file://staitech-common/staitech-common-datasource/src/main/java/cn/staitech/common/datasource/annotation/Slave.java#L18-L22)

章节来源
- [Master.java:18-22](file://staitech-common/staitech-common-datasource/src/main/java/cn/staitech/common/datasource/annotation/Master.java#L18-L22)
- [Slave.java:18-22](file://staitech-common/staitech-common-datasource/src/main/java/cn/staitech/common/datasource/annotation/Slave.java#L18-L22)

### Swagger 文档组件 SwaggerAutoConfiguration
- 设计要点
  - 自动装配：基于条件注解 ConditionalOnProperty 控制开关。
  - 安全配置：默认启用 Authorization 头传递 token 的安全方案。
  - 路径选择：支持 basePackage、basePath、excludePath 精准控制扫描范围。
- 使用建议
  - 在开发环境开启 swagger.enabled=true，生产关闭以避免泄露。
  - 如需跨域或自定义 Host，通过 SwaggerProperties 配置。
- 参考路径
  - [SwaggerAutoConfiguration.java:31-130](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java#L31-L130)

章节来源
- [SwaggerAutoConfiguration.java:31-130](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java#L31-L130)

## 依赖分析
- 模块内聚与耦合
  - core 为最底层模块，被其他模块广泛依赖（security/log/datascope/datasource/redis/swagger）。
  - security 与 log 之间存在弱耦合：security 提供用户上下文，log 使用 security 工具获取用户信息。
  - redis 与 log：log 可能异步写入 ES，但不直接依赖 redis。
  - datasource 与 datascope：二者均作用于数据访问层，前者控制数据源路由，后者控制 SQL 条件。
- 外部依赖
  - Spring AOP、Spring MVC、Spring Security、Redis、PageHelper、Dynamic-DS、Swagger。
- 潜在循环依赖
  - 未发现模块间循环依赖，各模块职责清晰。

```mermaid
graph LR
CORE["core"] --> SEC["security"]
CORE --> LOG["log"]
CORE --> DATASCOPE["datascope"]
CORE --> DATASOURCE["datasource"]
CORE --> REDIS["redis"]
CORE --> SWAGGER["swagger"]
```

图表来源
- [pom.xml:11-18](file://staitech-common/pom.xml#L11-L18)

章节来源
- [pom.xml:11-18](file://staitech-common/pom.xml#L11-L18)

## 性能考虑
- 统一响应与控制器
  - 使用 BaseController 的分页封装，避免一次性加载全量数据，结合前端分页控件。
- Redis 缓存
  - 合理设置过期时间，避免热点 Key 长期驻留；对大对象使用压缩或分片存储。
  - 批量操作使用 pipeline 或批量命令，减少网络往返。
- 日志切面
  - 控制请求/响应参数保存范围，避免大对象与敏感信息进入日志。
  - 异步落库与 ES 写入，注意队列容量与重试策略。
- 注解鉴权
  - 避免在高频路径中频繁反射解析入参，必要时缓存注解元信息。
- 数据权限
  - SQL 条件拼接尽量简洁，避免复杂子查询导致慢查询。
- 多数据源
  - 读写分离时注意一致性问题，必要时在事务中固定数据源。

## 故障排查指南
- 统一响应
  - 若前端报错“缺少 data 字段”，检查控制器是否使用 BaseController 的返回封装。
  - 参考路径：[R.java:12-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L12-L120)
- 控制器基类
  - 分页异常：确认 startPage/clearPage 是否成对出现，避免线程变量污染。
  - 参考路径：[BaseController.java:43-52](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/controller/BaseController.java#L43-L52)
- 安全工具
  - Token 无效：检查请求头是否携带 Authorization，是否包含前缀并被正确裁剪。
  - 参考路径：[SecurityUtils.java:107-125](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java#L107-L125)
- Redis 缓存
  - 序列化异常：确认 RedisConfig 的序列化器配置与对象类型匹配。
  - 参考路径：[RedisConfig.java:20-39](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/configure/RedisConfig.java#L20-L39)
- 日志切面
  - 日志缺失：确认方法上是否添加 @Log 注解，以及 isSaveRequestData/isSaveResponseData 配置。
  - 参考路径：[LogAspect.java:58-123](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/aspect/LogAspect.java#L58-L123)
- 注解鉴权
  - 权限不足：检查注解 value 与 logical 配置，确认用户角色与权限是否正确下发。
  - 参考路径：[PreAuthorizeAspect.java:123-147](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L123-L147)
- 数据权限
  - 查询为空：检查角色 dataScope 配置与 SQL 注入条件，确认 BaseEntity.params.dataScope 是否正确拼接。
  - 参考路径：[DataScopeAspect.java:81-116](file://staitech-common/staitech-common-datascope/src/main/java/cn/staitech/common/datascope/aspect/DataScopeAspect.java#L81-L116)
- 多数据源
  - 读写混用：确认方法上是否标注正确的 @Master/@Slave，避免读到旧数据。
  - 参考路径：[Master.java:18-22](file://staitech-common/staitech-common-datasource/src/main/java/cn/staitech/common/datasource/annotation/Master.java#L18-L22)

章节来源
- [R.java:12-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L12-L120)
- [BaseController.java:43-52](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/controller/BaseController.java#L43-L52)
- [SecurityUtils.java:107-125](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java#L107-L125)
- [RedisConfig.java:20-39](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/configure/RedisConfig.java#L20-L39)
- [LogAspect.java:58-123](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/aspect/LogAspect.java#L58-L123)
- [PreAuthorizeAspect.java:123-147](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L123-L147)
- [DataScopeAspect.java:81-116](file://staitech-common/staitech-common-datascope/src/main/java/cn/staitech/common/datascope/aspect/DataScopeAspect.java#L81-L116)
- [Master.java:18-22](file://staitech-common/staitech-common-datasource/src/main/java/cn/staitech/common/datasource/annotation/Master.java#L18-L22)

## 结论
staitech-common 通过模块化设计实现了统一响应、安全鉴权、缓存、日志、数据权限与多数据源等横切能力，具备良好的可扩展性与稳定性。遵循本文的最佳实践与性能建议，可在保证安全与可观测性的前提下，显著提升开发效率与系统性能。

## 附录
- 集成示例思路
  - 控制器层：继承 BaseController，使用 R<T>/AjaxResult 返回统一结构。
  - 安全层：在接口上添加 @RequiresPermissions/@RequiresRoles 等注解，结合 SecurityUtils 获取用户信息。
  - 缓存层：通过 RedisService 缓存热点数据，设置合理过期时间。
  - 日志层：对关键业务添加 @Log 注解，异步记录操作日志。
  - 数据权限：在查询方法上添加 @DataScope，确保 SQL 条件正确注入。
  - 多数据源：写操作标注 @Master，读操作标注 @Slave。
  - 文档层：开启 swagger.enabled，配置 SwaggerProperties，统一接口文档风格。
- 扩展接口建议
  - 自定义响应体：在 R<T> 基础上增加业务特定字段（如 traceId）。
  - 自定义鉴权规则：在 AuthUtil 中扩展新的校验逻辑，PreAuthorizeAspect 保持注解驱动。
  - 自定义缓存策略：在 RedisService 增加二级缓存/本地缓存策略。
  - 自定义日志字段：在 LogAspect 中扩展更多上下文字段（如租户、项目等）。
  - 自定义数据权限：在 DataScopeAspect 中扩展角色维度或新增过滤条件。