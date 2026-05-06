# 业务服务API

<cite>
**本文引用的文件**
- [RemoteUserService.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteUserService.java)
- [RemoteBizService.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteBizService.java)
- [RemoteLogService.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteLogService.java)
- [RemoteAnnotationService.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteAnnotationService.java)
- [RemoteFileService.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteFileService.java)
- [SysUserController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java)
- [SysOrganizationController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysOrganizationController.java)
- [SysRoleController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java)
- [SysMenuController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java)
- [LogAuditController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/LogAuditController.java)
- [ProjectController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/ProjectController.java)
- [SysOrganizationServiceImpl.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysOrganizationServiceImpl.java)
- [SysUserServiceImpl.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysUserServiceImpl.java)
- [SysOrganization.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysOrganization.java)
- [SysMenu.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysMenu.java)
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
本文件面向业务服务模块，聚焦于系统管理、组织管理、权限管理、日志审计等核心能力，提供清晰的API接口文档与业务流程说明。内容覆盖：
- 项目管理与成员管理：用户、角色、菜单、组织等接口
- 权限管理：基于注解的鉴权、数据范围控制、菜单权限树构建
- 日志审计：操作日志、登录日志、审计查询与导出
- 复杂业务流程：用户新增/修改、组织生命周期、权限分配与回收
- 多租户数据隔离与权限控制、事务与并发控制、异常处理与恢复策略

## 项目结构
系统采用微服务分层架构，API接口集中在系统模块控制器中，通过Feign客户端调用其他服务或远程模块。

```mermaid
graph TB
subgraph "系统模块"
A["用户控制器<br/>SysUserController"]
B["组织控制器<br/>SysOrganizationController"]
C["角色控制器<br/>SysRoleController"]
D["菜单控制器<br/>SysMenuController"]
E["日志审计控制器<br/>LogAuditController"]
F["公共接口控制器<br/>ProjectController"]
end
subgraph "API接口定义"
G["远程用户服务接口<br/>RemoteUserService"]
H["远程业务服务接口<br/>RemoteBizService"]
I["远程日志服务接口<br/>RemoteLogService"]
J["远程标注服务接口<br/>RemoteAnnotationService"]
K["远程文件服务接口<br/>RemoteFileService"]
end
subgraph "服务实现"
L["组织服务实现<br/>SysOrganizationServiceImpl"]
M["用户服务实现<br/>SysUserServiceImpl"]
end
A --> G
B --> L
C --> M
D --> M
E --> M
F --> M
H --> M
I --> M
J --> M
K --> M
```

