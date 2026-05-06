# 组织管理API

<cite>
**本文引用的文件**
- [SysOrganizationController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysOrganizationController.java)
- [SysOrganizationService.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/SysOrganizationService.java)
- [SysOrganizationServiceImpl.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysOrganizationServiceImpl.java)
- [SysOrganizationMapper.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/SysOrganizationMapper.java)
- [SysOrganizationMapper.xml](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysOrganizationMapper.xml)
- [SysOrganization.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysOrganization.java)
- [SysOrganizationAuthorization.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysOrganizationAuthorization.java)
- [OrganizationSelectVo.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/organization/OrganizationSelectVo.java)
- [OrganizationSelectResVo.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/organization/OrganizationSelectResVo.java)
- [OrganizationInsertVo.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/organization/OrganizationInsertVo.java)
- [OrganizationUpdateVo.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/organization/OrganizationUpdateVo.java)
- [OrganizationStatusEnum.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/enums/OrganizationStatusEnum.java)
- [SysDeptController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java)
- [SysUserController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java)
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
本文件面向组织管理模块，聚焦于组织架构管理、部门管理、岗位管理等核心能力，系统性梳理组织树形结构的创建、修改、删除与查询接口，并说明组织与用户的关联关系管理、权限继承与数据权限控制、批量操作与导入导出建议，以及典型业务场景与最佳实践。

## 项目结构
组织管理相关代码主要位于系统模块（system）中，采用典型的分层架构：
- 控制器层：负责HTTP接口定义与鉴权注解
- 服务层：封装业务规则与事务控制
- 持久层：MyBatis映射器与XML SQL
- 领域模型：实体类与VO类
- 枚举与常量：状态枚举、权限注解等

```mermaid
graph TB
subgraph "控制器层"
C1["SysOrganizationController"]
C2["SysDeptController"]
C3["SysUserController"]
end
subgraph "服务层"
S1["SysOrganizationService<br/>SysOrganizationServiceImpl"]
end
subgraph "持久层"
M1["SysOrganizationMapper<br/>SysOrganizationMapper.xml"]
end
subgraph "领域模型"
D1["SysOrganization"]
D2["SysOrganizationAuthorization"]
VO1["OrganizationSelectVo/ResVo/InsertVo/UpdateVo"]
E1["OrganizationStatusEnum"]
end
C1 --> S1
S1 --> M1
M1 --> D1
M1 --> D2
C2 --> S1
C3 --> S1
VO1 --> S1
E1 --> VO1
```

