# 业务服务API

<cite>
**本文引用的文件**
- [RemoteBizService.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteBizService.java)
- [AddSingleSlide.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/AddSingleSlide.java)
- [OrganTagQuery.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/OrganTagQuery.java)
- [StructureTagPageQuery.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/StructureTagPageQuery.java)
- [DelSingleSlide.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/DelSingleSlide.java)
- [ChangeStatusIn.java（API域）](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/ChangeStatusIn.java)
- [ChangeStatusIn.java（系统域）](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/ChangeStatusIn.java)
- [UserQeuryOut.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/out/UserQeuryOut.java)
- [ProjectController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/ProjectController.java)
- [ProjectServiceImpl.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/ProjectServiceImpl.java)
- [ServiceNameConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/ServiceNameConstants.java)
- [RemoteBizFallbackFactory.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/factory/RemoteBizFallbackFactory.java)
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
10. [附录：接口规范与调用示例](#附录接口规范与调用示例)

## 简介
本文件面向“业务服务API”的设计与使用，聚焦于以下方面：
- 业务逻辑处理：如结构化标签分页查询、脏器标签查询、单张切片添加与删除等。
- 业务数据查询：统一通过远程接口暴露，支持分页、过滤与组织维度控制。
- 业务状态管理：围绕用户状态变更等场景，提供可审计、可转换的输入输出模型。
- 微服务协作：以Feign声明式客户端对接系统服务，实现跨模块调用与容错降级。
- 一致性与事务：结合远程调用契约与本地服务实现，明确数据一致性边界与事务策略。

## 项目结构
该业务服务API位于系统模块的API子模块中，采用“API接口 + 领域模型 + 远程调用容错工厂”的分层组织方式；系统模块提供具体实现与控制器，二者通过Feign进行解耦协作。

```mermaid
graph TB
subgraph "API接口层"
RBS["RemoteBizService 接口"]
DTOs["领域DTO<br/>AddSingleSlide/OrganTagQuery/StructureTagPageQuery/DelSingleSlide/ChangeStatusIn(API)"]
Fallback["RemoteBizFallbackFactory 容错工厂"]
end
subgraph "系统服务实现层"
PC["ProjectController 控制器"]
PSI["ProjectServiceImpl 实现"]
SYS_DTOs["系统域DTO<br/>ChangeStatusIn(系统)/UserQeuryOut"]
end
subgraph "常量与配置"
SVC["ServiceNameConstants 服务名常量"]
end
RBS --> SVC
RBS --> Fallback
PC --> PSI
PSI --> SYS_DTOs
```

图示来源
- [RemoteBizService.java:1-53](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteBizService.java#L1-L53)
- [ServiceNameConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/ServiceNameConstants.java)
- [RemoteBizFallbackFactory.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/factory/RemoteBizFallbackFactory.java)
- [ProjectController.java:1-39](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/ProjectController.java#L1-L39)
- [ProjectServiceImpl.java:1-30](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/ProjectServiceImpl.java#L1-L30)
- [ChangeStatusIn.java（API域）:1-27](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/ChangeStatusIn.java#L1-L27)
- [ChangeStatusIn.java（系统域）:1-45](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/ChangeStatusIn.java#L1-L45)
- [UserQeuryOut.java:1-69](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/out/UserQeuryOut.java#L1-L69)

章节来源
- [RemoteBizService.java:1-53](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteBizService.java#L1-L53)
- [ProjectController.java:1-39](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/ProjectController.java#L1-L39)
- [ProjectServiceImpl.java:1-30](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/ProjectServiceImpl.java#L1-L30)

## 核心组件
- 远程业务服务接口：定义结构化标签分页查询、脏器标签查询、单张切片新增与删除等业务能力，并通过Feign客户端进行远程调用。
- 领域模型：包含请求入参与出参的强类型定义，确保接口契约清晰、可测试。
- 容错工厂：当远端服务不可用时，提供降级返回策略，保障前端可用性。
- 系统服务实现：提供通用接口（如项目详情）与用户状态变更等业务逻辑实现，配合日志与权限注解增强可观测性与安全性。

章节来源
- [RemoteBizService.java:18-52](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteBizService.java#L18-L52)
- [RemoteBizFallbackFactory.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/factory/RemoteBizFallbackFactory.java)
- [ProjectController.java:22-35](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/ProjectController.java#L22-L35)
- [ProjectServiceImpl.java:21-25](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/ProjectServiceImpl.java#L21-L25)

## 架构总览
业务服务API在微服务架构中的定位是“对外暴露业务能力的门面”，通过Feign客户端向其他模块提供稳定接口契约；系统模块负责具体实现与数据访问，同时通过注解与工具类实现安全、日志与国际化等横切关注点。

```mermaid
sequenceDiagram
participant Client as "调用方"
participant API as "RemoteBizService"
participant SYS as "系统服务实现"
participant Mapper as "数据访问层"
Client->>API : "POST /structureTag/queryTag"
API->>SYS : "转发请求"
SYS->>Mapper : "执行分页查询"
Mapper-->>SYS : "返回结果"
SYS-->>API : "封装响应"
API-->>Client : "R<List<StructureTagPageVo>>"
Note over API,SYS : "容错降级由RemoteBizFallbackFactory处理"
```

图示来源
- [RemoteBizService.java:20-21](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteBizService.java#L20-L21)
- [ServiceNameConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/ServiceNameConstants.java)
- [RemoteBizFallbackFactory.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/factory/RemoteBizFallbackFactory.java)

## 详细组件分析

### 组件一：结构化标签分页查询
- 接口职责：根据组织、结构、时间范围等条件对结构化标签进行分页查询。
- 请求模型：继承分页请求并扩展结构化标签集ID、标签名称、结构ID/名称、时间范围等字段。
- 响应模型：分页结果包装，便于前端展示与翻页。
- 调用路径：API接口 -> 系统服务实现 -> 数据访问层。

```mermaid
sequenceDiagram
participant C as "调用方"
participant API as "RemoteBizService.queryTag"
participant S as "系统服务实现"
participant M as "数据访问层"
C->>API : "POST /structureTag/queryTag"
API->>S : "封装StructureTagPageQuery"
S->>M : "按条件分页查询"
M-->>S : "返回分页数据"
S-->>API : "封装R<List<StructureTagPageVo>>"
API-->>C : "返回结果"
```

图示来源
- [RemoteBizService.java:20-21](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteBizService.java#L20-L21)
- [StructureTagPageQuery.java:18-37](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/StructureTagPageQuery.java#L18-L37)

章节来源
- [RemoteBizService.java:20-21](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteBizService.java#L20-L21)
- [StructureTagPageQuery.java:18-37](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/StructureTagPageQuery.java#L18-L37)

### 组件二：脏器标签查询
- 接口职责：根据脏器标签ID集合批量查询脏器标签信息。
- 请求模型：包含脏器标签ID列表。
- 响应模型：列表形式返回查询结果。
- 使用场景：多选标签筛选、批量展示等。

```mermaid
sequenceDiagram
participant C as "调用方"
participant API as "RemoteBizService.queryOrganTag"
participant S as "系统服务实现"
participant M as "数据访问层"
C->>API : "POST /organTag/queryOrganTag"
API->>S : "封装OrganTagQuery"
S->>M : "按ID集合查询"
M-->>S : "返回标签列表"
S-->>API : "封装R<List<OrganTagQueryVo>>"
API-->>C : "返回结果"
```

图示来源
- [RemoteBizService.java:30-31](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteBizService.java#L30-L31)
- [OrganTagQuery.java:15-21](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/OrganTagQuery.java#L15-L21)

章节来源
- [RemoteBizService.java:30-31](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteBizService.java#L30-L31)
- [OrganTagQuery.java:15-21](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/OrganTagQuery.java#L15-L21)

### 组件三：单张切片添加与删除
- 添加切片：接收切片ID与脏器标签ID，返回新增后的脏器ID。
- 删除切片：接收删除请求，返回删除结果标识。
- 适用场景：影像标注、切片管理等业务流程。

```mermaid
sequenceDiagram
participant C as "调用方"
participant API as "RemoteBizService.addSingleSlide / delSingleSlide"
participant S as "系统服务实现"
participant M as "数据访问层"
C->>API : "POST /slide/addSingleSlide"
API->>S : "封装AddSingleSlide"
S->>M : "新增切片关联"
M-->>S : "返回主键"
S-->>API : "封装R<Long>"
API-->>C : "返回结果"
C->>API : "POST /slide/delSingleSlide"
API->>S : "封装DelSingleSlide"
S->>M : "删除切片关联"
M-->>S : "返回状态"
S-->>API : "封装R<String>"
API-->>C : "返回结果"
```

图示来源
- [RemoteBizService.java:40-51](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteBizService.java#L40-L51)
- [AddSingleSlide.java:14-25](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/AddSingleSlide.java#L14-L25)
- [DelSingleSlide.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/DelSingleSlide.java)

章节来源
- [RemoteBizService.java:40-51](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteBizService.java#L40-L51)
- [AddSingleSlide.java:14-25](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/AddSingleSlide.java#L14-L25)

### 组件四：用户状态变更（系统域）
- 输入模型：系统域的用户状态变更请求，包含用户ID与目标状态，并具备校验与日志字段转换注解。
- 输出模型：用户查询输出，包含用户基本信息、角色与状态等。
- 场景：管理员对用户状态进行启停操作，支持审计与枚举转换。

```mermaid
classDiagram
class ChangeStatusIn_API {
+Long userId
+String status
}
class ChangeStatusIn_System {
+Long userId
+String status
+校验注解
+日志字段转换
}
class UserQeuryOut {
+SysRole[] roles
+SysUser userInfo
+Long[] roleIds
+String status
+Long userId
+String nickName
+String sex
+String phonenumber
+Long organizationId
+String organizationName
+String dept
+String email
+Long roleId
+String password
}
ChangeStatusIn_System --> UserQeuryOut : "用于审计输出"
```

图示来源
- [ChangeStatusIn.java（API域）:1-27](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/ChangeStatusIn.java#L1-L27)
- [ChangeStatusIn.java（系统域）:16-44](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/ChangeStatusIn.java#L16-L44)
- [UserQeuryOut.java:16-68](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/out/UserQeuryOut.java#L16-L68)

章节来源
- [ChangeStatusIn.java（系统域）:16-44](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/ChangeStatusIn.java#L16-L44)
- [UserQeuryOut.java:16-68](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/out/UserQeuryOut.java#L16-L68)

### 组件五：通用接口（项目详情）
- 控制器：提供项目详情查询接口，基于当前登录用户所属组织进行数据隔离。
- 服务实现：组装查询参数并调用数据访问层，返回项目详情。

```mermaid
sequenceDiagram
participant C as "调用方"
participant Ctrl as "ProjectController"
participant Svc as "ProjectServiceImpl"
participant Mapper as "数据访问层"
C->>Ctrl : "GET /commonInterface/projectDetail?projectId=..."
Ctrl->>Svc : "projectDetails(projectId)"
Svc->>Svc : "注入当前登录用户组织ID"
Svc->>Mapper : "执行查询"
Mapper-->>Svc : "返回项目详情"
Svc-->>Ctrl : "返回结果"
Ctrl-->>C : "R<ProjectDetailsOut>"
```

图示来源
- [ProjectController.java:33-35](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/ProjectController.java#L33-L35)
- [ProjectServiceImpl.java:21-25](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/ProjectServiceImpl.java#L21-L25)

章节来源
- [ProjectController.java:28-35](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/ProjectController.java#L28-L35)
- [ProjectServiceImpl.java:21-25](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/ProjectServiceImpl.java#L21-L25)

## 依赖分析
- 远程调用依赖：通过Feign客户端与服务名常量进行远程调用，具备容错工厂降级能力。
- 模块内聚：API层仅定义契约，实现层负责业务逻辑与数据访问，职责清晰。
- 外部集成：系统模块控制器与服务实现通过注解与工具类增强安全与日志能力。

```mermaid
graph LR
API["RemoteBizService"] --> |Feign| SYS["系统服务实现"]
API --> |fallback| Fallback["RemoteBizFallbackFactory"]
SYS --> |Mapper| DB["数据访问层"]
SYS --> |SecurityUtils| Sec["安全上下文"]
```

图示来源
- [RemoteBizService.java:18-19](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteBizService.java#L18-L19)
- [ServiceNameConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/ServiceNameConstants.java)
- [RemoteBizFallbackFactory.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/factory/RemoteBizFallbackFactory.java)
- [ProjectServiceImpl.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/ProjectServiceImpl.java#L3)

章节来源
- [RemoteBizService.java:18-19](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteBizService.java#L18-L19)
- [ServiceNameConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/ServiceNameConstants.java)
- [RemoteBizFallbackFactory.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/factory/RemoteBizFallbackFactory.java)
- [ProjectServiceImpl.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/ProjectServiceImpl.java#L3)

## 性能考虑
- 分页查询：建议在结构化标签查询中合理设置分页大小与排序字段，避免一次性加载过多数据。
- 批量查询：脏器标签查询支持ID集合，建议限制集合长度并进行去重，减少数据库压力。
- 缓存策略：对于不频繁变动的标签数据，可在系统实现层引入缓存以降低数据库访问频次。
- 并发控制：用户状态变更等敏感操作建议结合分布式锁或幂等设计，防止并发冲突。

## 故障排查指南
- 远程调用失败：检查服务名常量与注册中心状态，确认容错工厂是否生效。
- 参数校验失败：核对请求模型字段是否为空或格式错误，特别是状态变更场景的必填项。
- 权限不足：确认调用方具备相应权限注解要求，必要时检查安全上下文与角色映射。
- 日志审计：关注日志注解生成的审计字段，定位问题时优先查看转换后的枚举值与用户信息。

章节来源
- [ServiceNameConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/ServiceNameConstants.java)
- [RemoteBizFallbackFactory.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/factory/RemoteBizFallbackFactory.java)
- [ChangeStatusIn.java（系统域）:19-27](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/ChangeStatusIn.java#L19-L27)

## 结论
业务服务API通过清晰的接口契约与强类型的领域模型，实现了结构化标签查询、脏器标签查询、切片管理以及用户状态变更等核心业务能力。借助Feign与容错工厂，系统在微服务环境下保持了高内聚、低耦合与良好的弹性。配合系统模块的日志、安全与国际化能力，整体具备可维护性与可观测性。

## 附录：接口规范与调用示例

### 接口清单与契约
- 结构化标签分页查询
  - 方法：POST
  - 路径：/structureTag/queryTag
  - 入参：结构化标签分页查询请求模型
  - 出参：分页结果包装
  - 参考路径：[RemoteBizService.java:20-21](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteBizService.java#L20-L21)，[StructureTagPageQuery.java:18-37](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/StructureTagPageQuery.java#L18-L37)

- 脏器标签查询
  - 方法：POST
  - 路径：/organTag/queryOrganTag
  - 入参：脏器标签ID集合
  - 出参：标签列表
  - 参考路径：[RemoteBizService.java:30-31](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteBizService.java#L30-L31)，[OrganTagQuery.java:15-21](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/OrganTagQuery.java#L15-L21)

- 单张切片添加
  - 方法：POST
  - 路径：/slide/addSingleSlide
  - 入参：切片ID与脏器标签ID
  - 出参：新增脏器ID
  - 参考路径：[RemoteBizService.java:40-41](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteBizService.java#L40-L41)，[AddSingleSlide.java:14-25](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/AddSingleSlide.java#L14-L25)

- 单张切片删除
  - 方法：POST
  - 路径：/slide/delSingleSlide
  - 入参：删除请求
  - 出参：删除结果标识
  - 参考路径：[RemoteBizService.java:50-51](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteBizService.java#L50-L51)，[DelSingleSlide.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/DelSingleSlide.java)

- 用户状态变更（系统域）
  - 输入模型：用户ID与目标状态（必填），具备校验与日志字段转换
  - 输出模型：用户查询输出，包含状态与基础信息
  - 参考路径：[ChangeStatusIn.java（系统域）:16-44](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/ChangeStatusIn.java#L16-L44)，[UserQeuryOut.java:16-68](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/out/UserQeuryOut.java#L16-L68)

- 通用接口：项目详情
  - 方法：GET
  - 路径：/commonInterface/projectDetail
  - 参数：项目ID
  - 出参：项目详情
  - 参考路径：[ProjectController.java:33-35](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/ProjectController.java#L33-L35)，[ProjectServiceImpl.java:21-25](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/ProjectServiceImpl.java#L21-L25)

### 业务规则说明
- 数据隔离：项目详情查询自动绑定当前登录用户的组织ID，确保查询范围受限。
- 状态枚举：用户状态变更使用枚举转换，确保日志与显示一致。
- 幂等性：建议对切片添加/删除操作引入幂等键，避免重复提交导致的数据异常。
- 事务策略：远程调用采用最终一致性，本地服务内部可通过本地事务保证单体一致性；跨服务事务建议使用消息队列或TCC模式（需在上层实现中补充）。