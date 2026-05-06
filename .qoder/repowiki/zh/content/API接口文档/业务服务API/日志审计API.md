# 日志审计API

<cite>
**本文引用的文件**
- [LogAuditController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/LogAuditController.java)
- [LogAuditQueryService.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/LogAuditQueryService.java)
- [LogAuditQueryServiceImpl.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/LogAuditQueryServiceImpl.java)
- [LogAuditQueryMapper.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/LogAuditQueryMapper.java)
- [LogAuditQueryMapper.xml](file://staitech-modules/staitech-system/src/main/resources/mapper/system/LogAuditQueryMapper.xml)
- [LogAuditPageQueryReq.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/LogAuditPageQueryReq.java)
- [LogAuditPageDownloadReq.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/LogAuditPageDownloadReq.java)
- [LogAuditPageQueryResp.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/LogAuditPageQueryResp.java)
- [LogAuditExcelVO.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/LogAuditExcelVO.java)
- [LogAuditExcelEnVO.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/LogAuditExcelEnVO.java)
- [LogTypeEnum.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/enums/LogTypeEnum.java)
- [OperationTypeEnum.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/enums/OperationTypeEnum.java)
- [PageRequest.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/PageRequest.java)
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
本文件为日志审计模块的API接口文档，覆盖以下核心能力：
- 操作日志查询：支持按日志类型、项目、模块、页面、操作类型、操作对象、操作人、IP、时间范围等多维条件筛选，分页查询与排序。
- 登录日志查询：通过统一日志模型承载登录/登出等会话类事件，可与操作日志合并查询或独立筛选。
- 日志审计统计：基于查询接口可进行聚合统计（如按操作类型、模块、日期分布等），具体统计接口需结合业务扩展。
- 日志导出与批量处理：支持将查询结果导出为Excel，包含中英双语列头，单次导出上限控制。
- 合规性与数据保留：接口层不直接定义保留策略，建议在部署侧结合法规制定保留周期与归档策略。
- 存储结构与查询优化：采用JSONB字段存储变更详情与操作对象，MyBatis映射+条件拼接+递归CTE实现复杂文本检索。
- 性能监控与容量管理：建议对查询热点字段建立索引、限制导出规模、使用只读从库、缓存静态枚举与菜单字典。
- 完整业务场景示例：登录审计、项目变更审计、批量导出等典型流程。

## 项目结构
日志审计API位于系统模块（system）中，采用“控制器-服务-持久层”的分层设计，并通过MyBatis XML完成复杂SQL与JSONB解析。

```mermaid
graph TB
C["LogAuditController<br/>REST 控制器"] --> S["LogAuditQueryService<br/>服务接口"]
S --> SI["LogAuditQueryServiceImpl<br/>服务实现"]
SI --> M["LogAuditQueryMapper<br/>MyBatis Mapper"]
M --> XML["LogAuditQueryMapper.xml<br/>XML SQL 映射"]
SI --> E1["LogAuditExcelVO<br/>中文导出模型"]
SI --> E2["LogAuditExcelEnVO<br/>英文导出模型"]
SI --> ENUM1["LogTypeEnum<br/>日志类型枚举"]
SI --> ENUM2["OperationTypeEnum<br/>操作类型枚举"]
C --> REQ1["LogAuditPageQueryReq<br/>查询请求"]
C --> REQ2["LogAuditPageDownloadReq<br/>导出请求"]
REQ1 --> PR["PageRequest<br/>分页基类"]
```

图表来源
- [LogAuditController.java:1-88](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/LogAuditController.java#L1-L88)
- [LogAuditQueryServiceImpl.java:1-473](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/LogAuditQueryServiceImpl.java#L1-L473)
- [LogAuditQueryMapper.java:1-23](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/LogAuditQueryMapper.java#L1-L23)
- [LogAuditQueryMapper.xml:1-224](file://staitech-modules/staitech-system/src/main/resources/mapper/system/LogAuditQueryMapper.xml#L1-L224)
- [LogAuditPageQueryReq.java:1-73](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/LogAuditPageQueryReq.java#L1-L73)
- [LogAuditPageDownloadReq.java:1-81](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/LogAuditPageDownloadReq.java#L1-L81)
- [PageRequest.java:1-49](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/PageRequest.java#L1-L49)

章节来源
- [LogAuditController.java:1-88](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/LogAuditController.java#L1-L88)
- [LogAuditQueryServiceImpl.java:1-473](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/LogAuditQueryServiceImpl.java#L1-L473)
- [LogAuditQueryMapper.java:1-23](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/LogAuditQueryMapper.java#L1-L23)
- [LogAuditQueryMapper.xml:1-224](file://staitech-modules/staitech-system/src/main/resources/mapper/system/LogAuditQueryMapper.xml#L1-L224)
- [LogAuditPageQueryReq.java:1-73](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/LogAuditPageQueryReq.java#L1-L73)
- [LogAuditPageDownloadReq.java:1-81](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/LogAuditPageDownloadReq.java#L1-L81)
- [PageRequest.java:1-49](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/PageRequest.java#L1-L49)

## 核心组件
- 控制器层：提供对外HTTP接口，负责参数接收、鉴权上下文注入与响应封装。
- 服务层：实现查询、导出、枚举翻译、Excel构建等逻辑。
- 持久层：基于MyBatis XML执行SQL，利用JSONB类型处理器解析复杂结构。
- 数据模型：查询请求、导出请求、响应VO、Excel导出VO、枚举类型。

章节来源
- [LogAuditController.java:1-88](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/LogAuditController.java#L1-L88)
- [LogAuditQueryServiceImpl.java:1-473](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/LogAuditQueryServiceImpl.java#L1-L473)
- [LogAuditQueryMapper.java:1-23](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/LogAuditQueryMapper.java#L1-L23)
- [LogAuditQueryMapper.xml:1-224](file://staitech-modules/staitech-system/src/main/resources/mapper/system/LogAuditQueryMapper.xml#L1-L224)
- [LogAuditPageQueryReq.java:1-73](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/LogAuditPageQueryReq.java#L1-L73)
- [LogAuditPageDownloadReq.java:1-81](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/LogAuditPageDownloadReq.java#L1-L81)
- [LogAuditPageQueryResp.java:1-139](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/LogAuditPageQueryResp.java#L1-L139)
- [LogAuditExcelVO.java:1-91](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/LogAuditExcelVO.java#L1-L91)
- [LogAuditExcelEnVO.java:1-91](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/LogAuditExcelEnVO.java#L1-L91)
- [LogTypeEnum.java:1-49](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/enums/LogTypeEnum.java#L1-L49)
- [OperationTypeEnum.java:1-172](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/enums/OperationTypeEnum.java#L1-L172)
- [PageRequest.java:1-49](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/PageRequest.java#L1-L49)

## 架构总览
日志审计API遵循标准的MVC与分层架构，控制器接收请求后注入组织上下文，调用服务层完成查询与导出，服务层通过Mapper执行SQL并映射到响应对象。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Ctrl as "LogAuditController"
participant Svc as "LogAuditQueryService"
participant Impl as "LogAuditQueryServiceImpl"
participant Mapper as "LogAuditQueryMapper"
participant XML as "LogAuditQueryMapper.xml"
Client->>Ctrl : POST "/logAudit/list"
Ctrl->>Ctrl : 注入机构ID与校验参数
Ctrl->>Svc : selectAll(req)
Svc->>Impl : selectAll(req)
Impl->>Mapper : count(req)
Mapper->>XML : 执行count SQL
Impl->>Mapper : selectAll(req)
Mapper->>XML : 执行selectAll SQL
XML-->>Impl : 结果集(含JSONB)
Impl-->>Ctrl : PageResponse<LogAuditPageQueryResp>
Ctrl-->>Client : 返回分页数据
```

图表来源
- [LogAuditController.java:63-70](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/LogAuditController.java#L63-L70)
- [LogAuditQueryServiceImpl.java:142-226](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/LogAuditQueryServiceImpl.java#L142-L226)
- [LogAuditQueryMapper.java:17-23](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/LogAuditQueryMapper.java#L17-L23)
- [LogAuditQueryMapper.xml:66-150](file://staitech-modules/staitech-system/src/main/resources/mapper/system/LogAuditQueryMapper.xml#L66-L150)

## 详细组件分析

### 控制器：LogAuditController
- 路由前缀：/logAudit
- 接口概览
  - GET /logAudit/projectList：获取所属项目列表（按机构过滤）
  - GET /logAudit/moduleList：获取模块列表（固定顺序）
  - GET /logAudit/pageList：获取页面列表（固定顺序）
  - POST /logAudit/list：分页查询日志列表
  - POST /logAudit/export：导出日志为Excel

参数与行为要点
- 分页查询接口在进入服务前注入机构ID与校验参数。
- 导出接口将请求转换为查询请求，限定单次导出条数上限，写入响应流并返回文件名。

章节来源
- [LogAuditController.java:1-88](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/LogAuditController.java#L1-L88)

### 服务：LogAuditQueryService 与实现
- 功能职责
  - 项目/模块/页面列表：基于固定顺序与菜单映射生成下拉选项。
  - 分页查询：计算总数、构造偏移、查询并填充中文/英文标签与关联对象名称。
  - 导出：根据语言选择中/英Excel模型，展开主行-字段行-子行结构，写入响应流。

复杂逻辑说明
- 枚举翻译：日志类型、操作类型、模块/页面特殊值映射。
- 关联对象解析：项目名、菜单名、用户显示名。
- Excel构建：支持三层嵌套（主行-字段行-子行），数值标准化展示。

章节来源
- [LogAuditQueryService.java:1-200](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/LogAuditQueryService.java#L1-L200)
- [LogAuditQueryServiceImpl.java:1-473](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/LogAuditQueryServiceImpl.java#L1-L473)

### 持久层：LogAuditQueryMapper 与 XML
- Mapper接口
  - selectAll(LogAuditPageQueryReq)：返回分页结果
  - count(LogAuditPageQueryReq)：返回总数
- XML实现要点
  - 条件拼接：支持日志类型、项目、模块、页面、操作类型、操作人、IP、时间范围、机构ID。
  - 文本检索：当提供“操作对象”关键词时，使用递归CTE遍历JSONB change_data 与 operation_objects，匹配name/nameEn/value/valueEn。
  - 排序与分页：按日志ID倒序，LIMIT/OFFSET分页。
  - JSONB解析：通过类型处理器映射 operation_objects 与 change_data。

```mermaid
flowchart TD
Start(["开始"]) --> BuildWhere["拼接WHERE条件<br/>类型/项目/模块/页面/操作类型/操作人/IP/时间/机构"]
BuildWhere --> HasKeyword{"是否提供操作对象关键词？"}
HasKeyword -- 是 --> RecCTE["递归CTE遍历JSONB<br/>change_data与operation_objects"]
RecCTE --> Match["匹配name/nameEn/value/valueEn"]
Match --> Join["与主表JOIN去重"]
HasKeyword -- 否 --> DirectSel["直接查询"]
Join --> OrderLimit["ORDER BY ID DESC<br/>LIMIT/OFFSET"]
DirectSel --> OrderLimit
OrderLimit --> End(["结束"])
```

图表来源
- [LogAuditQueryMapper.xml:18-65](file://staitech-modules/staitech-system/src/main/resources/mapper/system/LogAuditQueryMapper.xml#L18-L65)
- [LogAuditQueryMapper.xml:66-150](file://staitech-modules/staitech-system/src/main/resources/mapper/system/LogAuditQueryMapper.xml#L66-L150)
- [LogAuditQueryMapper.xml:151-222](file://staitech-modules/staitech-system/src/main/resources/mapper/system/LogAuditQueryMapper.xml#L151-L222)

章节来源
- [LogAuditQueryMapper.java:1-23](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/LogAuditQueryMapper.java#L1-L23)
- [LogAuditQueryMapper.xml:1-224](file://staitech-modules/staitech-system/src/main/resources/mapper/system/LogAuditQueryMapper.xml#L1-L224)

### 数据模型与枚举
- 查询请求模型：LogAuditPageQueryReq 继承分页基类，包含多维筛选字段与机构ID。
- 导出请求模型：LogAuditPageDownloadReq 复用查询请求字段，用于导出场景。
- 响应模型：LogAuditPageQueryResp 包含日志类型、模块/页面名称、操作类型、操作对象、变更数据、原因、操作人、IP、时间等。
- Excel模型：LogAuditExcelVO/EnVO 展开主行-字段行-子行结构，便于导出。
- 枚举：LogTypeEnum、OperationTypeEnum 提供中英标签与映射。

章节来源
- [LogAuditPageQueryReq.java:1-73](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/LogAuditPageQueryReq.java#L1-L73)
- [LogAuditPageDownloadReq.java:1-81](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/LogAuditPageDownloadReq.java#L1-L81)
- [LogAuditPageQueryResp.java:1-139](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/LogAuditPageQueryResp.java#L1-L139)
- [LogAuditExcelVO.java:1-91](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/LogAuditExcelVO.java#L1-L91)
- [LogAuditExcelEnVO.java:1-91](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/LogAuditExcelEnVO.java#L1-L91)
- [LogTypeEnum.java:1-49](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/enums/LogTypeEnum.java#L1-L49)
- [OperationTypeEnum.java:1-172](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/enums/OperationTypeEnum.java#L1-L172)
- [PageRequest.java:1-49](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/PageRequest.java#L1-L49)

## 依赖分析
- 控制器依赖服务接口与领域模型。
- 服务实现依赖Mapper、枚举、Excel工具与用户/项目/菜单查询。
- Mapper依赖XML映射与JSONB类型处理器。
- 查询请求复用通用分页基类。

```mermaid
classDiagram
class LogAuditController
class LogAuditQueryService
class LogAuditQueryServiceImpl
class LogAuditQueryMapper
class LogAuditQueryMapper_xml
class LogAuditPageQueryReq
class LogAuditPageDownloadReq
class LogAuditPageQueryResp
class LogAuditExcelVO
class LogAuditExcelEnVO
class LogTypeEnum
class OperationTypeEnum
class PageRequest
LogAuditController --> LogAuditQueryService : "依赖"
LogAuditQueryService <|.. LogAuditQueryServiceImpl : "实现"
LogAuditQueryServiceImpl --> LogAuditQueryMapper : "调用"
LogAuditQueryMapper --> LogAuditQueryMapper_xml : "映射"
LogAuditQueryServiceImpl --> LogAuditPageQueryReq : "输入"
LogAuditQueryServiceImpl --> LogAuditPageQueryResp : "输出"
LogAuditQueryServiceImpl --> LogAuditExcelVO : "导出"
LogAuditQueryServiceImpl --> LogAuditExcelEnVO : "导出"
LogAuditQueryServiceImpl --> LogTypeEnum : "枚举翻译"
LogAuditQueryServiceImpl --> OperationTypeEnum : "枚举翻译"
LogAuditPageQueryReq --> PageRequest : "继承"
LogAuditPageDownloadReq --> LogAuditPageQueryReq : "复用字段"
```

图表来源
- [LogAuditController.java:1-88](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/LogAuditController.java#L1-L88)
- [LogAuditQueryServiceImpl.java:1-473](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/LogAuditQueryServiceImpl.java#L1-L473)
- [LogAuditQueryMapper.java:1-23](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/LogAuditQueryMapper.java#L1-L23)
- [LogAuditQueryMapper.xml:1-224](file://staitech-modules/staitech-system/src/main/resources/mapper/system/LogAuditQueryMapper.xml#L1-L224)
- [LogAuditPageQueryReq.java:1-73](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/LogAuditPageQueryReq.java#L1-L73)
- [LogAuditPageDownloadReq.java:1-81](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/LogAuditPageDownloadReq.java#L1-L81)
- [LogAuditPageQueryResp.java:1-139](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/LogAuditPageQueryResp.java#L1-L139)
- [LogAuditExcelVO.java:1-91](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/LogAuditExcelVO.java#L1-L91)
- [LogAuditExcelEnVO.java:1-91](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/LogAuditExcelEnVO.java#L1-L91)
- [LogTypeEnum.java:1-49](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/enums/LogTypeEnum.java#L1-L49)
- [OperationTypeEnum.java:1-172](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/enums/OperationTypeEnum.java#L1-L172)
- [PageRequest.java:1-49](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/PageRequest.java#L1-L49)

## 性能考虑
- 查询优化
  - 对高频筛选字段（如日志类型、项目ID、模块ID、页面ID、操作类型ID、创建人、IP、时间）建议建立合适索引。
  - JSONB全文检索通过递归CTE实现，建议在关键词长度与匹配范围上做限制，避免全表扫描。
  - 使用只读从库（@DS("slave")）减轻主库压力。
- 分页与导出
  - 分页默认按ID倒序，确保稳定性；建议在大数据量场景下限制最大页大小与最大导出条数。
  - 导出接口单次限制为固定上限，避免内存溢出。
- 缓存策略
  - 枚举与菜单字典可缓存，减少重复查询。
- 监控与容量
  - 建议埋点统计查询耗时、命中率、导出次数与大小，结合数据库慢查询日志定位瓶颈。
  - 容量规划依据日均/峰值日志量与保留周期，评估存储与备份成本。

## 故障排查指南
- 导出异常
  - 现象：导出失败或文件为空。
  - 排查：检查响应头设置、输出流写入、语言参数、Excel模型构建逻辑。
  - 参考路径：[LogAuditQueryServiceImpl.java:228-258](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/LogAuditQueryServiceImpl.java#L228-L258)
- 查询无结果
  - 现象：返回空列表或总数为0。
  - 排查：确认筛选条件是否过严、关键词是否正确、时间范围是否包含数据、机构ID是否正确。
  - 参考路径：[LogAuditQueryMapper.xml:18-65](file://staitech-modules/staitech-system/src/main/resources/mapper/system/LogAuditQueryMapper.xml#L18-L65)
- JSONB解析错误
  - 现象：operation_objects/change_data 解析异常。
  - 排查：确认字段类型处理器配置、数据格式一致性。
  - 参考路径：[LogAuditQueryMapper.xml:11-12](file://staitech-modules/staitech-system/src/main/resources/mapper/system/LogAuditQueryMapper.xml#L11-L12)
- 性能问题
  - 现象：查询/导出超时。
  - 排查：查看慢查询日志、索引缺失、递归CTE深度、分页大小、从库负载。
  - 参考路径：[LogAuditQueryMapper.xml:66-150](file://staitech-modules/staitech-system/src/main/resources/mapper/system/LogAuditQueryMapper.xml#L66-L150)

章节来源
- [LogAuditQueryServiceImpl.java:228-258](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/LogAuditQueryServiceImpl.java#L228-L258)
- [LogAuditQueryMapper.xml:11-12](file://staitech-modules/staitech-system/src/main/resources/mapper/system/LogAuditQueryMapper.xml#L11-L12)
- [LogAuditQueryMapper.xml:66-150](file://staitech-modules/staitech-system/src/main/resources/mapper/system/LogAuditQueryMapper.xml#L66-L150)

## 结论
日志审计API提供了完善的查询、导出与国际化支持，通过JSONB结构化存储与MyBatis XML实现灵活检索。建议在生产环境中完善索引、限制导出规模、启用只读从库与缓存策略，并结合监控与容量规划保障稳定性与性能。

## 附录

### 接口清单与参数规范

- 获取所属项目列表
  - 方法：POST
  - 路径：/logAudit/projectList
  - 参数：无
  - 返回：项目列表（项目ID、项目名称）

- 获取模块列表
  - 方法：POST
  - 路径：/logAudit/moduleList
  - 参数：无
  - 返回：模块列表（模块ID、模块名称、英文名）

- 获取页面列表
  - 方法：POST
  - 路径：/logAudit/pageList
  - 参数：无
  - 返回：页面列表（页面ID、页面名称、英文名）

- 分页查询日志列表
  - 方法：POST
  - 路径：/logAudit/list
  - 请求体：LogAuditPageQueryReq
    - pageNum：当前页码（必填）
    - pageSize：每页数量（必填）
    - logType：日志类型（1-系统；2-项目）
    - projectId：所属项目ID
    - moduleIds：模块ID列表
    - pageIds：页面ID列表
    - operationTypeIds：操作类型ID列表
    - operationObject：操作对象关键词（模糊匹配）
    - createBys：操作人ID列表
    - ip：IP地址（模糊匹配）
    - createTimeParams：操作时间范围（beginTime、endTime）
    - organizationId：机构ID（自动注入）
    - offset：分页偏移（内部使用）
  - 响应：PageResponse<LogAuditPageQueryResp>
    - pageNum、pageSize、total、pages
    - list：每条日志包含日志类型、模块/页面名称、操作类型、操作对象、变更数据、原因、操作人、IP、时间等

- 导出日志
  - 方法：POST
  - 路径：/logAudit/export
  - 请求体：LogAuditPageDownloadReq（字段同上）
  - 响应：Excel文件（Content-Disposition：附件下载）
  - 行展开：主行-字段行-子行，支持中/英双语列头

章节来源
- [LogAuditController.java:42-86](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/LogAuditController.java#L42-L86)
- [LogAuditPageQueryReq.java:17-72](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/LogAuditPageQueryReq.java#L17-L72)
- [LogAuditPageDownloadReq.java:18-80](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/LogAuditPageDownloadReq.java#L18-L80)
- [LogAuditPageQueryResp.java:19-139](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/LogAuditPageQueryResp.java#L19-L139)
- [LogAuditExcelVO.java:16-91](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/LogAuditExcelVO.java#L16-L91)
- [LogAuditExcelEnVO.java:16-91](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/LogAuditExcelEnVO.java#L16-L91)

### 查询条件与排序规则
- 筛选条件
  - 单值/多值：日志类型、项目ID、模块ID列表、页面ID列表、操作类型ID列表、操作人ID列表
  - 文本：操作对象关键词（支持operation_objects与change_data中的name/nameEn/value/valueEn）
  - IP：模糊匹配
  - 时间：起止时间（精确到秒）
  - 机构：自动注入
- 排序规则
  - 默认按日志ID倒序
- 分页规则
  - 偏移 = (pageNum - 1) × pageSize
  - 导出接口默认单次导出上限（服务端限制）

章节来源
- [LogAuditQueryMapper.xml:18-65](file://staitech-modules/staitech-system/src/main/resources/mapper/system/LogAuditQueryMapper.xml#L18-L65)
- [LogAuditQueryMapper.xml:148-149](file://staitech-modules/staitech-system/src/main/resources/mapper/system/LogAuditQueryMapper.xml#L148-L149)
- [LogAuditQueryServiceImpl.java:147-148](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/LogAuditQueryServiceImpl.java#L147-L148)

### 日志数据导出与批量处理
- 导出模型
  - 中文：LogAuditExcelVO
  - 英文：LogAuditExcelEnVO
- 导出流程
  - 控制器接收请求，注入机构ID与默认分页参数，调用服务查询，再写入响应流
  - 服务根据语言选择对应模型，展开三层结构，写入Excel
- 批量处理
  - 建议前端分批请求（如按日期区间），服务端限制单次导出条数，避免超时与内存压力

章节来源
- [LogAuditController.java:72-86](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/LogAuditController.java#L72-L86)
- [LogAuditQueryServiceImpl.java:228-258](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/LogAuditQueryServiceImpl.java#L228-L258)
- [LogAuditExcelVO.java:16-91](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/LogAuditExcelVO.java#L16-L91)
- [LogAuditExcelEnVO.java:16-91](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/LogAuditExcelEnVO.java#L16-L91)

### 合规性与数据保留策略
- 合规性要求
  - 日志应满足可追溯、不可抵赖、完整性与可用性要求；登录/敏感操作需单独标识与强化审计。
- 数据保留策略
  - 建议按法规与业务需求设定保留周期（如180天/1年），到期清理或迁移至离线存储。
  - 导出与下载需纳入操作审计（已提供导出操作类型）。

[本节为通用指导，无需特定文件引用]

### 存储结构与查询优化技术
- 存储结构
  - JSONB字段：operation_objects（操作对象集合）、change_data（变更详情树）
  - 结果映射：MyBatis类型处理器解析JSONB
- 查询优化
  - 索引：针对常用筛选字段建立索引
  - 递归CTE：仅在提供关键词时启用，避免全表扫描
  - 只读从库：降低主库压力
  - 缓存：枚举与菜单字典缓存

章节来源
- [LogAuditQueryMapper.xml:11-12](file://staitech-modules/staitech-system/src/main/resources/mapper/system/LogAuditQueryMapper.xml#L11-L12)
- [LogAuditQueryMapper.xml:66-150](file://staitech-modules/staitech-system/src/main/resources/mapper/system/LogAuditQueryMapper.xml#L66-L150)
- [LogAuditQueryMapper.java:17-18](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/LogAuditQueryMapper.java#L17-L18)

### 性能监控与容量管理方案
- 监控指标
  - 查询耗时、导出耗时、导出文件大小、分页查询次数与结果集大小
- 容量管理
  - 评估日均/峰值日志量、保留周期、索引与归档策略
  - 使用只读从库与缓存提升查询性能

[本节为通用指导，无需特定文件引用]

### 完整业务场景示例与异常处理机制
- 场景示例
  - 登录审计：筛选登录/登出操作，按时间范围与IP过滤，导出近7天登录日志
  - 项目变更审计：筛选项目类日志，按模块/页面过滤，导出变更详情
  - 批量导出：前端按周/月分批导出，避免单次超大导出
- 异常处理
  - 导出异常：捕获并记录日志，保证接口幂等与响应体安全
  - 查询异常：校验参数与索引，必要时调整筛选条件

章节来源
- [LogAuditQueryServiceImpl.java:254-257](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/LogAuditQueryServiceImpl.java#L254-L257)
- [OperationTypeEnum.java:10-14](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/enums/OperationTypeEnum.java#L10-L14)