图表来源
- [SysUserController.java:1-289](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L1-289)
- [SysOrganizationController.java:1-125](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysOrganizationController.java#L1-125)
- [SysRoleController.java:1-330](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L1-330)
- [SysMenuController.java:1-243](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L1-243)
- [LogAuditController.java:1-88](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/LogAuditController.java#L1-88)
- [ProjectController.java:1-39](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/ProjectController.java#L1-39)
- [RemoteUserService.java:1-75](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteUserService.java#L1-75)
- [RemoteBizService.java:1-53](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteBizService.java#L1-53)
- [RemoteLogService.java:1-42](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteLogService.java#L1-42)
- [RemoteAnnotationService.java:1-32](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteAnnotationService.java#L1-32)
- [RemoteFileService.java:1-30](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteFileService.java#L1-30)
- [SysOrganizationServiceImpl.java:1-262](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysOrganizationServiceImpl.java#L1-262)
- [SysUserServiceImpl.java:1-800](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysUserServiceImpl.java#L1-800)

章节来源
- [SysUserController.java:1-289](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L1-289)
- [SysOrganizationController.java:1-125](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysOrganizationController.java#L1-125)
- [SysRoleController.java:1-330](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L1-330)
- [SysMenuController.java:1-243](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L1-243)
- [LogAuditController.java:1-88](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/LogAuditController.java#L1-88)
- [ProjectController.java:1-39](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/ProjectController.java#L1-39)

## 核心组件
- 用户管理：用户列表、详情、新增、修改、重置密码、状态变更、登录失败信息更新、按机构查询等
- 组织管理：组织查询、新增、更新、停启用、删除（逻辑删除）、按机构授权信息查询
- 角色管理：角色列表、新增、修改、停启用、删除、数据权限配置、用户授权/取消授权
- 菜单管理：菜单树构建、路由生成、角色菜单树选择
- 日志审计：操作日志、登录日志、审计列表、模块/页面列表、导出
- 项目管理：项目详情查询（公共接口）

章节来源
- [SysUserController.java:100-289](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L100-289)
- [SysOrganizationController.java:44-122](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysOrganizationController.java#L44-122)
- [SysRoleController.java:61-330](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L61-330)
- [SysMenuController.java:47-243](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L47-243)
- [LogAuditController.java:42-87](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/LogAuditController.java#L42-87)
- [ProjectController.java:28-35](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/ProjectController.java#L28-35)

## 架构总览
系统通过控制器暴露REST接口，使用注解进行鉴权与审计，服务层负责业务逻辑与事务控制，Feign客户端跨模块调用。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Ctrl as "控制器"
participant Svc as "服务实现"
participant Mapper as "Mapper/Repository"
participant Feign as "Feign客户端"
Client->>Ctrl : "HTTP请求"
Ctrl->>Svc : "调用业务方法"
Svc->>Mapper : "持久化/查询"
Svc-->>Ctrl : "返回结果"
Ctrl-->>Client : "R<T>响应"
Ctrl->>Feign : "跨模块调用(可选)"
Feign-->>Ctrl : "远程响应"
```

图表来源
- [SysUserController.java:100-289](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L100-289)
- [SysOrganizationController.java:77-122](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysOrganizationController.java#L77-122)
- [SysUserServiceImpl.java:396-563](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysUserServiceImpl.java#L396-563)
- [SysOrganizationServiceImpl.java:90-119](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysOrganizationServiceImpl.java#L90-119)
- [RemoteUserService.java:33-73](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteUserService.java#L33-73)
- [RemoteLogService.java:29-40](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteLogService.java#L29-40)

## 详细组件分析

### 用户管理API
- 接口概览
  - 用户列表分页：POST /user/list
  - 用户查询：POST /user/query
  - 当前用户信息：GET /user/info/{username}
  - 获取用户信息（按ID）：GET /user/{userId}
  - 新增用户：POST /user
  - 修改用户：PUT /user
  - 删除用户：POST /user/delete
  - 重置密码：POST /user/resetPwd
  - 状态变更：PUT /user/changeStatus
  - 修改密码：POST /user/updatePwd
  - 登录失败信息更新：PUT /user/updateLoginFailInfo
  - 机构授权查询：GET /user/selectByOrganizationId
  - 机构信息查询：GET /user/getOrganizationById

- 关键参数与返回
  - 用户列表入参：UserListQeuryIn（含分页、时间范围、组织等）
  - 新增/修改入参：UserAddIn/UserUpdateIn
  - 状态变更入参：ChangeStatusIn
  - 返回统一为R<T>结构，成功时携带数据，失败时携带错误码与消息

- 业务流程示例
  - 新增用户：校验用户名/手机/机构配额 → 解密RSA密码 → 写入用户表 → 更新机构授权人数 → 关联角色
  - 修改用户：校验手机号唯一性 → 检查机构配额变化 → 更新用户与角色/岗位关联
  - 状态变更：支持禁用/启用，禁用时清理在线Token

- 并发与事务
  - 新增/修改用户、状态变更均在事务中执行，确保一致性
  - 登录失败计数与锁定采用原子更新，防止竞态

- 错误处理
  - 参数校验失败、权限不足、数据范围限制、RSA解密失败、密码格式不符等均有明确错误提示

章节来源
- [SysUserController.java:100-289](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L100-289)
- [SysUserServiceImpl.java:416-563](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysUserServiceImpl.java#L416-563)
- [RemoteUserService.java:33-73](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteUserService.java#L33-73)

### 组织管理API
- 接口概览
  - 组织详情查询：GET /organization/selectBy
  - 组织列表查询：POST /organization/selectList
  - 新增组织：POST /organization/insert
  - 更新组织：POST /organization/update
  - 停启用组织：POST /organization/updateStatus
  - 删除组织：POST /organization/delete（逻辑删除）

- 关键参数与返回
  - 新增/更新入参：OrganizationInsertVo/OrganizationUpdateVo/OrganizationUpdateStatusVo
  - 返回统一为R<String>，成功时携带“操作成功”文案

- 业务流程示例
  - 新增组织：校验名称唯一 → 分配组织编号 → 插入组织表 → 同步写入授权表 → 初始化文件目录
  - 更新组织：校验名称唯一且不小于当前使用人数 → 更新组织与授权信息
  - 删除组织：校验无用户占用且授权未过期 → 逻辑删除

- 并发与事务
  - 新增/更新/停启用均在事务中执行，避免脏写
  - 删除前严格校验授权状态与人员占用

- 错误处理
  - 名称重复、授权人数不足、删除条件不满足等均有明确提示

章节来源
- [SysOrganizationController.java:44-122](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysOrganizationController.java#L44-122)
- [SysOrganizationServiceImpl.java:90-259](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysOrganizationServiceImpl.java#L90-259)
- [SysOrganization.java:17-82](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysOrganization.java#L17-82)

### 角色管理API
- 接口概览
  - 角色列表：POST /role/list
  - 角色新增：POST /role/add
  - 角色修改：PUT /role/edit
  - 角色停启用：PUT /role/changeStatus
  - 角色删除：POST /role/del
  - 角色详情：GET /role/{roleId}
  - 数据权限配置：PUT /role/dataScope
  - 已分配/未分配用户列表：GET /role/authUser/allocatedList, GET /role/authUser/unallocatedList
  - 批量授权/取消授权：PUT /role/authUser/selectAll, PUT /role/authUser/cancelAll

- 关键参数与返回
  - 新增/修改入参：SysRoleInsertVO/SysRoleUpdateVO
  - 停启用入参：RoleChangeStatusReq
  - 返回统一为R<T>结构

- 业务流程示例
  - 新增角色：校验角色名/角色键唯一 → 写入角色表 → 审计记录
  - 批量授权：校验数据范围 → 批量插入用户角色关联

- 并发与事务
  - 批量授权/取消授权在事务中执行，保证原子性

- 错误处理
  - 角色名/键重复、无数据、权限不足等均有明确提示

章节来源
- [SysRoleController.java:61-330](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L61-330)

### 菜单管理API
- 接口概览
  - 菜单列表：GET /menu/list
  - 菜单详情：GET /menu/{menuId}
  - 菜单树：GET /menu/treeselect
  - 角色菜单树选择：GET /menu/roleMenuTreeSelect/{roleId}
  - 新增菜单：POST /menu
  - 修改菜单：PUT /menu
  - 删除菜单：DELETE /menu/{menuId}
  - 路由信息：GET /menu/getRouters, GET /menu/getRoutersCustom
  - 菜单列表：GET /menu/getList, GET /menu/getListExt

- 关键参数与返回
  - 新增/修改入参：SysMenu
  - 返回统一为AjaxResult或R<T>结构

- 业务流程示例
  - 路由生成：根据用户权限构建菜单树，过滤特定节点
  - 菜单树选择：返回角色已勾选的菜单树

- 并发与事务
  - 菜单树构建为纯查询，不涉及事务

- 错误处理
  - 菜单名重复、非法父子关系、存在子节点等均有明确提示

章节来源
- [SysMenuController.java:47-243](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L47-243)
- [SysMenu.java:28-439](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysMenu.java#L28-439)

### 日志审计API
- 接口概览
  - 项目列表：POST /logAudit/projectList
  - 模块列表：POST /logAudit/moduleList
  - 页面列表：POST /logAudit/pageList
  - 审计列表：POST /logAudit/list
  - 审计导出：POST /logAudit/export

- 关键参数与返回
  - 查询入参：LogAuditPageQueryReq
  - 导出入参：LogAuditPageDownloadReq
  - 返回统一为R<T>结构

- 业务流程示例
  - 审计列表：自动注入当前机构ID → 分页查询 → 返回结果
  - 导出：固定分页大小与语言 → 导出Excel

- 并发与事务
  - 查询与导出均为读操作，不涉及事务

- 错误处理
  - 参数校验失败、导出异常等均有明确提示

章节来源
- [LogAuditController.java:42-87](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/LogAuditController.java#L42-87)

### 项目管理API
- 接口概览
  - 项目详情：GET /commonInterface/projectDetail

- 关键参数与返回
  - 入参：projectId（Long）
  - 返回：R<ProjectDetailsOut>

- 业务流程示例
  - 查询指定项目的详情信息

章节来源
- [ProjectController.java:28-35](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/ProjectController.java#L28-35)

### 远程服务接口
- 用户服务：RemoteUserService
  - 查询用户信息、注册、按组织查询、状态变更、登录失败信息更新、加密响应
- 业务服务：RemoteBizService
  - 标签查询、脏器标签查询、单张切片添加/删除
- 日志服务：RemoteLogService
  - 保存操作日志、保存登录日志
- 标注服务：RemoteAnnotationService
  - 标签使用状态检查、用户操作检查、标注数量统计、按切片删除
- 文件服务：RemoteFileService
  - 文件上传

章节来源
- [RemoteUserService.java:33-73](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteUserService.java#L33-73)
- [RemoteBizService.java:20-51](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteBizService.java#L20-51)
- [RemoteLogService.java:29-40](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteLogService.java#L29-40)
- [RemoteAnnotationService.java:21-31](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteAnnotationService.java#L21-31)
- [RemoteFileService.java:27-28](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteFileService.java#L27-28)

## 依赖分析
- 控制器与服务层
  - 控制器通过注解进行鉴权与审计，服务层承担业务规则与事务控制
- 服务层与数据层
  - 服务层通过Mapper/Repository访问数据库，部分服务包含文件系统操作
- 跨模块调用
  - 通过Feign客户端调用远程服务，统一返回R<T>结构

```mermaid
graph LR
Ctrl["控制器"] --> Svc["服务实现"]
Svc --> Mapper["Mapper/Repository"]
Svc --> Feign["Feign客户端"]
Feign --> Remote["远程服务"]
```

图表来源
- [SysUserController.java:100-289](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L100-289)
- [SysOrganizationServiceImpl.java:90-119](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysOrganizationServiceImpl.java#L90-119)
- [SysUserServiceImpl.java:416-563](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysUserServiceImpl.java#L416-563)
- [RemoteUserService.java:33-73](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteUserService.java#L33-73)

章节来源
- [SysUserController.java:100-289](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L100-289)
- [SysOrganizationServiceImpl.java:90-119](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysOrganizationServiceImpl.java#L90-119)
- [SysUserServiceImpl.java:416-563](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysUserServiceImpl.java#L416-563)
- [RemoteUserService.java:33-73](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteUserService.java#L33-73)

## 性能考虑
- 分页查询：用户列表、角色列表、组织列表均采用分页，避免一次性加载大量数据
- 缓存与Token：登录Token存储于Redis，重置密码后主动清理缓存，降低重复计算
- 文件系统初始化：新增组织时异步创建目录结构，减少接口阻塞
- 审计导出：固定分页大小与语言，避免超大数据集导出导致内存压力

## 故障排查指南
- 常见错误
  - 参数校验失败：检查必填字段与格式
  - 权限不足：确认用户角色与权限字符串
  - 数据范围限制：管理员可跨部门，普通用户仅能操作自身数据范围
  - RSA解密失败：确认Redis中存在对应密钥对
  - 密码格式不符：遵循密码强度规则
  - 组织删除失败：检查是否仍有用户占用或授权未到期
- 排查步骤
  - 查看控制器返回的R<T>结构，定位错误码与消息
  - 检查服务层日志与审计记录
  - 核对数据库状态与文件系统目录是否存在

章节来源
- [SysUserServiceImpl.java:471-487](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysUserServiceImpl.java#L471-487)
- [SysOrganizationServiceImpl.java:180-201](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysOrganizationServiceImpl.java#L180-201)

## 结论
本业务服务API围绕用户、组织、角色、菜单与日志审计构建了完善的管理能力，通过注解鉴权、数据范围控制与事务保障，实现了多租户环境下的数据隔离与权限控制。建议在生产环境中结合网关与安全组件，进一步强化访问控制与审计留痕。

## 附录

### 多租户数据隔离与权限控制
- 机构维度隔离：用户列表查询自动注入当前登录用户的机构ID；组织授权表记录授权人数与到期时间
- 角色与菜单：菜单树与路由根据用户权限动态生成，支持功能模块过滤
- 数据范围：服务层通过注解与代理方法限制非管理员用户只能访问自身数据范围

章节来源
- [SysUserController.java:136-147](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L136-147)
- [SysOrganizationServiceImpl.java:71-82](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysOrganizationServiceImpl.java#L71-82)
- [SysMenuController.java:184-200](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L184-200)

### 事务处理、并发控制与一致性
- 事务边界：用户新增/修改、状态变更、组织新增/更新、角色批量授权/取消授权均在事务中执行
- 并发控制：登录失败计数与锁定采用原子更新；删除组织前严格校验授权状态与人员占用
- 一致性保证：服务层在写入后同步更新相关计数与状态，避免脏读

章节来源
- [SysUserServiceImpl.java:572-594](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysUserServiceImpl.java#L572-594)
- [SysOrganizationServiceImpl.java:180-201](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysOrganizationServiceImpl.java#L180-201)
- [SysRoleController.java:321-329](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L321-329)