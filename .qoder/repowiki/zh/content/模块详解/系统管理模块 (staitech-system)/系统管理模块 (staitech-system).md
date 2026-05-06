# 系统管理模块 (staitech-system)

<cite>
**本文引用的文件**
- [StaiTechSystemApplication.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/StaiTechSystemApplication.java)
- [pom.xml](file://staitech-modules/staitech-system/pom.xml)
- [README.md](file://README.md)
- [SysUserController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java)
- [SysDeptController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java)
- [SysRoleController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java)
- [SysMenuController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java)
- [SysDictTypeController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictTypeController.java)
- [SysConfigController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java)
- [SysNoticeController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysNoticeController.java)
- [SysOperlogController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysOperlogController.java)
- [SysLogininforController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysLogininforController.java)
- [SysUserServiceImpl.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysUserServiceImpl.java)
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
本文件面向系统管理模块（staitech-system），系统性梳理用户管理、部门管理、角色权限管理、菜单管理、字典参数管理、通知公告管理、操作日志管理与登录日志管理等核心能力。文档覆盖接口设计、业务逻辑、数据访问层与事务管理、权限控制、数据校验、批量操作、系统配置、国际化与扩展实践，帮助开发者快速理解与高效集成。

## 项目结构
系统管理模块采用标准的分层架构：控制器层（Controller）、服务层（Service）、数据访问层（Mapper/Repository）与领域模型（Domain）。模块通过注解启用安全、Swagger、Feign、Elasticsearch、MyBatis Mapper扫描与服务注册发现，并内置国际化消息与日志审计能力。

```mermaid
graph TB
subgraph "系统模块"
A["控制器层<br/>Controller"]
B["服务层<br/>Service/Impl"]
C["数据访问层<br/>Mapper/Repository"]
D["领域模型<br/>Domain/Entity"]
E["配置与工具<br/>Config/Utils"]
end
subgraph "通用模块"
G["安全与权限<br/>common-security"]
H["日志与审计<br/>common-log"]
I["Swagger 文档<br/>common-swagger"]
J["多数据源/数据范围<br/>common-datasource/datascope"]
K["Redis 缓存<br/>common-redis"]
end
A --> B
B --> C
C --> D
A --> E
B --> G
B --> H
B --> I
B --> J
B --> K
```

图表来源
- [StaiTechSystemApplication.java:22-30](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/StaiTechSystemApplication.java#L22-L30)
- [pom.xml:18-128](file://staitech-modules/staitech-system/pom.xml#L18-L128)

章节来源
- [StaiTechSystemApplication.java:1-44](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/StaiTechSystemApplication.java#L1-L44)
- [pom.xml:1-202](file://staitech-modules/staitech-system/pom.xml#L1-L202)
- [README.md:1-149](file://README.md#L1-L149)

## 核心组件
- 控制器层：提供REST接口，统一返回体与权限注解，集成日志与审计。
- 服务层：封装业务流程，结合数据范围、权限校验、事务管理与缓存。
- 数据访问层：基于MyBatis与PageHelper实现分页与复杂查询。
- 领域模型：实体类定义字段约束与国际化校验提示。
- 国际化与消息：统一通过MessageSource与语言工具类实现多语言提示。
- 日志与审计：操作日志与登录日志支持ES检索、导出与清理。

章节来源
- [SysUserController.java:100-289](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L100-L289)
- [SysDeptController.java:38-145](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java#L38-L145)
- [SysRoleController.java:77-330](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L77-L330)
- [SysMenuController.java:47-243](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L47-L243)
- [SysDictTypeController.java:35-120](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictTypeController.java#L35-L120)
- [SysConfigController.java:38-121](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L38-L121)
- [SysNoticeController.java:42-100](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysNoticeController.java#L42-L100)
- [SysOperlogController.java:40-78](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysOperlogController.java#L40-L78)
- [SysLogininforController.java:47-90](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysLogininforController.java#L47-L90)
- [SysUserServiceImpl.java:108-179](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysUserServiceImpl.java#L108-L179)
- [SysMenu.java:192-235](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysMenu.java#L192-L235)

## 架构总览
系统管理模块通过注解式装配与自动配置，启用安全鉴权、Swagger文档、Feign远程调用、Elasticsearch日志存储、MyBatis Mapper扫描与服务注册发现。控制器层负责HTTP请求入口，服务层承担业务编排与数据范围控制，数据访问层对接数据库与ES，统一返回体与国际化消息贯穿始终。

```mermaid
graph TB
Client["客户端/前端"] --> GW["网关/认证中心"]
GW --> SYS["系统管理模块"]
SYS --> CTRL["控制器层"]
CTRL --> SVC["服务层"]
SVC --> MAPPER["数据访问层"]
SVC --> REDIS["Redis 缓存"]
SVC --> ES["Elasticsearch 日志"]
SVC --> DB["MySQL 数据库"]
SVC --> SEC["安全与权限"]
SVC --> SWG["Swagger 文档"]
```

图表来源
- [StaiTechSystemApplication.java:22-30](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/StaiTechSystemApplication.java#L22-L30)
- [pom.xml:18-128](file://staitech-modules/staitech-system/pom.xml#L18-L128)

章节来源
- [StaiTechSystemApplication.java:1-44](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/StaiTechSystemApplication.java#L1-L44)
- [pom.xml:1-202](file://staitech-modules/staitech-system/pom.xml#L1-L202)

## 详细组件分析

### 用户管理
- 接口设计
  - 分页列表：POST /user/list（支持加密响应）
  - 查询列表：POST /user/query
  - 当前用户信息：GET /user/info/{username}
  - 自身信息：GET /user/getInfo
  - 详情查询：GET /{userId}
  - 新增：POST /
  - 修改：PUT /
  - 删除：POST /delete（禁止删除自身）
  - 重置密码：POST /resetPwd
  - 状态变更：PUT /changeStatus
  - 修改密码：POST /updatePwd
  - 机构下拉：GET /getOrganizationList
- 权限控制：基于注解（如 system:user:*）与内部调用（InnerAuth）保护敏感接口
- 数据校验：请求体参数使用校验注解，国际化错误提示
- 事务与缓存：服务层方法标注事务，结合Redis缓存与Token服务
- 批量操作：删除接口支持批量ID数组

```mermaid
sequenceDiagram
participant C as "客户端"
participant U as "SysUserController"
participant S as "ISysUserService"
participant M as "SysUserMapper/SysUserExtMapper"
participant R as "RedisService"
C->>U : POST /user/resetPwd
U->>S : resetPwd(userId)
S->>M : 更新密码
S->>R : 清理相关缓存
S-->>U : 返回结果
U-->>C : R.ok()/R.fail()
```

图表来源
- [SysUserController.java:244-255](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L244-L255)
- [SysUserServiceImpl.java:1-200](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysUserServiceImpl.java#L1-L200)

章节来源
- [SysUserController.java:100-289](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L100-L289)
- [SysUserServiceImpl.java:108-179](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysUserServiceImpl.java#L108-L179)

### 部门管理
- 接口设计
  - 列表：GET /dept/list
  - 排除节点：GET /dept/list/exclude/{deptId}
  - 详情：GET /{deptId}
  - 下拉树：GET /dept/treeselect
  - 角色部门树：GET /dept/roleDeptTreeselect/{roleId}
  - 新增：POST /
  - 修改：PUT /
  - 删除：DELETE /{deptId}
- 数据校验与范围：名称唯一性校验、禁用状态与子部门检查、数据范围校验
- 权限控制：system:dept:*

```mermaid
flowchart TD
Start(["删除部门"]) --> CheckChild["是否存在子部门"]
CheckChild --> |是| Err1["返回错误：存在子部门"]
CheckChild --> |否| CheckUser["是否有关联用户"]
CheckUser --> |是| Err2["返回错误：有关联用户"]
CheckUser --> |否| Scope["数据范围校验"]
Scope --> Exec["执行删除"]
Exec --> End(["完成"])
```

图表来源
- [SysDeptController.java:131-143](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java#L131-L143)

章节来源
- [SysDeptController.java:38-145](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java#L38-L145)

### 角色权限管理
- 接口设计
  - 角色列表：POST /role/list
  - 角色选择框：GET /role/optionselect
  - 详情：GET /role/{roleId}
  - 新增：POST /role/add
  - 修改：PUT /role/edit
  - 状态变更：PUT /role/changeStatus
  - 删除：POST /role/del
  - 导出：POST /role/export
  - 数据权限：PUT /role/dataScope
  - 已分配/未分配用户列表：GET /role/authUser/allocatedList & unallocatedList
  - 授权/取消授权：PUT /role/authUser/cancel & selectAll
- 权限控制：system:role:*
- 数据校验：角色名/键唯一性校验、状态变更审计
- 批量操作：批量取消授权、批量授权

```mermaid
sequenceDiagram
participant C as "客户端"
participant R as "SysRoleController"
participant S as "ISysRoleService"
participant U as "ISysUserService"
participant M as "Mapper"
C->>R : PUT /role/dataScope
R->>S : authDataScope(role)
S->>M : 更新数据权限
S-->>R : 返回影响行数
R-->>C : AjaxResult.success()
C->>R : PUT /role/authUser/selectAll
R->>S : insertAuthUsers(roleId,userIds)
S->>M : 批量插入用户角色
S-->>R : 返回影响行数
R-->>C : AjaxResult.success()
```

图表来源
- [SysRoleController.java:244-329](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L244-L329)

章节来源
- [SysRoleController.java:77-330](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L77-L330)

### 菜单管理
- 接口设计
  - 列表：GET /menu/list
  - 详情：GET /{menuId}
  - 下拉树：GET /menu/treeselect
  - 角色菜单树：GET /menu/roleMenuTreeSelect/{roleId}
  - 新增：POST /
  - 修改：PUT /
  - 删除：DELETE /{menuId}
  - 路由信息：GET /menu/getRouters & getList
  - 功能模块树：GET /menu/getListExt
- 权限控制：system:menu:*
- 数据校验：名称唯一、外链URL校验、父子关系校验
- 路由定制：针对特定菜单ID进行过滤与裁剪

```mermaid
classDiagram
class SysMenu {
+Long menuId
+String menuName
+Long parentId
+Integer orderNum
+String path
+String component
+String query
+String isFrame
+String isCache
+String menuType
+String visible
+String status
+String perms
+String icon
+String isFunctionalModules
+String menuNameEn
+String fullWidth
+String noFit
+String noHeader
+Date createTime
+Date updateTime
}
```

图表来源
- [SysMenu.java:34-146](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysMenu.java#L34-L146)

章节来源
- [SysMenuController.java:47-243](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L47-L243)
- [SysMenu.java:192-235](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysMenu.java#L192-L235)

### 字典参数管理
- 接口设计
  - 类型列表：GET /dict/type/list
  - 类型详情：GET /dict/type/{dictId}
  - 新增/修改/删除：POST / PUT / DELETE
  - 导出：POST /dict/type/export
  - 刷新缓存：DELETE /dict/type/refreshCache
  - 选择框：GET /dict/type/optionselect
- 权限控制：system:dict:*
- 数据校验：类型唯一性校验

章节来源
- [SysDictTypeController.java:35-120](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictTypeController.java#L35-L120)

### 参数配置管理
- 接口设计
  - 列表：GET /config/list
  - 详情：GET /{configId}
  - 键名查询：GET /configKey/{configKey}
  - 新增/修改/删除：POST / PUT / DELETE
  - 导出：POST /config/export
  - 刷新缓存：DELETE /config/refreshCache
- 权限控制：system:config:*
- 数据校验：键唯一性校验

章节来源
- [SysConfigController.java:38-121](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L38-L121)

### 通知公告管理
- 接口设计
  - 列表：GET /notice/list
  - 详情：GET /{noticeId}
  - 新增/修改/删除：POST / PUT / DELETE
- 权限控制：system:notice:*

章节来源
- [SysNoticeController.java:42-100](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysNoticeController.java#L42-L100)

### 操作日志管理
- 接口设计
  - 分页查询（ES）：POST /operlog/queryOperLogByPage/es/v01
  - 导出：POST /operlog/export
  - 删除：DELETE /{operIds}
  - 清理：DELETE /operlog/clean
  - 内部写入：POST /
- 权限控制：system:operlog:* 与 system:log:*
- 集成ES：日志服务统一处理ES查询与导出

章节来源
- [SysOperlogController.java:40-78](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysOperlogController.java#L40-L78)

### 登录日志管理
- 接口设计
  - 分页查询（ES）：POST /logininfor/queryLoginLogByPage/es/v01
  - 导出：POST /logininfor/export
  - 删除：DELETE /{infoIds}
  - 清理：DELETE /logininfor/clean
  - 内部写入：POST /
- 权限控制：system:logininfor:* 与 system:log:*
- 集成ES：日志服务统一处理ES查询与导出

章节来源
- [SysLogininforController.java:47-90](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysLogininforController.java#L47-L90)

## 依赖分析
系统管理模块依赖通用模块提供安全、日志、Swagger、数据范围与Redis能力；同时引入Elasticsearch用于日志检索与导出；使用PageHelper实现分页；通过Feign进行跨模块调用。

```mermaid
graph LR
SYS["系统模块"] --> CORE["common-core"]
SYS --> SEC["common-security"]
SYS --> LOG["common-log"]
SYS --> SWG["common-swagger"]
SYS --> DS["common-datascope"]
SYS --> DSRC["common-datasource"]
SYS --> REDIS["common-redis"]
SYS --> FEIGN["OpenFeign"]
SYS --> ES["Elasticsearch"]
SYS --> MYSQL["MySQL"]
```

图表来源
- [pom.xml:18-128](file://staitech-modules/staitech-system/pom.xml#L18-L128)

章节来源
- [pom.xml:1-202](file://staitech-modules/staitech-system/pom.xml#L1-L202)

## 性能考虑
- 分页与排序：服务层使用PageHelper进行分页，建议在高频查询场景下配合索引与合理分页大小。
- 缓存策略：结合RedisService进行热点数据缓存，降低数据库压力。
- ES检索：日志查询走ES，注意查询条件与字段映射优化，避免全量扫描。
- 并发控制：登录失败次数与重试限制在用户服务中实现，防止暴力破解。
- 导出性能：Excel导出建议异步化与分批处理，避免阻塞主线程。

## 故障排查指南
- 权限不足：检查控制器注解与用户权限集合，确认角色与菜单权限配置。
- 参数校验失败：关注国际化错误消息与校验注解提示，定位具体字段。
- 删除失败：部门/日志删除前需满足前置条件（无子部门、无关联用户、数据范围校验）。
- ES查询异常：确认ES索引存在与字段映射正确，检查查询参数格式。
- 缓存问题：清理相关缓存键，确保一致性。

章节来源
- [SysDeptController.java:131-143](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java#L131-L143)
- [SysOperlogController.java:40-78](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysOperlogController.java#L40-L78)
- [SysLogininforController.java:47-90](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysLogininforController.java#L47-L90)

## 结论
系统管理模块以清晰的分层架构与完善的权限体系为基础，覆盖用户、部门、角色、菜单、字典、参数、公告、日志等核心管理能力。通过统一的国际化消息、日志审计与ES检索，具备良好的可运维性与扩展性。建议在生产环境中强化ES索引策略、缓存命中率与分页查询优化，持续提升系统稳定性与性能。

## 附录
- 系统启动类启用的关键能力：WebSocket、Swagger、Feign、Elasticsearch、服务注册与发现、MyBatis Mapper扫描。
- 国际化资源：模块内提供多语言属性文件，结合MessageSource与语言工具类实现提示文案切换。
- 扩展建议：新增实体时遵循统一返回体与校验规范；复杂业务拆分为独立Service；日志与审计保持一致字段命名与ES映射。

章节来源
- [StaiTechSystemApplication.java:22-30](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/StaiTechSystemApplication.java#L22-L30)
- [README.md:30-49](file://README.md#L30-L49)