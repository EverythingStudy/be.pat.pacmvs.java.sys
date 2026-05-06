# 权限管理API

<cite>
**本文档引用的文件**
- [SysRoleController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java)
- [SysMenuController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java)
- [ISysRoleService.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysRoleService.java)
- [ISysMenuService.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysMenuService.java)
- [SysRoleServiceImpl.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysRoleServiceImpl.java)
- [SysMenuServiceImpl.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java)
- [SysRoleMapper.xml](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysRoleMapper.xml)
- [SysMenuMapper.xml](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysMenuMapper.xml)
- [RequiresPermissions.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresPermissions.java)
- [PreAuthorizeAspect.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java)
- [AuthUtil.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthUtil.java)
- [SysRoleConstant.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SysRoleConstant.java)
- [SysRoleUtils.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/utils/SysRoleUtils.java)
- [SysMenu.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysMenu.java)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能考虑](#性能考虑)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介
本文件面向权限管理模块，聚焦角色管理、菜单权限管理、按钮权限控制等核心能力，提供完整的API接口文档与技术实现说明。内容涵盖：
- 角色的创建、编辑、删除、状态变更、查询与数据权限配置
- 菜单权限的查询、树形构建、路由生成与角色菜单绑定
- 按钮权限控制与RBAC模型在系统中的落地
- 权限继承机制与权限计算逻辑
- 权限缓存策略与性能优化方案
- 权限管理业务流程与冲突处理机制

## 项目结构
权限管理相关代码主要分布在以下模块与包中：
- 控制器层：系统模块的控制器负责对外暴露REST API
- 服务层：角色与菜单的业务逻辑封装
- 数据访问层：MyBatis映射文件定义SQL与结果映射
- 安全框架：基于注解的权限校验与AOP切面
- 常量与工具：角色级别、角色工具类等支撑能力

```mermaid
graph TB
subgraph "系统模块"
RC["SysRoleController<br/>角色控制器"]
MC["SysMenuController<br/>菜单控制器"]
RS["ISysRoleService<br/>角色服务接口"]
MS["ISysMenuService<br/>菜单服务接口"]
SRV["SysRoleServiceImpl<br/>角色服务实现"]
SMV["SysMenuServiceImpl<br/>菜单服务实现"]
end
subgraph "安全框架"
RP["RequiresPermissions<br/>权限注解"]
PAS["PreAuthorizeAspect<br/>权限切面"]
AU["AuthUtil<br/>权限工具"]
end
subgraph "数据访问"
RM["SysRoleMapper.xml<br/>角色SQL映射"]
MM["SysMenuMapper.xml<br/>菜单SQL映射"]
end
RC --> RS
MC --> MS
RS --> SRV
MS --> SMV
SRV --> RM
SMV --> MM
RC --> RP
MC --> RP
PAS --> AU
```

**图表来源**
- [SysRoleController.java:50-330](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L50-L330)
- [SysMenuController.java:33-243](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L33-L243)
- [ISysRoleService.java:17-185](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysRoleService.java#L17-L185)
- [ISysMenuService.java:16-158](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysMenuService.java#L16-L158)
- [SysRoleServiceImpl.java:46-575](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysRoleServiceImpl.java#L46-L575)
- [SysMenuServiceImpl.java:35-536](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L35-L536)
- [RequiresPermissions.java:15-26](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresPermissions.java#L15-L26)
- [PreAuthorizeAspect.java:28-149](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L28-L149)
- [AuthUtil.java:14-158](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthUtil.java#L14-L158)
- [SysRoleMapper.xml:5-182](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysRoleMapper.xml#L5-L182)
- [SysMenuMapper.xml:5-394](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysMenuMapper.xml#L5-L394)

**章节来源**
- [SysRoleController.java:50-330](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L50-L330)
- [SysMenuController.java:33-243](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L33-L243)

## 核心组件
- 角色控制器：提供角色列表、新增、修改、状态变更、删除、数据权限配置、用户授权等接口
- 菜单控制器：提供菜单列表、树形结构、路由生成、角色菜单树等接口
- 角色服务：角色查询、权限集合、新增/更新/删除、数据权限、用户授权等
- 菜单服务：菜单查询、权限集合、树形构建、路由构建、菜单校验等
- 安全注解与切面：统一的权限校验入口，支持AND/OR逻辑与特殊权限校验
- 数据访问层：基于MyBatis的SQL映射，支撑角色与菜单的CRUD与权限计算

**章节来源**
- [ISysRoleService.java:17-185](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysRoleService.java#L17-L185)
- [ISysMenuService.java:16-158](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysMenuService.java#L16-L158)
- [RequiresPermissions.java:15-26](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresPermissions.java#L15-L26)
- [PreAuthorizeAspect.java:28-149](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L28-L149)

## 架构总览
权限管理采用典型的三层架构：
- 表现层：控制器接收HTTP请求，返回标准响应体
- 业务层：服务接口定义权限域内的业务契约，实现类完成具体逻辑
- 数据访问层：MyBatis映射文件承载SQL与结果映射，支撑权限计算与数据持久化

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Controller as "控制器"
participant Service as "服务实现"
participant Mapper as "MyBatis映射"
participant DB as "数据库"
Client->>Controller : "HTTP请求"
Controller->>Service : "调用业务方法"
Service->>Mapper : "执行SQL查询/更新"
Mapper->>DB : "读写数据"
DB-->>Mapper : "返回结果集"
Mapper-->>Service : "映射实体"
Service-->>Controller : "业务结果"
Controller-->>Client : "标准化响应"
```

**图表来源**
- [SysRoleController.java:98-115](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L98-L115)
- [SysMenuController.java:129-138](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L129-L138)
- [SysRoleServiceImpl.java:272-297](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysRoleServiceImpl.java#L272-L297)
- [SysMenuServiceImpl.java:310-323](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L310-L323)
- [SysRoleMapper.xml:114-141](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysRoleMapper.xml#L114-L141)
- [SysMenuMapper.xml:248-297](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysMenuMapper.xml#L248-L297)

## 详细组件分析

### 角色管理API
- 接口概览
  - 角色列表（分页/不分页）
  - 新增角色
  - 修改角色
  - 修改角色状态
  - 删除角色
  - 角色选择框列表
  - 根据角色ID获取详情
  - 导出角色Excel
  - 修改保存数据权限
  - 已分配/未分配用户角色列表
  - 取消授权用户
  - 批量取消授权用户
  - 批量选择用户授权

- 关键参数与行为
  - 新增/修改角色：校验角色名称与角色键唯一性，国际化字段校验，设置创建/更新人
  - 状态变更：切换角色启用/禁用状态
  - 数据权限：支持按部门维度的数据范围配置
  - 用户授权：支持单个/批量授权与取消授权

```mermaid
sequenceDiagram
participant Client as "客户端"
participant RC as "SysRoleController"
participant RS as "ISysRoleService"
participant SRV as "SysRoleServiceImpl"
participant RM as "SysRoleMapper.xml"
participant DB as "数据库"
Client->>RC : "POST /role/add"
RC->>RS : "insertRole(role)"
RS->>SRV : "insertRole(role)"
SRV->>RM : "insertRole(...)"
RM->>DB : "插入角色记录"
DB-->>RM : "返回主键"
RM-->>SRV : "影响行数"
SRV-->>RS : "返回结果"
RS-->>RC : "返回受影响行数"
RC-->>Client : "R<Integer>"
```

**图表来源**
- [SysRoleController.java:98-115](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L98-L115)
- [SysRoleServiceImpl.java:272-297](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysRoleServiceImpl.java#L272-L297)
- [SysRoleMapper.xml:114-141](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysRoleMapper.xml#L114-L141)

**章节来源**
- [SysRoleController.java:61-175](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L61-L175)
- [SysRoleServiceImpl.java:74-137](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysRoleServiceImpl.java#L74-L137)
- [SysRoleMapper.xml:45-98](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysRoleMapper.xml#L45-L98)

### 菜单权限管理API
- 接口概览
  - 获取菜单列表
  - 根据菜单ID获取详情
  - 获取菜单下拉树列表
  - 加载对应角色菜单列表树
  - 获取角色菜单列表树
  - 新增菜单
  - 修改菜单
  - 删除菜单
  - 获取路由信息（前端）
  - 获取菜单树（按用户）
  - 获取菜单树扩展（功能模块）

- 关键参数与行为
  - 路由生成：根据菜单类型、外链标识、缓存标识等生成前端路由
  - 树形构建：支持父子关系与层级展示
  - 权限字符串：菜单级别的权限标识用于按钮级控制

```mermaid
sequenceDiagram
participant Client as "客户端"
participant MC as "SysMenuController"
participant MS as "ISysMenuService"
participant SMV as "SysMenuServiceImpl"
participant MM as "SysMenuMapper.xml"
participant DB as "数据库"
Client->>MC : "GET /menu/getRouters"
MC->>MS : "getRouters(userId)"
MS->>SMV : "getRouters(userId)"
SMV->>MM : "selectMenuTreeByUser(userId)"
MM->>DB : "查询用户菜单树"
DB-->>MM : "返回结果集"
MM-->>SMV : "映射实体"
SMV-->>MS : "构建路由"
MS-->>MC : "返回路由列表"
MC-->>Client : "R<List<RouterVo>>"
```

**图表来源**
- [SysMenuController.java:184-189](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L184-L189)
- [SysMenuServiceImpl.java:524-534](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L524-L534)
- [SysMenuMapper.xml:332-364](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysMenuMapper.xml#L332-L364)

**章节来源**
- [SysMenuController.java:47-243](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L47-L243)
- [SysMenuServiceImpl.java:54-135](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L54-L135)
- [SysMenuMapper.xml:59-162](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysMenuMapper.xml#L59-L162)

### RBAC权限模型与权限计算
- 角色-权限模型
  - 角色拥有多个权限字符串（逗号分隔），用户通过角色间接获得权限
  - 菜单表包含权限字符串字段，用于按钮级权限控制
- 权限计算
  - 用户权限集合：从用户角色中提取角色键（逗号分隔），再拆分为权限集合
  - 菜单权限集合：按用户查询菜单权限字符串，拆分为权限集合
- 权限注解与切面
  - 控制器方法上使用权限注解声明所需权限
  - AOP切面拦截请求，调用权限工具进行校验

```mermaid
flowchart TD
Start(["进入受保护方法"]) --> GetPerms["获取用户权限集合"]
GetPerms --> CheckAnno["解析方法权限注解"]
CheckAnno --> Mode{"AND/OR 模式"}
Mode --> |AND| AndCheck["逐项校验是否全部满足"]
Mode --> |OR| OrCheck["任一项满足即通过"]
AndCheck --> Pass{"校验通过？"}
OrCheck --> Pass
Pass --> |是| Proceed["继续执行业务逻辑"]
Pass --> |否| Throw["抛出权限异常"]
```

**图表来源**
- [PreAuthorizeAspect.java:123-147](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L123-L147)
- [AuthUtil.java:41-43](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthUtil.java#L41-L43)
- [SysRoleServiceImpl.java:118-127](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysRoleServiceImpl.java#L118-L127)
- [SysMenuServiceImpl.java:84-94](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L84-L94)

**章节来源**
- [SysRoleServiceImpl.java:118-127](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysRoleServiceImpl.java#L118-L127)
- [SysMenuServiceImpl.java:84-94](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L84-L94)
- [RequiresPermissions.java:15-26](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresPermissions.java#L15-L26)
- [PreAuthorizeAspect.java:123-147](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L123-L147)

### 权限继承机制与数据范围
- 角色继承
  - 用户通过多角色叠加获得权限集合，最终权限为所有角色权限的并集
- 数据范围
  - 支持按部门维度的数据权限配置，角色可绑定多个部门
  - 服务层提供数据范围校验，非管理员仅能操作授权范围内的角色

```mermaid
classDiagram
class SysRole {
+long roleId
+string roleKey
+string roleSort
+int roleLevel
+string dataScope
+boolean menuCheckStrictly
+boolean deptCheckStrictly
}
class SysRoleServiceImpl {
+checkRoleDataScope(roleId)
+authDataScope(role)
+selectRolePermissionByUserId(userId)
}
SysRoleServiceImpl --> SysRole : "使用"
```

**图表来源**
- [SysRoleServiceImpl.java:243-252](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysRoleServiceImpl.java#L243-L252)
- [SysRoleServiceImpl.java:347-355](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysRoleServiceImpl.java#L347-L355)
- [SysRoleServiceImpl.java:118-127](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysRoleServiceImpl.java#L118-L127)

**章节来源**
- [SysRoleServiceImpl.java:243-252](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysRoleServiceImpl.java#L243-L252)
- [SysRoleServiceImpl.java:347-355](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysRoleServiceImpl.java#L347-L355)

### 按钮权限控制
- 按钮权限来源于菜单的权限字符串字段
- 前端根据路由元信息中的权限标识进行按钮级显隐控制
- 后端通过权限注解对方法级权限进行校验

```mermaid
erDiagram
SYS_ROLE {
bigint role_id PK
varchar role_key
varchar role_sort
int role_level
char status
}
SYS_ROLE_MENU {
bigint role_id FK
bigint menu_id FK
}
SYS_MENU {
bigint menu_id PK
varchar perms
char status
}
SYS_USER_ROLE {
bigint user_id FK
bigint role_id FK
}
SYS_ROLE ||--o{ SYS_ROLE_MENU : "拥有"
SYS_MENU ||--o{ SYS_ROLE_MENU : "被授予"
SYS_USER ||--o{ SYS_USER_ROLE : "拥有"
SYS_ROLE ||--o{ SYS_USER_ROLE : "被授予"
```

**图表来源**
- [SysMenu.java:88-91](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysMenu.java#L88-L91)
- [SysRoleMapper.xml:45-98](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysRoleMapper.xml#L45-L98)
- [SysMenuMapper.xml:164-182](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysMenuMapper.xml#L164-L182)

**章节来源**
- [SysMenu.java:88-91](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysMenu.java#L88-L91)
- [SysMenuMapper.xml:191-200](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysMenuMapper.xml#L191-L200)

## 依赖关系分析
- 控制器依赖服务接口，服务实现依赖MyBatis映射与工具类
- 权限注解与切面解耦权限校验逻辑，便于在各控制器方法上复用
- 角色与菜单均通过关联表实现多对多关系，支持灵活的权限组合

```mermaid
graph LR
RC["SysRoleController"] --> RS["ISysRoleService"]
MC["SysMenuController"] --> MS["ISysMenuService"]
RS --> SRV["SysRoleServiceImpl"]
MS --> SMV["SysMenuServiceImpl"]
SRV --> RM["SysRoleMapper.xml"]
SMV --> MM["SysMenuMapper.xml"]
RC --> RP["RequiresPermissions"]
MC --> RP
PAS["PreAuthorizeAspect"] --> AU["AuthUtil"]
```

**图表来源**
- [SysRoleController.java:54-58](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L54-L58)
- [SysMenuController.java:38-40](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L38-L40)
- [RequiresPermissions.java:15-26](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresPermissions.java#L15-L26)
- [PreAuthorizeAspect.java:28-49](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L28-L49)

**章节来源**
- [SysRoleController.java:54-58](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L54-L58)
- [SysMenuController.java:38-40](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L38-L40)
- [PreAuthorizeAspect.java:28-49](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L28-L49)

## 性能考虑
- 权限查询优化
  - 使用逗号分隔的角色键与权限字符串，避免频繁JOIN，提升查询效率
  - 在服务层对权限集合进行一次性拆分与合并，减少重复计算
- 菜单树构建
  - 采用递归与子节点收集策略，按父ID聚合，减少多次查询
- 缓存策略建议
  - 用户权限集合：基于用户ID缓存权限集合，结合登录态失效策略
  - 菜单树：按用户ID缓存菜单树，结合菜单变更事件刷新
  - 角色与菜单关联：缓存角色拥有的菜单ID集合，降低关联查询成本
- 并发与事务
  - 角色与菜单/部门关联的批量操作使用事务保障一致性
  - 数据范围校验在非管理员场景下限制查询范围，避免越权与无效扫描

[本节为通用性能指导，无需特定文件引用]

## 故障排查指南
- 权限注解未生效
  - 检查方法是否正确标注权限注解，确认AOP切面已启用
  - 核对注解逻辑模式（AND/OR）与期望一致
- 权限校验失败
  - 确认用户是否已登录且令牌有效
  - 检查用户角色是否包含所需权限字符串
- 角色/菜单操作异常
  - 名称或键唯一性校验失败：检查国际化字段长度与格式
  - 状态变更冲突：确保角色未被用户使用
  - 数据范围限制：非管理员不可操作授权范围外的角色
- 菜单树异常
  - 检查菜单类型与状态过滤条件
  - 确认父子关系与排序字段正确

**章节来源**
- [PreAuthorizeAspect.java:123-147](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L123-L147)
- [SysRoleServiceImpl.java:186-223](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysRoleServiceImpl.java#L186-L223)
- [SysMenuServiceImpl.java:285-301](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L285-L301)

## 结论
本权限管理模块以RBAC为核心，通过角色-菜单-用户的多对多关联实现灵活的权限控制。控制器提供完备的API，服务层承担权限计算与数据范围校验，安全框架通过注解与AOP实现统一的权限校验入口。配合合理的缓存与查询优化策略，可在保证安全性的同时提升系统性能。

## 附录

### API清单与参数规范

- 角色管理
  - GET /role/roleList：不分页角色列表
  - POST /role/list：分页角色列表（SysRoleQueryVO）
  - POST /role/add：新增角色（SysRoleInsertVO）
  - PUT /role/edit：修改角色（SysRoleUpdateVO）
  - PUT /role/changeStatus：修改角色状态（RoleChangeStatusReq）
  - POST /role/del：删除角色（DelRoleReq）
  - GET /role/optionselect：角色选择框列表
  - GET /role/{roleId}：获取角色详情（RoleInfoOut）
  - POST /role/export：导出角色Excel（SysRoleQueryVO）
  - PUT /role/dataScope：修改保存数据权限（SysRole）
  - GET /role/authUser/allocatedList：已分配用户角色列表（SysUser）
  - GET /role/authUser/unallocatedList：未分配用户角色列表（SysUser）
  - PUT /role/authUser/cancel：取消授权用户（SysUserRole）
  - PUT /role/authUser/cancelAll：批量取消授权用户（roleId, userIds[]）
  - PUT /role/authUser/selectAll：批量选择用户授权（roleId, userIds[]）

- 菜单管理
  - GET /menu/list：菜单列表（SysMenu）
  - GET /menu/{menuId}：根据菜单ID获取详情
  - GET /menu/treeselect：菜单下拉树列表（SysMenu）
  - GET /menu/roleMenuTreeselects/{roleId}：加载对应角色菜单列表树
  - GET /menu/roleMenuTreeSelect/{roleId}：获取角色菜单列表树（RoleMenuTreeSelectOut）
  - POST /menu：新增菜单（SysMenu）
  - PUT /menu：修改菜单（SysMenu）
  - DELETE /menu/{menuId}：删除菜单
  - GET /menu/getRouters：获取路由信息（RouterVo列表）
  - GET /menu/getRoutersCustom：获取路由信息（自定义）
  - GET /menu/getList：获取菜单列表
  - GET /menu/getListExt：获取菜单列表-功能模块（MenuTreeByUserIdOut）

**章节来源**
- [SysRoleController.java:61-330](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L61-L330)
- [SysMenuController.java:47-243](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L47-L243)

### 权限模型与常量
- 角色级别与状态：系统级别、机构管理员、启用/禁用等
- 角色工具：内置角色匹配与判断工具

**章节来源**
- [SysRoleConstant.java:17-42](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SysRoleConstant.java#L17-L42)
- [SysRoleUtils.java:10-51](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/utils/SysRoleUtils.java#L10-L51)