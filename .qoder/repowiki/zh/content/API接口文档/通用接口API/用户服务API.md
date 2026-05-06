# 用户服务API

<cite>
**本文引用的文件**
- [RemoteUserService.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteUserService.java)
- [SysUserController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java)
- [R.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java)
- [SecurityConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java)
- [ServiceNameConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/ServiceNameConstants.java)
- [RemoteUserFallbackFactory.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/factory/RemoteUserFallbackFactory.java)
- [FeignAutoConfiguration.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/feign/FeignAutoConfiguration.java)
- [ChangeStatusIn.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/ChangeStatusIn.java)
- [SysUser.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysUser.java)
- [UserQeuryOut.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/UserQeuryOut.java)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能与可用性考虑](#性能与可用性考虑)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介
本文件面向“用户服务API”的使用者与集成方，系统性梳理远程用户服务接口规范，覆盖用户信息查询、注册、状态变更等核心能力，并对 OpenFeign 客户端配置、请求头参数 SecurityConstants.FROM_SOURCE 的作用与传递方式、统一响应体 R<T> 的使用与错误处理策略进行深入说明。同时提供 GET、POST、PUT 等不同 HTTP 方法的典型调用示例，帮助快速对接与排障。

## 项目结构
用户服务API由“远程接口定义”“系统模块控制器实现”“统一响应体”“安全常量与服务名常量”“Feign自动装配与回退工厂”等部分组成，形成清晰的分层与职责边界。

```mermaid
graph TB
subgraph "API定义层"
A["RemoteUserService.java<br/>远程用户服务接口"]
B["RemoteUserFallbackFactory.java<br/>回退工厂"]
end
subgraph "实现层"
C["SysUserController.java<br/>系统模块控制器"]
end
subgraph "基础设施"
D["R.java<br/>统一响应体"]
E["SecurityConstants.java<br/>安全常量"]
F["ServiceNameConstants.java<br/>服务名常量"]
G["FeignAutoConfiguration.java<br/>Feign自动装配"]
end
A --> C
A --> B
A --> E
A --> F
G --> A
D --> A
D --> C
```

图示来源
- [RemoteUserService.java:1-75](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteUserService.java#L1-L75)
- [RemoteUserFallbackFactory.java:1-80](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/factory/RemoteUserFallbackFactory.java#L1-L80)
- [SysUserController.java:1-289](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L1-L289)
- [R.java:1-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L1-L120)
- [SecurityConstants.java:1-45](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java#L1-L45)
- [ServiceNameConstants.java:1-36](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/ServiceNameConstants.java#L1-L36)
- [FeignAutoConfiguration.java:1-21](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/feign/FeignAutoConfiguration.java#L1-L21)

章节来源
- [RemoteUserService.java:1-75](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteUserService.java#L1-L75)
- [SysUserController.java:1-289](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L1-L289)
- [R.java:1-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L1-L120)
- [SecurityConstants.java:1-45](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java#L1-L45)
- [ServiceNameConstants.java:1-36](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/ServiceNameConstants.java#L1-L36)
- [FeignAutoConfiguration.java:1-21](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/feign/FeignAutoConfiguration.java#L1-L21)

## 核心组件
- 远程用户服务接口 RemoteUserService：定义用户信息查询、注册、状态变更、组织授权查询等远程调用契约，使用 OpenFeign 注解声明 HTTP 路径与方法，并通过 @FeignClient 指定目标服务名与回退工厂。
- 统一响应体 R<T>：封装 code、msg、data、encrypt 字段，提供 ok()/fail() 系列静态方法，作为所有接口返回值的统一载体。
- 安全常量 SecurityConstants：定义请求头键名 FROM_SOURCE（用于标识请求来源）、INNER（内部请求标记）等。
- 服务名常量 ServiceNameConstants：定义系统服务的服务名 SYSTEM_SERVICE，供 @FeignClient 使用。
- 回退工厂 RemoteUserFallbackFactory：在下游不可用或异常时，返回带错误信息的 R<T>，保障上游稳定。
- Feign 自动装配 FeignAutoConfiguration：注册 RequestInterceptor，确保请求头透传与上下文注入。

章节来源
- [RemoteUserService.java:18-75](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteUserService.java#L18-L75)
- [R.java:7-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L7-L120)
- [SecurityConstants.java:25-44](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java#L25-L44)
- [ServiceNameConstants.java:10-27](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/ServiceNameConstants.java#L10-L27)
- [RemoteUserFallbackFactory.java:18-80](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/factory/RemoteUserFallbackFactory.java#L18-L80)
- [FeignAutoConfiguration.java:12-21](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/feign/FeignAutoConfiguration.java#L12-L21)

## 架构总览
用户服务API采用“远程接口 + 控制器实现 + 统一响应 + Feign回退”的分层设计。调用链路如下：

```mermaid
sequenceDiagram
participant Caller as "调用方"
participant API as "RemoteUserService<br/>@FeignClient"
participant Impl as "SysUserController<br/>实现"
participant Resp as "R<T><br/>统一响应"
Caller->>API : 发送HTTP请求(GET/POST/PUT)
API->>Impl : 转发到系统模块控制器
Impl->>Impl : 业务处理(查询/注册/状态变更)
Impl-->>Resp : 构造R<T>(code/msg/data/encrypt)
API-->>Caller : 返回R<T>响应
```

图示来源
- [RemoteUserService.java:23-75](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteUserService.java#L23-L75)
- [SysUserController.java:124-289](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L124-L289)
- [R.java:12-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L12-L120)

## 详细组件分析

### 远程用户服务接口 RemoteUserService
- 服务定位：通过 @FeignClient 指定 contextId 与 value（服务名），并绑定 fallbackFactory 实现容错。
- 关键接口
  - GET /user/info/{username}：按用户名查询用户信息，携带请求头 SecurityConstants.FROM_SOURCE。
  - POST /user/query：按条件查询用户列表。
  - POST /user/register：注册用户信息，携带请求头 SecurityConstants.FROM_SOURCE。
  - GET /user/selectByOrganizationId：按机构ID查询授权信息，携带请求头 SecurityConstants.FROM_SOURCE。
  - GET /user/getOrganizationById：按机构ID查询机构信息，携带请求头 SecurityConstants.FROM_SOURCE。
  - PUT /user/changeStatus：修改用户状态，请求体为 ChangeStatusIn。
  - PUT /user/updateLoginFailInfo：内部更新登录失败统计，无需携带 FROM_SOURCE。
  - GET /user/{userId}：按用户ID查询用户详情，返回 UserQeuryOut，接口上标注响应加密注解。

章节来源
- [RemoteUserService.java:23-75](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteUserService.java#L23-L75)
- [ServiceNameConstants.java:10-27](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/ServiceNameConstants.java#L10-L27)
- [SecurityConstants.java:25-44](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java#L25-L44)
- [ChangeStatusIn.java:1-27](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/ChangeStatusIn.java#L1-L27)
- [UserQeuryOut.java:1-57](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/UserQeuryOut.java#L1-L57)

### 统一响应体 R<T>
- 字段
  - code：返回码（SUCCESS/FAIL）
  - msg：返回消息
  - data：泛型数据
  - encrypt：响应加密标记（当接口标注加密注解时生效）
- 工具方法
  - R.ok()/ok(data)/ok(data,msg)：成功返回
  - R.fail()/fail(msg)/fail(data)/fail(code,msg)：失败返回
- 使用建议
  - 所有对外接口均以 R<T> 包装返回，便于前端与网关统一处理。
  - 对于需加密的敏感数据，配合接口注解启用响应加密。

章节来源
- [R.java:12-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L12-L120)

### 请求头参数 SecurityConstants.FROM_SOURCE
- 作用：标识本次请求的来源，便于系统侧区分外部调用与内部调用，支持审计与权限校验。
- 传递方式
  - 在 RemoteUserService 中通过 @RequestHeader(SecurityConstants.FROM_SOURCE) 显式声明。
  - 由 Feign 自动装配中的 RequestInterceptor 注入，确保跨微服务调用时头信息透传。
- 取值建议
  - 内部调用可使用 SecurityConstants.INNER 标识。
  - 外部系统调用应提供有意义的来源标识，便于追踪。

章节来源
- [SecurityConstants.java:25-44](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java#L25-L44)
- [RemoteUserService.java:33-73](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteUserService.java#L33-L73)
- [FeignAutoConfiguration.java:12-21](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/feign/FeignAutoConfiguration.java#L12-L21)

### OpenFeign 客户端配置与回退机制
- @FeignClient 参数
  - contextId：远程接口实例上下文标识，便于容器管理。
  - value：目标服务名（SYSTEM_SERVICE），与服务注册中心一致。
  - fallbackFactory：指定回退工厂 RemoteUserFallbackFactory，实现优雅降级。
- 回退工厂机制
  - 当下游异常或超时，RemoteUserFallbackFactory.create(...) 返回匿名实现，统一以 R.fail(...) 返回错误信息。
  - 对关键接口（如 getUserInfo、registerUserInfo、changeStatus 等）均提供回退分支，避免级联失败。
- RequestInterceptor
  - FeignAutoConfiguration 注册全局拦截器，负责请求头透传与上下文注入，保证 FROM_SOURCE 等头信息在链路中保持一致。

章节来源
- [RemoteUserService.java:23-24](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteUserService.java#L23-L24)
- [RemoteUserFallbackFactory.java:23-80](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/factory/RemoteUserFallbackFactory.java#L23-L80)
- [FeignAutoConfiguration.java:12-21](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/feign/FeignAutoConfiguration.java#L12-L21)

### 接口规范与调用示例

- GET /user/info/{username}
  - 功能：按用户名查询用户信息
  - 请求头：from-source（必填）
  - 返回：R<LoginUser>
  - 示例：curl -H "from-source: inner" https://gateway/user/info/alice

- POST /user/query
  - 功能：按条件查询用户列表
  - 请求体：SysUser（查询条件）
  - 返回：R<List<SysUser>>
  - 示例：curl -X POST -H "Content-Type: application/json" -d '{}' https://gateway/user/query

- POST /user/register
  - 功能：注册用户信息
  - 请求头：from-source（必填）
  - 请求体：SysUser（用户资料）
  - 返回：R<Boolean>
  - 示例：curl -X POST -H "Content-Type: application/json" -H "from-source: inner" -d '{}' https://gateway/user/register

- GET /user/selectByOrganizationId?organizationId=xxx
  - 功能：按机构ID查询授权信息
  - 请求头：from-source（必填）
  - 返回：R<OrganizationAuthorization>
  - 示例：curl -H "from-source: inner" "https://gateway/user/selectByOrganizationId?organizationId=1001"

- GET /user/getOrganizationById?organizationId=xxx
  - 功能：按机构ID查询机构信息
  - 请求头：from-source（必填）
  - 返回：R<OrganizationRes>
  - 示例：curl -H "from-source: inner" "https://gateway/user/getOrganizationById?organizationId=1001"

- PUT /user/changeStatus
  - 功能：修改用户状态
  - 请求体：ChangeStatusIn（包含 userId、status）
  - 返回：R
  - 示例：curl -X PUT -H "Content-Type: application/json" -d '{"userId":1,"status":"0"}' https://gateway/user/changeStatus

- PUT /user/updateLoginFailInfo?username=alice&failCount=3&maxRetryTimes=5
  - 功能：内部更新登录失败统计
  - 返回：R
  - 示例：curl -X PUT "https://gateway/user/updateLoginFailInfo?username=alice&failCount=3&maxRetryTimes=5"

- GET /user/{userId}
  - 功能：按用户ID查询用户详情（响应可能加密）
  - 返回：R<UserQeuryOut>
  - 示例：curl https://gateway/user/10001

章节来源
- [RemoteUserService.java:33-73](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteUserService.java#L33-L73)
- [SysUserController.java:124-289](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L124-L289)
- [ChangeStatusIn.java:1-27](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/ChangeStatusIn.java#L1-L27)
- [SysUser.java:1-551](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysUser.java#L1-L551)
- [UserQeuryOut.java:1-57](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/UserQeuryOut.java#L1-L57)

### 数据模型与实体
- ChangeStatusIn：状态变更请求体，包含 userId、status。
- SysUser：用户实体，包含用户基本信息、状态、组织与角色关联字段等。
- UserQeuryOut：用户查询输出模型，包含用户信息、角色列表、组织与部门等。

```mermaid
classDiagram
class ChangeStatusIn {
+Long userId
+String status
}
class SysUser {
+Long userId
+String userName
+String nickName
+String email
+String phonenumber
+String sex
+String status
+Long organizationId
+String organizationName
}
class UserQeuryOut {
+SysRole[] roles
+SysUser userInfo
+Long[] roleIds
+Long userId
+String nickName
+String phonenumber
+Long organizationId
+String organizationName
+String dept
+String email
+String password
}
```

图示来源
- [ChangeStatusIn.java:5-26](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/ChangeStatusIn.java#L5-L26)
- [SysUser.java:21-551](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysUser.java#L21-L551)
- [UserQeuryOut.java:12-57](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/UserQeuryOut.java#L12-L57)

## 依赖关系分析
- RemoteUserService 依赖
  - @FeignClient 指向 SYSTEM_SERVICE（服务名常量）
  - 使用 SecurityConstants.FROM_SOURCE 作为请求头键
  - 使用 R<T> 作为统一返回体
  - 使用 RemoteUserFallbackFactory 作为回退实现
- 控制器 SysUserController 提供具体实现，返回 R<T> 包装结果
- FeignAutoConfiguration 注入 RequestInterceptor，保障请求头透传

```mermaid
graph LR
API["RemoteUserService"] --> SVC["ServiceNameConstants.SYSTEM_SERVICE"]
API --> SEC["SecurityConstants.FROM_SOURCE"]
API --> FB["RemoteUserFallbackFactory"]
API --> RESP["R<T>"]
FEIGN["FeignAutoConfiguration"] --> API
CTRL["SysUserController"] --> RESP
```

图示来源
- [RemoteUserService.java:23-75](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteUserService.java#L23-L75)
- [ServiceNameConstants.java:10-27](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/ServiceNameConstants.java#L10-L27)
- [SecurityConstants.java:25-44](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java#L25-L44)
- [RemoteUserFallbackFactory.java:23-80](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/factory/RemoteUserFallbackFactory.java#L23-L80)
- [R.java:12-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L12-L120)
- [FeignAutoConfiguration.java:12-21](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/feign/FeignAutoConfiguration.java#L12-L21)
- [SysUserController.java:124-289](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L124-L289)

章节来源
- [RemoteUserService.java:23-75](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteUserService.java#L23-L75)
- [ServiceNameConstants.java:10-27](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/ServiceNameConstants.java#L10-L27)
- [SecurityConstants.java:25-44](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java#L25-L44)
- [RemoteUserFallbackFactory.java:23-80](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/factory/RemoteUserFallbackFactory.java#L23-L80)
- [R.java:12-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L12-L120)
- [FeignAutoConfiguration.java:12-21](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/feign/FeignAutoConfiguration.java#L12-L21)
- [SysUserController.java:124-289](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L124-L289)

## 性能与可用性考虑
- 超时与熔断：建议在网关或服务端配置合理的超时与熔断策略，结合回退工厂降低雪崩风险。
- 响应加密：对敏感字段（如密码）使用接口级加密注解，避免明文泄露。
- 请求头透传：确保 Feign 拦截器正确注入 from-source 等头信息，减少重复鉴权与跨服务耦合。
- 分页与批量：查询接口建议支持分页与批量查询，避免一次性返回过多数据。

## 故障排查指南
- 统一错误处理
  - 所有接口返回 R<T>，前端与网关可根据 code 判断是否成功。
  - 失败时返回 msg，便于快速定位问题。
- 回退策略
  - 若下游不可用，回退工厂会返回 R.fail(...)，请检查服务健康与网络连通性。
  - 关注日志中的“用户服务调用失败”提示，定位异常根因。
- 常见问题
  - 缺少 from-source 头：导致鉴权或来源校验失败，请补齐请求头。
  - 参数不匹配：核对请求体字段与实体类定义，特别是 ChangeStatusIn 的 userId/status。
  - 加密响应未解密：确认客户端具备解密能力与密钥。

章节来源
- [R.java:33-80](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L33-L80)
- [RemoteUserFallbackFactory.java:28-78](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/factory/RemoteUserFallbackFactory.java#L28-L78)

## 结论
用户服务API通过清晰的远程接口定义、统一的响应包装与完善的回退机制，实现了高内聚、低耦合的用户领域能力开放。结合 SecurityConstants.FROM_SOURCE 与 Feign 自动装配，可在多服务场景下稳定传递来源信息，提升可观测性与安全性。建议在生产环境配合网关限流、熔断与加密策略，进一步增强可用性与安全性。

## 附录
- 常用返回码
  - SUCCESS：成功
  - FAIL：失败
- 常用请求头
  - from-source：请求来源标识
- 常用服务名
  - SYSTEM_SERVICE：系统服务

章节来源
- [R.java:16-21](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L16-L21)
- [SecurityConstants.java:25-44](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java#L25-L44)
- [ServiceNameConstants.java:10-27](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/ServiceNameConstants.java#L10-L27)