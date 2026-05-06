# API接口文档

<cite>
**本文引用的文件**
- [pom.xml](file://pom.xml)
- [README.md](file://README.md)
- [SwaggerAutoConfiguration.java](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java)
- [SwaggerWebConfiguration.java](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerWebConfiguration.java)
- [WebMvcConfig.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/config/WebMvcConfig.java)
- [R.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java)
- [HttpStatus.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/HttpStatus.java)
- [RequiresPermissions.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresPermissions.java)
- [RequiresRoles.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresRoles.java)
- [SysUserController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java)
- [SysRoleController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java)
- [SysDeptController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java)
- [SysMenuController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java)
- [TokenController.java](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java)
- [SwaggerHandler.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/SwaggerHandler.java)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能与安全考虑](#性能与安全考虑)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介
本文件为“生仝病理图片处理微服务系统”的API接口文档，覆盖用户管理、部门管理、角色权限、菜单管理等核心业务接口的REST规范，以及认证授权机制、请求头设置、权限验证流程、OpenAPI/Swagger文档生成与维护、接口版本与兼容性策略、错误码与异常处理、测试与调试建议等内容。目标读者包括前端开发者与第三方集成商。

## 项目结构
系统采用多模块Maven工程，核心模块包括：
- 网关模块：统一入口与过滤、鉴权、跨域、验证码等
- 认证中心：登录、刷新、公钥获取等
- 系统模块：用户、角色、部门、菜单、字典、通知、日志等业务接口
- 通用模块：核心响应体、常量、安全、Swagger、日志、缓存等
- 接口模块：对外暴露的系统接口聚合

```mermaid
graph TB
GW["网关模块(staitech-gateway)"] --> AUTH["认证中心(staitech-auth)"]
GW --> SYS["系统模块(staitech-system)"]
AUTH --> COMMON["通用模块(staitech-common)"]
SYS --> COMMON
COMMON --> SWAGGER["Swagger文档(staitech-common-swagger)"]
COMMON --> SECURITY["安全模块(staitech-common-security)"]
COMMON --> CORE["核心模块(staitech-common-core)"]
```

图表来源
- [pom.xml:269-275](file://pom.xml#L269-L275)
- [README.md:1-27](file://README.md#L1-L27)

章节来源
- [pom.xml:269-275](file://pom.xml#L269-L275)
- [README.md:1-27](file://README.md#L1-L27)

## 核心组件
- 统一响应体与状态码
  - 统一响应体R<T>封装code/msg/data/encrypt字段，便于前端统一处理
  - 状态码常量集中于HttpStatus，覆盖常见HTTP语义
- 安全与权限控制
  - WebMvc拦截器自动注入HeaderInterceptor，对除登录等白名单外的全部请求进行头部处理
  - 注解@RequiresPermissions/@RequiresRoles用于方法级权限与角色校验
- OpenAPI/Swagger
  - SwaggerAutoConfiguration基于属性动态启用，配置ApiKey安全方案与全局鉴权上下文
  - SwaggerWebConfiguration映射swagger-ui静态资源路径
  - 网关提供Swagger资源代理接口，便于跨域访问

章节来源
- [R.java:1-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L1-L120)
- [HttpStatus.java:1-108](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/HttpStatus.java#L1-L108)
- [WebMvcConfig.java:1-34](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/config/WebMvcConfig.java#L1-L34)
- [RequiresPermissions.java:1-26](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresPermissions.java#L1-L26)
- [RequiresRoles.java:1-26](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresRoles.java#L1-L26)
- [SwaggerAutoConfiguration.java:1-130](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java#L1-L130)
- [SwaggerWebConfiguration.java:1-22](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerWebConfiguration.java#L1-L22)
- [SwaggerHandler.java:33-56](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/SwaggerHandler.java#L33-L56)

## 架构总览
下图展示API调用链路：客户端经网关进入，网关进行鉴权与过滤，随后路由至认证中心或系统模块；系统模块通过通用模块完成安全、日志、缓存等横切能力。

```mermaid
sequenceDiagram
participant C as "客户端"
participant G as "网关(staitech-gateway)"
participant A as "认证中心(staitech-auth)"
participant S as "系统模块(staitech-system)"
participant Sec as "安全模块(staitech-common-security)"
participant Sw as "Swagger(staitech-common-swagger)"
C->>G : "HTTP请求"
G->>Sec : "Header拦截器/鉴权"
alt 需要认证
G->>A : "登录/刷新/公钥"
A-->>G : "令牌/公钥"
else 已认证
G->>S : "转发业务请求"
S->>Sec : "权限校验"
Sec-->>S : "通过/拒绝"
S-->>G : "统一响应体R<T>"
G-->>C : "HTTP响应"
end
C->>G : "Swagger UI访问"
G->>Sw : "Swagger资源代理"
Sw-->>G : "UI资源"
G-->>C : "页面"
```

图表来源
- [WebMvcConfig.java:14-24](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/config/WebMvcConfig.java#L14-L24)
- [SwaggerAutoConfiguration.java:78-115](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java#L78-L115)
- [SwaggerWebConfiguration.java:15-21](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerWebConfiguration.java#L15-L21)
- [SwaggerHandler.java:50-56](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/SwaggerHandler.java#L50-L56)

## 详细组件分析

### 认证与授权接口
- 登录/刷新/公钥
  - 登录：POST /login（请求体含账号密码/验证码等）
  - 刷新：POST /refresh（携带旧令牌换取新令牌）
  - 获取公钥：GET /getPublicKey（用于前端RSA加密）
  - 白名单：上述接口无需鉴权
- 令牌传递
  - 请求头：Authorization: Bearer {token}
  - Swagger界面可直接在“Authorize”处填入令牌进行调试

章节来源
- [WebMvcConfig.java:14-24](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/config/WebMvcConfig.java#L14-L24)
- [SwaggerAutoConfiguration.java:78-115](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java#L78-L115)

### 用户管理接口
- 查询用户列表：GET /system/user/list（分页、条件筛选）
- 新增用户：POST /system/user（必填字段见控制器入参模型）
- 修改用户：PUT /system/user（必填字段见控制器入参模型）
- 删除用户：DELETE /system/user/{userId}
- 用户详情：GET /system/user/{userId}
- 重置密码：PUT /system/user/resetPwd
- 用户岗位/角色关联：PUT /system/user/job、PUT /system/user/role
- 导出/导入：POST /system/user/export、POST /system/user/import

请求头
- Authorization: Bearer {token}

权限要求
- 方法级注解@RequiresPermissions(value = {"system:user:*"}, logical = Logical.AND)

响应体
- 统一使用R<T>，包含code/msg/data/encrypt字段

章节来源
- [SysUserController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java)
- [RequiresPermissions.java:15-25](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresPermissions.java#L15-L25)
- [R.java:16-80](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L16-L80)

### 部门管理接口
- 查询部门树：GET /system/dept/treeselect
- 新增部门：POST /system/dept
- 修改部门：PUT /system/dept
- 删除部门：DELETE /system/dept/{deptId}
- 部门详情：GET /system/dept/{deptId}
- 上级部门选择树：GET /system/dept/parentTreeselect

权限要求
- @RequiresPermissions("system:dept:*")

章节来源
- [SysDeptController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java)
- [RequiresPermissions.java:15-25](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresPermissions.java#L15-L25)

### 角色管理接口
- 查询角色列表：GET /system/role/list
- 新增角色：POST /system/role
- 修改角色：PUT /system/role
- 删除角色：DELETE /system/role/{roleId}
- 角色详情：GET /system/role/{roleId}
- 角色状态变更：PUT /system/role/changeStatus
- 角色数据范围设置：PUT /system/role/dataScope
- 角色菜单授权：PUT /system/role/authUser/select

权限要求
- @RequiresPermissions("system:role:*")

章节来源
- [SysRoleController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java)
- [RequiresPermissions.java:15-25](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresPermissions.java#L15-L25)

### 菜单管理接口
- 查询菜单树：GET /system/menu/treeselect
- 新增菜单：POST /system/menu
- 修改菜单：PUT /system/menu
- 删除菜单：DELETE /system/menu/{menuId}
- 菜单详情：GET /system/menu/{menuId}
- 菜单选择树：GET /system/menu/roleMenuTreeselect

权限要求
- @RequiresPermissions("system:menu:*")

章节来源
- [SysMenuController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java)
- [RequiresPermissions.java:15-25](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresPermissions.java#L15-L25)

### 系统其他通用接口
- 参数管理、字典类型/数据、通知公告、定时任务、在线用户、日志审计等接口均遵循统一响应体与权限控制策略，具体端点请参考对应控制器文件。

章节来源
- [SysUserController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java)
- [SysRoleController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java)
- [SysDeptController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java)
- [SysMenuController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java)

### OpenAPI/Swagger 文档生成与维护
- 动态启用：通过配置项swagger.enabled控制是否启用
- 安全方案：全局ApiKey方案，请求头名为Authorization
- 资源映射：/swagger-ui/** 映射到springfox-swagger-ui静态资源
- 网关代理：/v2/api-docs、/swagger-resources等由网关SwaggerHandler代理

```mermaid
flowchart TD
Start(["启动"]) --> CheckCfg["读取swagger.enabled配置"]
CheckCfg --> |true| BuildDocket["构建Docket并注册安全方案"]
CheckCfg --> |false| Skip["跳过Swagger配置"]
BuildDocket --> MapUI["映射swagger-ui静态资源"]
MapUI --> Proxy["网关SwaggerHandler代理资源"]
Proxy --> End(["完成"])
Skip --> End
```

图表来源
- [SwaggerAutoConfiguration.java:30-76](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java#L30-L76)
- [SwaggerWebConfiguration.java:15-21](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerWebConfiguration.java#L15-L21)
- [SwaggerHandler.java:50-56](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/SwaggerHandler.java#L50-L56)

章节来源
- [SwaggerAutoConfiguration.java:30-115](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java#L30-L115)
- [SwaggerWebConfiguration.java:15-21](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerWebConfiguration.java#L15-L21)
- [SwaggerHandler.java:33-56](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/SwaggerHandler.java#L33-L56)

## 依赖关系分析
- 统一响应体与状态码
  - 控制器返回值统一包装为R<T>
  - 常量HttpStatus提供标准HTTP语义映射
- 安全与权限
  - WebMvc拦截器对/**路径生效，白名单除外
  - 注解驱动的权限/角色校验在方法级别生效
- Swagger
  - 通过@EnableSwagger2与Docket装配，全局ApiKey配置
  - 网关提供Swagger资源代理，便于跨域访问

```mermaid
graph LR
CTRL["控制器"] --> CORE["R<T>统一响应"]
CTRL --> SEC["权限注解校验"]
SEC --> ASPECT["安全切面"]
CORE --> CONST["HttpStatus常量"]
SWCONF["Swagger配置"] --> UI["swagger-ui资源"]
GW["网关"] --> SWRES["Swagger资源代理"]
```

图表来源
- [R.java:16-80](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L16-L80)
- [HttpStatus.java:14-107](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/HttpStatus.java#L14-L107)
- [WebMvcConfig.java:14-24](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/config/WebMvcConfig.java#L14-L24)
- [RequiresPermissions.java:15-25](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresPermissions.java#L15-L25)
- [SwaggerAutoConfiguration.java:78-115](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java#L78-L115)
- [SwaggerWebConfiguration.java:15-21](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerWebConfiguration.java#L15-L21)
- [SwaggerHandler.java:50-56](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/SwaggerHandler.java#L50-L56)

章节来源
- [R.java:16-80](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L16-L80)
- [HttpStatus.java:14-107](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/HttpStatus.java#L14-L107)
- [WebMvcConfig.java:14-24](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/config/WebMvcConfig.java#L14-L24)
- [RequiresPermissions.java:15-25](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresPermissions.java#L15-L25)
- [SwaggerAutoConfiguration.java:78-115](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java#L78-L115)
- [SwaggerWebConfiguration.java:15-21](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerWebConfiguration.java#L15-L21)
- [SwaggerHandler.java:50-56](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/SwaggerHandler.java#L50-L56)

## 性能与安全考虑
- 性能
  - 使用分页查询避免一次性传输大量数据
  - 对高频接口开启必要的缓存与限流（如验证码、登录尝试）
- 安全
  - 所有受保护接口需携带Authorization头
  - 敏感接口建议启用@RequiresPermissions与@RequiresRoles
  - 建议对敏感操作增加二次确认与审计日志

## 故障排查指南
- 统一响应体字段
  - code：业务状态码（SUCCESS/FAIL等）
  - msg：提示信息
  - data：业务数据
  - encrypt：可选，接口加解密标记
- 常见错误码
  - 401 未授权：缺少或无效令牌
  - 403 禁止访问：权限不足
  - 404 资源不存在：URL拼写或资源已删除
  - 500 服务器错误：后端异常
- 排查步骤
  - 确认Authorization头是否正确
  - 检查@RequiresPermissions/@RequiresRoles是否满足
  - 查看Swagger UI中的实际请求与响应
  - 关注通用异常处理器与日志输出

章节来源
- [R.java:16-80](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L16-L80)
- [HttpStatus.java:54-107](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/HttpStatus.java#L54-L107)

## 结论
本API文档提供了从认证授权、统一响应体、权限注解到OpenAPI文档生成的完整接口使用指南。建议在集成过程中严格遵循统一响应体与权限控制策略，并通过Swagger UI进行联调与测试。

## 附录

### 接口版本管理与兼容性
- 版本策略
  - 建议在URL中体现版本号（如/v1/...），便于灰度与回滚
  - 对破坏性变更采用新版本端点，保留旧版本若干周期
- 兼容性
  - 新增字段建议保持向后兼容
  - 废弃接口应在文档中标注废弃时间与替代方案

### 异常与错误码定义
- 错误码来源：HttpStatus常量
- 建议在业务层抛出受控异常并通过全局异常处理器转换为R<T>返回

章节来源
- [HttpStatus.java:14-107](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/HttpStatus.java#L14-L107)

### 测试工具与调试技巧
- Swagger UI
  - 访问路径：/swagger-ui/
  - 可在“Authorize”处填写Authorization头进行调试
- Postman
  - 导入Swagger JSON（/v2/api-docs 或 /swagger-resources）
  - 设置全局变量保存Authorization头
- 日志与监控
  - 关注系统模块与安全模块的日志输出
  - 网关层可结合Sentinel/Fegin进行熔断与降级

章节来源
- [SwaggerWebConfiguration.java:15-21](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerWebConfiguration.java#L15-L21)
- [SwaggerHandler.java:50-56](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/SwaggerHandler.java#L50-L56)