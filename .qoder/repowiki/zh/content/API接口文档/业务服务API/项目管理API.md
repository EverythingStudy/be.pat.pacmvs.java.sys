# 项目管理API

<cite>
**本文引用的文件**
- [ProjectController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/ProjectController.java)
- [ProjectServiceImpl.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/ProjectServiceImpl.java)
- [ProjectDetailsOut.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/project/ProjectDetailsOut.java)
- [Project.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/Project.java)
- [SysProjectMenuController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectMenuController.java)
- [SysProjectRoleController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectRoleController.java)
- [ISysProjectMemberService.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysProjectMemberService.java)
- [ProjectMember.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/ProjectMember.java)
- [ISysProjectRoleService.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysProjectRoleService.java)
- [SysProjectRole.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysProjectRole.java)
- [SysProjectMenuConstant.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/constant/SysProjectMenuConstant.java)
- [SecurityUtils.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java)
- [R.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java)
- [GlobalExceptionHandler.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/handler/GlobalExceptionHandler.java)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构概览](#架构概览)
5. [详细组件分析](#详细组件分析)
6. [依赖分析](#依赖分析)
7. [性能考虑](#性能考虑)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介
本文件面向项目管理模块的API接口文档，聚焦以下能力：
- 项目基本信息管理：查询项目详情
- 项目成员管理：基于用户与项目的成员关系
- 项目权限控制：菜单权限查询、角色权限分配、批量权限更新
- 生命周期管理：结合项目状态字段与成员角色，支持项目状态流转与成员变更
- 多租户与数据隔离：基于登录用户所属机构ID与项目归属的隔离策略
- 异常处理与错误码：统一响应体与全局异常处理

## 项目结构
项目管理相关API集中在系统模块（staitech-system），采用“控制器-服务-领域模型”分层设计，配合通用安全与响应封装。

```mermaid
graph TB
subgraph "系统模块"
C1["ProjectController<br/>项目详情查询"]
C2["SysProjectMenuController<br/>项目权限管理"]
C3["SysProjectRoleController<br/>项目角色管理"]
S1["ProjectServiceImpl<br/>项目详情服务"]
S2["ISysProjectMemberService<br/>成员查询接口"]
S3["ISysProjectRoleService<br/>角色查询/新增接口"]
end
subgraph "通用组件"
U1["SecurityUtils<br/>安全上下文"]
U2["R<br/>统一响应体"]
U3["GlobalExceptionHandler<br/>全局异常处理"]
end
subgraph "领域模型"
D1["Project<br/>项目实体"]
D2["ProjectMember<br/>成员关系"]
D3["SysProjectRole<br/>项目角色"]
D4["ProjectDetailsOut<br/>项目详情输出"]
end
C1 --> S1
C2 --> S2
C2 --> S3
C3 --> S3
S1 --> D1
S1 --> D4
S2 --> D2
S3 --> D3
C1 --> U2
C2 --> U2
C3 --> U2
C1 --> U1
C2 --> U1
C3 --> U1
U3 --> U2
```

**图表来源**
- [ProjectController.java:1-39](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/ProjectController.java#L1-L39)
- [SysProjectMenuController.java:1-283](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectMenuController.java#L1-L283)
- [SysProjectRoleController.java:1-74](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectRoleController.java#L1-L74)
- [ProjectServiceImpl.java:1-30](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/ProjectServiceImpl.java#L1-L30)
- [ISysProjectMemberService.java:1-15](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysProjectMemberService.java#L1-L15)
- [ISysProjectRoleService.java:1-71](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysProjectRoleService.java#L1-L71)
- [Project.java:1-114](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/Project.java#L1-L114)
- [ProjectMember.java:1-26](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/ProjectMember.java#L1-L26)
- [SysProjectRole.java:1-161](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysProjectRole.java#L1-L161)
- [ProjectDetailsOut.java:1-154](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/project/ProjectDetailsOut.java#L1-L154)
- [SecurityUtils.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java)
- [R.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java)
- [GlobalExceptionHandler.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/handler/GlobalExceptionHandler.java)

**章节来源**
- [ProjectController.java:1-39](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/ProjectController.java#L1-L39)
- [SysProjectMenuController.java:1-283](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectMenuController.java#L1-L283)
- [SysProjectRoleController.java:1-74](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectRoleController.java#L1-L74)
- [ProjectServiceImpl.java:1-30](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/ProjectServiceImpl.java#L1-L30)
- [ISysProjectMemberService.java:1-15](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysProjectMemberService.java#L1-L15)
- [ISysProjectRoleService.java:1-71](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysProjectRoleService.java#L1-L71)
- [Project.java:1-114](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/Project.java#L1-L114)
- [ProjectMember.java:1-26](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/ProjectMember.java#L1-L26)
- [SysProjectRole.java:1-161](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysProjectRole.java#L1-L161)
- [ProjectDetailsOut.java:1-154](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/project/ProjectDetailsOut.java#L1-L154)
- [SecurityUtils.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java)
- [R.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java)
- [GlobalExceptionHandler.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/handler/GlobalExceptionHandler.java)

## 核心组件
- 项目详情查询接口：提供项目基础信息查询能力，返回项目详情输出对象
- 项目权限管理接口：支持按项目查询权限树、批量更新权限状态、按角色菜单开关权限
- 项目角色管理接口：支持新增项目角色、查询角色列表
- 成员关系接口：提供按用户+项目查询成员关系的能力
- 统一响应与安全工具：统一返回体R与安全上下文SecurityUtils

**章节来源**
- [ProjectController.java:28-35](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/ProjectController.java#L28-L35)
- [SysProjectMenuController.java:63-116](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectMenuController.java#L63-L116)
- [SysProjectMenuController.java:119-213](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectMenuController.java#L119-L213)
- [SysProjectMenuController.java:215-245](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectMenuController.java#L215-L245)
- [SysProjectMenuController.java:247-278](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectMenuController.java#L247-L278)
- [SysProjectRoleController.java:40-69](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectRoleController.java#L40-L69)
- [ISysProjectMemberService.java:7-13](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysProjectMemberService.java#L7-L13)

## 架构概览
项目管理API遵循前后端分离的REST风格，控制器负责参数接收与结果封装，服务层负责业务逻辑与数据交互，领域模型承载数据结构。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Ctrl as "ProjectController"
participant Svc as "ProjectServiceImpl"
participant Mapper as "ProjectMapper"
participant Resp as "R"
Client->>Ctrl : GET /commonInterface/projectDetail?projectId=...
Ctrl->>Svc : projectDetails(projectId)
Svc->>Mapper : projectDetails(ProjectDetailsOut)
Mapper-->>Svc : ProjectDetailsOut
Svc-->>Ctrl : ProjectDetailsOut
Ctrl->>Resp : R.ok(result)
Resp-->>Client : {code,msg,data}
```

**图表来源**
- [ProjectController.java:28-35](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/ProjectController.java#L28-L35)
- [ProjectServiceImpl.java:21-25](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/ProjectServiceImpl.java#L21-L25)
- [R.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java)

**章节来源**
- [ProjectController.java:1-39](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/ProjectController.java#L1-L39)
- [ProjectServiceImpl.java:1-30](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/ProjectServiceImpl.java#L1-L30)

## 详细组件分析

### 项目详情查询接口
- 接口路径：GET /commonInterface/projectDetail
- 功能：根据项目ID查询项目详情
- 请求参数
  - projectId：Long，查询条件
- 返回值
  - data：ProjectDetailsOut，包含项目名称、状态、创建时间、组织ID等
- 安全与隔离
  - 服务侧会注入当前登录用户的组织ID到输出对象，用于前端渲染与后续校验
- 错误处理
  - 使用统一响应体R封装，异常由全局处理器统一拦截

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Ctrl as "ProjectController"
participant Svc as "ProjectServiceImpl"
participant Mapper as "ProjectMapper"
participant Sec as "SecurityUtils"
participant Resp as "R"
Client->>Ctrl : GET /commonInterface/projectDetail?projectId=1
Ctrl->>Svc : projectDetails(1)
Svc->>Sec : getLoginUser().getSysUser().getOrganizationId()
Sec-->>Svc : organizationId
Svc->>Mapper : projectDetails(ProjectDetailsOut{projectId,orgId})
Mapper-->>Svc : ProjectDetailsOut
Svc-->>Ctrl : ProjectDetailsOut
Ctrl->>Resp : R.ok(data)
Resp-->>Client : {code : 200,msg : "成功",data : ...}
```

**图表来源**
- [ProjectController.java:28-35](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/ProjectController.java#L28-L35)
- [ProjectServiceImpl.java:21-25](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/ProjectServiceImpl.java#L21-L25)
- [ProjectDetailsOut.java:17-22](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/project/ProjectDetailsOut.java#L17-L22)
- [SecurityUtils.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java)
- [R.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java)

**章节来源**
- [ProjectController.java:28-35](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/ProjectController.java#L28-L35)
- [ProjectServiceImpl.java:21-25](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/ProjectServiceImpl.java#L21-L25)
- [ProjectDetailsOut.java:1-154](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/project/ProjectDetailsOut.java#L1-L154)

### 项目权限管理接口
- 接口路径与方法
  - POST /projectMenu/projectPermissions：获取当前用户在指定项目中的权限列表
  - POST /projectMenu/list：查询项目权限树（按菜单类型分组）
  - POST /projectMenu/updateList：批量设置贡献者角色的权限状态
  - POST /projectMenu/update：按角色与菜单开关权限
- 关键流程
  - 权限计算：先查询成员关系与角色类型，再合并角色菜单授权与菜单定义
  - 菜单类型：sidebar/marking/measure三类菜单树
  - 批量更新：根据状态清空或填充贡献者角色的菜单授权
- 输入输出要点
  - 项目ID为必填
  - 返回统一响应体R，data为具体结构

```mermaid
flowchart TD
Start(["请求进入"]) --> GetMember["查询成员关系<br/>userId + projectId"]
GetMember --> HasRole{"是否存在成员记录？"}
HasRole --> |是| GetRole["读取角色类型"]
HasRole --> |否| RoleType0["roleType=0"]
GetRole --> RoleTypeSet["roleType=1/2/3"]
RoleType0 --> LoadMenus["加载全部菜单"]
RoleTypeSet --> LoadMenus
LoadMenus --> MergePerm["合并角色菜单授权"]
MergePerm --> GroupByType["按菜单类型分组"]
GroupByType --> ReturnOK["返回R.ok(data)"]
```

**图表来源**
- [SysProjectMenuController.java:63-116](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectMenuController.java#L63-L116)
- [SysProjectMenuController.java:119-213](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectMenuController.java#L119-L213)
- [SysProjectMenuController.java:215-245](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectMenuController.java#L215-L245)
- [SysProjectMenuController.java:247-278](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectMenuController.java#L247-L278)
- [SysProjectMenuConstant.java:3-9](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/constant/SysProjectMenuConstant.java#L3-L9)

**章节来源**
- [SysProjectMenuController.java:63-116](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectMenuController.java#L63-L116)
- [SysProjectMenuController.java:119-213](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectMenuController.java#L119-L213)
- [SysProjectMenuController.java:215-245](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectMenuController.java#L215-L245)
- [SysProjectMenuController.java:247-278](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectMenuController.java#L247-L278)
- [SysProjectMenuConstant.java:1-10](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/constant/SysProjectMenuConstant.java#L1-L10)

### 项目角色管理接口
- 接口路径与方法
  - POST /projectRole：新增项目角色
  - GET /projectRole/list：查询项目角色列表（分页）
- 业务规则
  - 新增前检查项目下是否已有角色，避免重复
  - 角色类型：1-项目代表；2-项目管理者；3-项目贡献者
- 输入输出要点
  - 新增时传入角色名称、项目ID、角色类型等
  - 列表查询支持分页与条件过滤

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Ctrl as "SysProjectRoleController"
participant Svc as "ISysProjectRoleService"
participant Resp as "R/TableDataInfo"
Client->>Ctrl : POST /projectRole
Ctrl->>Svc : countProjectRole(role)
Svc-->>Ctrl : count
alt 已存在角色
Ctrl-->>Client : R.fail("新增失败提示")
else 可新增
Ctrl->>Svc : insertProjectRole(role)
Svc-->>Ctrl : 新增结果
Ctrl-->>Client : R.ok(role)
end
Client->>Ctrl : GET /projectRole/list
Ctrl->>Svc : selectProjectRoleList(role)
Svc-->>Ctrl : List
Ctrl-->>Client : TableDataInfo
```

**图表来源**
- [SysProjectRoleController.java:40-69](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectRoleController.java#L40-L69)
- [ISysProjectRoleService.java:15-70](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysProjectRoleService.java#L15-L70)
- [SysProjectRole.java:49-57](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysProjectRole.java#L49-L57)

**章节来源**
- [SysProjectRoleController.java:40-69](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectRoleController.java#L40-L69)
- [ISysProjectRoleService.java:15-70](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysProjectRoleService.java#L15-L70)
- [SysProjectRole.java:1-161](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysProjectRole.java#L1-L161)

### 项目成员管理接口
- 接口路径与方法
  - GET /commonInterface/projectDetail（间接体现）：通过服务侧注入当前用户组织ID，辅助成员隔离
  - ISysProjectMemberService.select：按用户+项目查询成员关系
- 数据模型
  - ProjectMember：包含userId、projectId、roleId

```mermaid
classDiagram
class ProjectMember {
+Long userId
+Long projectId
+Long roleId
}
class ISysProjectMemberService {
+select(projectMember) ProjectMember
}
ISysProjectMemberService --> ProjectMember : "查询"
```

**图表来源**
- [ProjectMember.java:18-25](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/ProjectMember.java#L18-L25)
- [ISysProjectMemberService.java:7-13](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysProjectMemberService.java#L7-L13)

**章节来源**
- [ProjectMember.java:1-26](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/ProjectMember.java#L1-L26)
- [ISysProjectMemberService.java:1-15](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysProjectMemberService.java#L1-L15)

## 依赖分析
- 控制器依赖服务接口，服务实现依赖Mapper与领域模型
- 权限接口依赖成员与角色服务，结合菜单常量进行分类聚合
- 统一响应体R贯穿所有接口，异常由全局处理器接管

```mermaid
graph LR
CtrlP["ProjectController"] --> SvcP["ProjectServiceImpl"]
CtrlPM["SysProjectMenuController"] --> SvcM["ISysProjectMemberService"]
CtrlPM --> SvcR["ISysProjectRoleService"]
SvcP --> ModelP["Project"]
SvcP --> OutP["ProjectDetailsOut"]
SvcM --> Member["ProjectMember"]
SvcR --> Role["SysProjectRole"]
CtrlP --> R["R"]
CtrlPM --> R
CtrlPR["SysProjectRoleController"] --> R
CtrlPM --> Sec["SecurityUtils"]
CtrlP --> Sec
```

**图表来源**
- [ProjectController.java:24-35](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/ProjectController.java#L24-L35)
- [ProjectServiceImpl.java:14-25](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/ProjectServiceImpl.java#L14-L25)
- [SysProjectMenuController.java:51-62](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectMenuController.java#L51-L62)
- [ISysProjectMemberService.java:7-13](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysProjectMemberService.java#L7-L13)
- [ISysProjectRoleService.java:29-44](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysProjectRoleService.java#L29-L44)
- [Project.java:32-88](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/Project.java#L32-L88)
- [ProjectDetailsOut.java:17-90](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/project/ProjectDetailsOut.java#L17-L90)
- [ProjectMember.java:18-25](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/ProjectMember.java#L18-L25)
- [SysProjectRole.java:34-61](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysProjectRole.java#L34-L61)
- [R.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java)
- [SecurityUtils.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java)

**章节来源**
- [ProjectController.java:1-39](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/ProjectController.java#L1-L39)
- [SysProjectMenuController.java:1-283](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectMenuController.java#L1-L283)
- [SysProjectRoleController.java:1-74](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectRoleController.java#L1-L74)
- [ProjectServiceImpl.java:1-30](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/ProjectServiceImpl.java#L1-L30)
- [ISysProjectMemberService.java:1-15](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysProjectMemberService.java#L1-L15)
- [ISysProjectRoleService.java:1-71](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysProjectRoleService.java#L1-L71)
- [Project.java:1-114](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/Project.java#L1-L114)
- [ProjectMember.java:1-26](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/ProjectMember.java#L1-L26)
- [SysProjectRole.java:1-161](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysProjectRole.java#L1-L161)
- [ProjectDetailsOut.java:1-154](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/project/ProjectDetailsOut.java#L1-L154)
- [R.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java)
- [SecurityUtils.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java)

## 性能考虑
- 分页查询：角色列表接口使用分页工具，建议前端传入合理页码与大小
- 缓存友好：权限树构建涉及多次查询，建议在网关或服务侧对常用菜单与角色授权做缓存
- 并发控制：批量权限更新需注意幂等性与事务一致性，避免重复授权或遗漏
- 数据隔离：通过SecurityUtils注入组织ID，确保跨项目数据不越权

## 故障排查指南
- 统一响应体
  - 所有接口返回R结构，包含状态码、消息与数据
- 全局异常处理
  - 未捕获异常由全局处理器转换为统一错误响应
- 常见问题定位
  - 参数缺失：检查projectId、userId等必填项
  - 权限不足：确认成员关系与角色类型是否正确
  - 角色重复：新增角色前检查项目是否已存在角色

**章节来源**
- [R.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java)
- [GlobalExceptionHandler.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/handler/GlobalExceptionHandler.java)

## 结论
本项目管理API以清晰的分层与统一响应体为基础，覆盖项目详情、权限与角色管理等核心能力。通过成员关系与角色类型驱动权限计算，并结合菜单常量实现灵活的权限树展示与批量更新。建议在生产环境中完善缓存与事务控制，确保高并发下的稳定性与一致性。

## 附录

### API清单与参数规范

- 项目详情查询
  - 方法：GET
  - 路径：/commonInterface/projectDetail
  - 查询参数
    - projectId：Long，项目ID
  - 返回：R<ProjectDetailsOut>

- 项目权限查询
  - 方法：POST
  - 路径：/projectMenu/projectPermissions
  - 表单参数
    - projectId：Long，项目ID
  - 返回：R<List<PermissionViewerVO>>

- 项目权限树
  - 方法：POST
  - 路径：/projectMenu/list
  - 表单参数
    - projectId：Long，项目ID
  - 返回：R<Map<String,List<ProjectMenuRepVO>>>

- 批量更新权限
  - 方法：POST
  - 路径：/projectMenu/updateList
  - 请求体：ProjectMenuUpdateVO
    - projectId：Long
    - status：Integer，0/1
  - 返回：R<ProUpdateVO>

- 单项权限开关
  - 方法：POST
  - 路径：/projectMenu/update
  - 请求体：ProjectMenuRoleVO
    - projectMenu：List<ProjectMenuVO>，包含menuId、roleId
  - 返回：R<List<ProjectUpdateVO>>

- 新增项目角色
  - 方法：POST
  - 路径：/projectRole
  - 请求体：ProjectRoleInsertVO
    - projectId：Long
    - roleName：String
    - roleType：Integer，1/2/3
  - 返回：R<SysProjectRole>

- 查询项目角色列表
  - 方法：GET
  - 路径：/projectRole/list
  - 查询参数：SysProjectRole
  - 返回：TableDataInfo

**章节来源**
- [ProjectController.java:28-35](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/ProjectController.java#L28-L35)
- [SysProjectMenuController.java:63-116](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectMenuController.java#L63-L116)
- [SysProjectMenuController.java:119-213](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectMenuController.java#L119-L213)
- [SysProjectMenuController.java:215-245](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectMenuController.java#L215-L245)
- [SysProjectMenuController.java:247-278](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectMenuController.java#L247-L278)
- [SysProjectRoleController.java:40-69](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysProjectRoleController.java#L40-L69)

### 项目生命周期管理示例
- 项目状态字段：status（0-待启动，1-进行中，2-暂停，3-已完成，6-归档）
- 成员与角色：通过成员关系与角色类型决定权限范围
- 建议流程
  - 待启动 → 进行中：新增管理者/贡献者角色并授权
  - 进行中 → 暂停/完成：调整角色权限或冻结成员
  - 完成/归档：回收权限并标记删除标志

**章节来源**
- [Project.java:62-63](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/Project.java#L62-L63)
- [SysProjectRole.java:49-57](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysProjectRole.java#L49-L57)

### 多租户与数据隔离策略
- 登录用户组织ID：通过SecurityUtils注入到项目详情输出，用于前端渲染与后续校验
- 项目归属：项目实体包含organizationId字段，用于标识所属机构
- 成员隔离：权限计算基于当前用户与项目成员关系，避免跨项目访问

**章节来源**
- [ProjectServiceImpl.java:21-25](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/ProjectServiceImpl.java#L21-L25)
- [Project.java:68-70](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/Project.java#L68-L70)
- [SecurityUtils.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java)