图表来源
- [SysOrganizationController.java:35-124](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysOrganizationController.java#L35-L124)
- [SysOrganizationServiceImpl.java:40-261](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysOrganizationServiceImpl.java#L40-L261)
- [SysOrganizationMapper.java:17-71](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/SysOrganizationMapper.java#L17-L71)
- [SysOrganizationMapper.xml:5-233](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysOrganizationMapper.xml#L5-L233)
- [SysOrganization.java:17-81](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysOrganization.java#L17-L81)
- [SysOrganizationAuthorization.java:14-73](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysOrganizationAuthorization.java#L14-L73)
- [OrganizationSelectVo.java:12-45](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/organization/OrganizationSelectVo.java#L12-L45)
- [OrganizationSelectResVo.java:15-82](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/organization/OrganizationSelectResVo.java#L15-L82)
- [OrganizationInsertVo.java:18-58](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/organization/OrganizationInsertVo.java#L18-L58)
- [OrganizationUpdateVo.java:17-50](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/organization/OrganizationUpdateVo.java#L17-L50)
- [OrganizationStatusEnum.java:9-49](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/enums/OrganizationStatusEnum.java#L9-L49)

章节来源
- [SysOrganizationController.java:35-124](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysOrganizationController.java#L35-L124)
- [SysOrganizationServiceImpl.java:40-261](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysOrganizationServiceImpl.java#L40-L261)
- [SysOrganizationMapper.xml:5-233](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysOrganizationMapper.xml#L5-L233)

## 核心组件
- 组织控制器：提供组织的查询、新增、修改、删除、状态变更等REST接口
- 组织服务：封装组织业务逻辑（含事务、校验、初始化资源）
- 组织映射器与SQL：组织与授权信息的CRUD与复杂查询
- 领域模型：组织实体、授权实体、查询与入参VO
- 状态枚举：组织状态值与标签转换

章节来源
- [SysOrganizationController.java:35-124](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysOrganizationController.java#L35-L124)
- [SysOrganizationService.java:18-72](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/SysOrganizationService.java#L18-L72)
- [SysOrganizationServiceImpl.java:40-261](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysOrganizationServiceImpl.java#L40-L261)
- [SysOrganizationMapper.java:17-71](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/SysOrganizationMapper.java#L17-L71)
- [SysOrganizationMapper.xml:5-233](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysOrganizationMapper.xml#L5-L233)
- [SysOrganization.java:17-81](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysOrganization.java#L17-L81)
- [SysOrganizationAuthorization.java:14-73](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysOrganizationAuthorization.java#L14-L73)
- [OrganizationSelectVo.java:12-45](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/organization/OrganizationSelectVo.java#L12-L45)
- [OrganizationSelectResVo.java:15-82](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/organization/OrganizationSelectResVo.java#L15-L82)
- [OrganizationInsertVo.java:18-58](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/organization/OrganizationInsertVo.java#L18-L58)
- [OrganizationUpdateVo.java:17-50](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/organization/OrganizationUpdateVo.java#L17-L50)
- [OrganizationStatusEnum.java:9-49](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/enums/OrganizationStatusEnum.java#L9-L49)

## 架构总览
组织管理API遵循“控制器-服务-持久层”分层，控制器通过鉴权注解保护接口，服务层承担业务规则与事务，持久层通过MyBatis完成数据库交互。组织与授权信息通过左连接查询，支持按多维条件分页筛选。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Ctrl as "SysOrganizationController"
participant Svc as "SysOrganizationServiceImpl"
participant Mapper as "SysOrganizationMapper"
participant XML as "SysOrganizationMapper.xml"
Client->>Ctrl : POST /organization/selectList
Ctrl->>Svc : selectList(OrganizationSelectVo)
Svc->>Mapper : selectList(OrganizationSelectVo)
Mapper->>XML : selectList(...)
XML-->>Mapper : List<OrganizationSelectResVo>
Mapper-->>Svc : List<OrganizationSelectResVo>
Svc-->>Ctrl : List<OrganizationSelectResVo>
Ctrl-->>Client : R<PageResponse<OrganizationSelectResVo>>
```

图表来源
- [SysOrganizationController.java:61-75](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysOrganizationController.java#L61-L75)
- [SysOrganizationServiceImpl.java:161-171](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysOrganizationServiceImpl.java#L161-L171)
- [SysOrganizationMapper.java:45-45](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/SysOrganizationMapper.java#L45-L45)
- [SysOrganizationMapper.xml:95-141](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysOrganizationMapper.xml#L95-L141)

## 详细组件分析

### 组织控制器（SysOrganizationController）
- 接口职责
  - 查询详情：按组织ID查询
  - 分页查询：支持名称、联系人、电话、状态、时间范围等条件
  - 新增组织：写入组织与授权信息，生成组织编号与初始化目录
  - 删除组织：逻辑删除（更新delFlag），校验用户数与授权到期
  - 更新组织：校验名称唯一、授权人数不得低于已用人数
  - 更新状态：启用/停用组织
- 权限控制
  - 使用统一鉴权注解标注各接口所需权限点
- 日志审计
  - 关键操作开启日志审计与响应加密

章节来源
- [SysOrganizationController.java:44-122](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysOrganizationController.java#L44-L122)

### 组织服务（SysOrganizationService/Impl）
- 查询详情：校验ID非空，组装状态标签与组织编号
- 新增组织：名称唯一性校验、生成组织编号、插入组织与授权记录、创建初始化文件目录
- 查询列表：多条件过滤、状态标签转换
- 删除组织：校验授权用户数为0且授权已到期
- 更新组织：名称唯一性校验、授权人数不得低于已用人数、同步更新授权表
- 更新状态：直接更新状态字段

```mermaid
flowchart TD
Start(["开始"]) --> CheckId["校验组织ID"]
CheckId --> |为空| ThrowErr["抛出异常"]
CheckId --> |通过| LoadOrg["加载组织详情"]
LoadOrg --> BuildCode["生成组织编号"]
BuildCode --> ReturnOrg["返回组织详情"]
subgraph "新增流程"
NewStart["接收新增请求"] --> DupName["校验名称唯一"]
DupName --> |重复| ThrowDup["抛出重复异常"]
DupName --> |通过| GenNumber["生成组织编号"]
GenNumber --> InsertOrg["插入组织记录"]
InsertOrg --> InsertAuth["插入授权记录"]
InsertAuth --> CreateDir["创建初始化目录"]
CreateDir --> NewEnd["新增完成"]
end
```

图表来源
- [SysOrganizationServiceImpl.java:71-82](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysOrganizationServiceImpl.java#L71-L82)
- [SysOrganizationServiceImpl.java:90-119](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysOrganizationServiceImpl.java#L90-L119)
- [SysOrganizationServiceImpl.java:179-201](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysOrganizationServiceImpl.java#L179-L201)
- [SysOrganizationServiceImpl.java:220-248](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysOrganizationServiceImpl.java#L220-L248)

章节来源
- [SysOrganizationService.java:18-72](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/SysOrganizationService.java#L18-L72)
- [SysOrganizationServiceImpl.java:40-261](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysOrganizationServiceImpl.java#L40-L261)

### 组织映射器与SQL（SysOrganizationMapper/XML）
- 查询详情：左连接授权表，按ID过滤
- 列表查询：多条件动态拼接（名称/联系人/电话/状态/时间范围）
- 插入/更新/删除：组织表字段映射与时间戳维护
- 授权查询：按组织ID查询授权信息

章节来源
- [SysOrganizationMapper.java:17-71](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/SysOrganizationMapper.java#L17-L71)
- [SysOrganizationMapper.xml:55-233](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysOrganizationMapper.xml#L55-L233)

### 领域模型与VO
- 实体类
  - 组织实体：组织ID、名称、编号、联系方式、状态、删除标志、时间与操作人
  - 授权实体：组织ID、授权用户/图像限额与使用量、授权/到期时间
- VO类
  - 查询入参：名称、联系人、电话、状态、时间范围、分页
  - 查询出参：组织基础信息、授权信息、状态标签、加密标记
  - 新增入参：组织名称、授权限额与时间、状态、组织编号
  - 更新入参：组织ID、名称、授权限额与时间、状态

章节来源
- [SysOrganization.java:17-81](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysOrganization.java#L17-L81)
- [SysOrganizationAuthorization.java:14-73](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysOrganizationAuthorization.java#L14-L73)
- [OrganizationSelectVo.java:12-45](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/organization/OrganizationSelectVo.java#L12-L45)
- [OrganizationSelectResVo.java:15-82](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/organization/OrganizationSelectResVo.java#L15-L82)
- [OrganizationInsertVo.java:18-58](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/organization/OrganizationInsertVo.java#L18-L58)
- [OrganizationUpdateVo.java:17-50](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/organization/OrganizationUpdateVo.java#L17-L50)

### 状态枚举（OrganizationStatusEnum）
- 提供状态值与标签的映射，用于查询结果展示与日志字段转换

章节来源
- [OrganizationStatusEnum.java:9-49](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/enums/OrganizationStatusEnum.java#L9-L49)

### 部门管理（SysDeptController）
- 提供部门树形结构、部门列表、部门树选择、角色绑定部门树等接口
- 支持新增、修改、删除部门，含父子关系与子部门存在性校验

章节来源
- [SysDeptController.java:35-143](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java#L35-L143)

### 用户与组织关联（SysUserController）
- 提供根据组织ID查询授权信息与组织详情的内部接口
- 提供组织下拉列表接口，便于前端选择

章节来源
- [SysUserController.java:150-165](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L150-L165)
- [SysUserController.java:281-287](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L281-L287)

## 依赖分析
- 控制器依赖服务接口，服务实现依赖映射器与授权映射器
- 映射器XML定义了组织与授权表的关联查询与多条件筛选
- VO类作为入参/出参贯穿控制器与服务层
- 状态枚举用于结果集状态标签转换

```mermaid
classDiagram
class SysOrganizationController
class SysOrganizationService
class SysOrganizationServiceImpl
class SysOrganizationMapper
class SysOrganizationMapper_xml
class SysOrganization
class SysOrganizationAuthorization
class OrganizationSelectVo
class OrganizationSelectResVo
class OrganizationInsertVo
class OrganizationUpdateVo
class OrganizationStatusEnum
SysOrganizationController --> SysOrganizationService : "依赖"
SysOrganizationServiceImpl ..|> SysOrganizationService : "实现"
SysOrganizationServiceImpl --> SysOrganizationMapper : "调用"
SysOrganizationMapper --> SysOrganizationMapper_xml : "SQL映射"
SysOrganizationMapper_xml --> SysOrganization : "结果映射"
SysOrganizationMapper_xml --> SysOrganizationAuthorization : "授权信息"
SysOrganizationController --> OrganizationSelectVo : "入参"
SysOrganizationController --> OrganizationSelectResVo : "出参"
SysOrganizationController --> OrganizationInsertVo : "入参"
SysOrganizationController --> OrganizationUpdateVo : "入参"
OrganizationSelectResVo --> OrganizationStatusEnum : "状态标签"
```

图表来源
- [SysOrganizationController.java:35-124](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysOrganizationController.java#L35-L124)
- [SysOrganizationService.java:18-72](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/SysOrganizationService.java#L18-L72)
- [SysOrganizationServiceImpl.java:40-261](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysOrganizationServiceImpl.java#L40-L261)
- [SysOrganizationMapper.java:17-71](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/SysOrganizationMapper.java#L17-L71)
- [SysOrganizationMapper.xml:5-233](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysOrganizationMapper.xml#L5-L233)
- [SysOrganization.java:17-81](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysOrganization.java#L17-L81)
- [SysOrganizationAuthorization.java:14-73](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysOrganizationAuthorization.java#L14-L73)
- [OrganizationSelectVo.java:12-45](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/organization/OrganizationSelectVo.java#L12-L45)
- [OrganizationSelectResVo.java:15-82](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/organization/OrganizationSelectResVo.java#L15-L82)
- [OrganizationInsertVo.java:18-58](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/organization/OrganizationInsertVo.java#L18-L58)
- [OrganizationUpdateVo.java:17-50](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/organization/OrganizationUpdateVo.java#L17-L50)
- [OrganizationStatusEnum.java:9-49](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/enums/OrganizationStatusEnum.java#L9-L49)

## 性能考虑
- 分页查询：控制器侧使用分页助手，SQL侧按创建时间倒序，避免全表扫描
- 动态SQL：条件拼接仅在参数存在时生效，减少无效过滤
- 结果映射：组织与授权信息通过左连接一次性返回，降低多次往返
- 初始化目录：新增组织时创建本地目录，建议结合异步任务或后台作业，避免阻塞接口

## 故障排查指南
- 参数校验错误：新增/更新时对组织名称、授权时间、到期时间等字段进行非空与格式校验
- 业务规则异常：新增时名称重复、删除时仍有用户占用、编辑时授权人数小于已用人数、删除时未到期
- 数据库异常：SQL执行失败、唯一约束冲突、外键关联问题
- 建议
  - 在服务层捕获并抛出明确的业务异常消息
  - 对关键操作开启日志审计，便于追踪
  - 对批量操作建议引入幂等与重试机制

章节来源
- [SysOrganizationServiceImpl.java:95-98](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysOrganizationServiceImpl.java#L95-L98)
- [SysOrganizationServiceImpl.java:184-195](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysOrganizationServiceImpl.java#L184-L195)
- [SysOrganizationServiceImpl.java:233-236](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysOrganizationServiceImpl.java#L233-L236)

## 结论
组织管理API以清晰的分层设计实现了组织的全生命周期管理，结合授权信息与状态枚举，提供了完善的查询、新增、修改、删除与状态变更能力。通过部门与用户接口，可进一步完善组织树形结构与用户归属关系。建议在生产环境中配合日志审计、权限控制与数据权限策略，确保组织数据的安全与一致性。

## 附录

### API规范总览
- 组织查询
  - GET /organization/selectBy?organizationId={id}
    - 权限：system:organization:query
    - 返回：组织详情（含状态标签与组织编号）
- 组织列表
  - POST /organization/selectList
    - 权限：system:organization:query
    - 请求体：名称/联系人/电话/状态/时间范围/分页
    - 返回：分页结果（含状态标签）
- 组织新增
  - POST /organization/insert
    - 权限：system:organization:add
    - 请求体：组织名称、授权限额/时间、状态、组织编号
    - 返回：操作成功提示（同时创建授权记录与初始化目录）
- 组织删除
  - POST /organization/delete
    - 权限：system:organization:remove
    - 请求体：organizationId
    - 返回：操作成功提示（逻辑删除）
- 组织更新
  - POST /organization/update
    - 权限：system:organization:edit
    - 请求体：组织ID、名称、授权限额/时间、状态
    - 返回：操作成功提示
- 组织状态变更
  - POST /organization/updateStatus
    - 权限：system:organization:status
    - 请求体：组织ID、状态
    - 返回：操作成功提示

章节来源
- [SysOrganizationController.java:44-122](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysOrganizationController.java#L44-L122)

### 组织与用户关联
- 内部接口
  - GET /user/selectByOrganizationId?organizationId={id}
    - 返回：组织授权信息（用户/图像限额与使用量、授权/到期时间）
  - GET /user/getOrganizationById?organizationId={id}
    - 返回：组织详情（含状态标签与组织编号）
- 组织下拉
  - GET /user/getOrganizationList
    - 返回：可用组织列表（用于前端选择）

章节来源
- [SysUserController.java:150-165](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L150-L165)
- [SysUserController.java:281-287](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L281-L287)

### 权限继承与数据权限控制
- 组织层级在权限体系中的作用
  - 组织作为用户归属的基本单位，通常与角色/菜单/数据范围形成关联
  - 通过组织ID可限定用户可见的数据范围（如仅限本组织或下级组织）
- 技术实现要点
  - 在服务层或拦截器中注入当前用户所属组织ID，作为数据权限过滤条件
  - 对涉及组织树的操作（新增/移动/删除）需校验组织间父子关系与授权到期状态
  - 对用户操作（新增/删除/修改）需校验组织授权限额与使用量

[本节为概念性说明，无需列出具体文件来源]

### 批量操作与导入导出建议
- 批量新增/更新/删除
  - 建议在服务层封装批量事务，逐条校验并记录失败项
  - 引入幂等键（如组织编号）避免重复
- 导入/导出
  - 导出：基于分页查询接口，按条件导出CSV/Excel
  - 导入：解析文件后调用批量新增接口，失败项单独记录并回传
  - 注意：导入前进行字段校验与唯一性检查

[本节为通用实践建议，无需列出具体文件来源]

### 典型业务场景与最佳实践
- 场景一：新建组织并分配额度
  - 步骤：调用新增接口，填写组织名称与授权时间/到期时间；系统自动生成组织编号并创建初始化目录
  - 最佳实践：提前规划组织编号规则，确保唯一性；授权到期时间合理设置
- 场景二：调整组织授权额度
  - 步骤：调用更新接口，注意授权人数不得低于当前使用量
  - 最佳实践：在前端提示当前使用量，避免失败
- 场景三：停用组织
  - 步骤：调用状态变更接口，将状态设为停用
  - 最佳实践：停用前清理组织内用户或迁移至其他组织
- 场景四：删除组织
  - 步骤：确认组织内无用户且授权已到期，调用删除接口
  - 最佳实践：删除前进行二次确认与审计日志记录

[本节为业务流程说明，无需列出具体文件来源]