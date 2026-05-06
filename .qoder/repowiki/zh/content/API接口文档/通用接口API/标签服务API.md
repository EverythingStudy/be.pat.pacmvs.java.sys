# 标签服务API

<cite>
**本文引用的文件**
- [LabelEntity.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/LabelEntity.java)
- [RemoteLabelService.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteLabelService.java)
- [OrganTagQuery.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/OrganTagQuery.java)
- [OrganTagQueryVo.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/OrganTagQueryVo.java)
- [StructureTagPageQuery.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/StructureTagPageQuery.java)
- [StructureTagPageVo.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/StructureTagPageVo.java)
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
本文件面向标签服务API，聚焦于标签管理、标签查询与标签关联等能力的接口规范说明。结合仓库中已有的领域模型与远程服务声明，文档梳理了标签实体的数据结构、标签查询的分页与过滤参数、以及通过远程服务进行标注与标准化处理的接口契约。同时，针对病理图片处理场景，给出标签系统的业务逻辑说明、调用流程与数据结构要点，帮助开发者快速集成与排障。

## 项目结构
与标签服务API直接相关的代码位于系统API模块中，包含以下关键部分：
- 领域模型：标签实体与查询参数/返回对象
- 远程服务接口：通过Feign声明对“phoenix”服务的标注与标准化调用
- 分页与过滤：脏器标签与结构标签的查询参数与返回视图对象

```mermaid
graph TB
subgraph "系统API模块"
A["LabelEntity<br/>标签实体"]
B["OrganTagQuery<br/>脏器标签查询参数"]
C["OrganTagQueryVo<br/>脏器标签查询返回"]
D["StructureTagPageQuery<br/>结构标签分页查询参数"]
E["StructureTagPageVo<br/>结构标签分页查询返回"]
F["RemoteLabelService<br/>远程标签服务接口"]
end
F --> |"POST /get_label"| A
F --> |"POST /Standard"| A
F --> |"POST /marking"| A
F --> |"POST /algo_examine"| A
```

**图表来源**
- [RemoteLabelService.java:16-31](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteLabelService.java#L16-L31)
- [LabelEntity.java:14-41](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/LabelEntity.java#L14-L41)
- [OrganTagQuery.java:15-21](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/OrganTagQuery.java#L15-L21)
- [OrganTagQueryVo.java:12-89](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/OrganTagQueryVo.java#L12-L89)
- [StructureTagPageQuery.java:18-37](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/StructureTagPageQuery.java#L18-L37)
- [StructureTagPageVo.java:11-42](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/StructureTagPageVo.java#L11-L42)

**章节来源**
- [RemoteLabelService.java:16-31](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteLabelService.java#L16-L31)
- [LabelEntity.java:14-41](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/LabelEntity.java#L14-L41)
- [OrganTagQuery.java:15-21](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/OrganTagQuery.java#L15-L21)
- [OrganTagQueryVo.java:12-89](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/OrganTagQueryVo.java#L12-L89)
- [StructureTagPageQuery.java:18-37](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/StructureTagPageQuery.java#L18-L37)
- [StructureTagPageVo.java:11-42](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/StructureTagPageVo.java#L11-L42)

## 核心组件
- 标签实体（LabelEntity）
  - 描述：承载单张图像上的标注信息，包含点坐标、状态、层级、起止位置、用户、图像ID等字段。
  - 关键字段：point（多边形或点序列）、status（标注状态）、tier（层级）、start_location/end_location（矩形范围）、user/imageId（上下文标识）。
- 脏器标签查询参数与返回
  - 查询参数（OrganTagQuery）：按脏器标签ID集合进行筛选。
  - 查询返回（OrganTagQueryVo）：包含脏器名称、英文名、标签编码、简称、组织机构ID、RGB/色值、创建/更新信息、删除标志、算法支持状态等。
- 结构标签分页查询参数与返回
  - 查询参数（StructureTagPageQuery）：支持按结构标签集ID、标签名称、结构ID/名称、创建时间范围、组织ID、结构标签ID集合等条件分页查询。
  - 查询返回（StructureTagPageVo）：包含脏器编号、中文/英文结构名称、标签名称、颜色（名称/RGB/HEX）、结构编号、图层顺序、用户名、创建时间、结构标签ID等。
- 远程标签服务接口（RemoteLabelService）
  - 提供四个标注/标准化相关接口：获取标签、标准化、批量标注、算法审核。
  - 请求体均为JSON对象或JSON对象列表，响应为JSON对象。

**章节来源**
- [LabelEntity.java:14-41](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/LabelEntity.java#L14-L41)
- [OrganTagQuery.java:15-21](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/OrganTagQuery.java#L15-L21)
- [OrganTagQueryVo.java:12-89](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/OrganTagQueryVo.java#L12-L89)
- [StructureTagPageQuery.java:18-37](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/StructureTagPageQuery.java#L18-L37)
- [StructureTagPageVo.java:11-42](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/StructureTagPageVo.java#L11-L42)
- [RemoteLabelService.java:16-31](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteLabelService.java#L16-L31)

## 架构总览
标签服务API通过远程服务接口对接外部“phoenix”服务，完成标签的获取、标准化、批量标注与算法审核。系统侧提供标签实体与查询参数/返回对象，用于支撑前端与上层业务的标签管理与展示。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant API as "系统API"
participant Remote as "RemoteLabelService"
participant Phoenix as "phoenix服务"
Client->>API : "提交标签实体/查询参数"
API->>Remote : "调用远程标注/标准化接口"
Remote->>Phoenix : "POST /get_label 或 /Standard 或 /marking 或 /algo_examine"
Phoenix-->>Remote : "返回JSON结果"
Remote-->>API : "封装响应"
API-->>Client : "返回结果"
```

**图表来源**
- [RemoteLabelService.java:16-31](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteLabelService.java#L16-L31)

## 详细组件分析

### 组件一：标签实体（LabelEntity）
- 数据结构要点
  - 坐标：point为二维整数列表，描述图像上的点序列；start_location/end_location可表达矩形范围。
  - 状态：status用于区分预加载图像与标注轮廓等不同阶段。
  - 层级：tier指示当前标注层级。
  - 上下文：user标识当前用户，imageId标识所属图像。
- 典型用途
  - 在标注流程中传递点位、范围与上下文信息，供后端或外部服务进行处理与持久化。

```mermaid
classDiagram
class LabelEntity {
+String source_image_path
+List[]Integer~~ point
+String status
+Integer tier
+Integer[] start_location
+Integer[] end_location
+String user
+String imageId
}
```

**图表来源**
- [LabelEntity.java:14-41](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/LabelEntity.java#L14-L41)

**章节来源**
- [LabelEntity.java:14-41](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/LabelEntity.java#L14-L41)

### 组件二：脏器标签查询（OrganTagQuery / OrganTagQueryVo）
- 查询参数（OrganTagQuery）
  - 支持按脏器标签ID集合进行筛选，便于批量查询或关联过滤。
- 查询返回（OrganTagQueryVo）
  - 返回脏器名称、英文名、标签编码、简称、组织机构ID、颜色（RGB/色值）、创建/更新信息、删除标志、算法支持状态等，便于前端展示与业务判断。

```mermaid
classDiagram
class OrganTagQuery {
+Long[] organTagIds
}
class OrganTagQueryVo {
+Long organTagId
+String speciesId
+String organName
+String organEn
+String organTagCode
+String abbreviation
+Long organizationId
+String rgb
+String chromaticValue
+Date createTime
+Long createBy
+Long updateBy
+Date updateTime
+Boolean delFlag
+Integer algorithmSupportStatus
}
```

**图表来源**
- [OrganTagQuery.java:15-21](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/OrganTagQuery.java#L15-L21)
- [OrganTagQueryVo.java:12-89](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/OrganTagQueryVo.java#L12-L89)

**章节来源**
- [OrganTagQuery.java:15-21](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/OrganTagQuery.java#L15-L21)
- [OrganTagQueryVo.java:12-89](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/OrganTagQueryVo.java#L12-L89)

### 组件三：结构标签分页查询（StructureTagPageQuery / StructureTagPageVo）
- 查询参数（StructureTagPageQuery）
  - 支持按结构标签集ID、标签名称、结构ID/名称、创建时间范围、组织ID、结构标签ID集合等条件进行分页查询。
- 查询返回（StructureTagPageVo）
  - 返回脏器编号、中文/英文结构名称、标签名称、颜色（名称/RGB/HEX）、结构编号、图层顺序、用户名、创建时间、结构标签ID等，便于前端渲染与排序。

```mermaid
classDiagram
class StructureTagPageQuery {
+Long structureTagSetId
+String structureTagName
+String structureId
+String structureName
+DateRangeReq createTimeParams
+Long organizationId
+Long[] structureTagIds
}
class StructureTagPageVo {
+String organCode
+String name
+String nameEn
+String structureTagName
+String color
+String rgb
+String hex
+String structureId
+Integer orderNumber
+String userName
+Date createTime
+Long structureTagId
}
```

**图表来源**
- [StructureTagPageQuery.java:18-37](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/StructureTagPageQuery.java#L18-L37)
- [StructureTagPageVo.java:11-42](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/StructureTagPageVo.java#L11-L42)

**章节来源**
- [StructureTagPageQuery.java:18-37](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/StructureTagPageQuery.java#L18-L37)
- [StructureTagPageVo.java:11-42](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/StructureTagPageVo.java#L11-L42)

### 组件四：远程标签服务接口（RemoteLabelService）
- 接口清单
  - 获取标签：POST /get_label
  - 标准化：POST /Standard
  - 批量标注：POST /marking
  - 算法审核：POST /algo_examine
- 请求与响应
  - 请求体：JSON对象或JSON对象列表（如批量标注）。
  - 响应体：JSON对象，具体字段由下游服务定义。

```mermaid
sequenceDiagram
participant API as "系统API"
participant Remote as "RemoteLabelService"
participant Phoenix as "phoenix服务"
API->>Remote : "getLabel(labelEntity)"
Remote->>Phoenix : "POST /get_label"
Phoenix-->>Remote : "JSON结果"
Remote-->>API : "返回结果"
API->>Remote : "Standard(labelEntity)"
Remote->>Phoenix : "POST /Standard"
Phoenix-->>Remote : "JSON结果"
Remote-->>API : "返回结果"
API->>Remote : "marking(labelEntities)"
Remote->>Phoenix : "POST /marking"
Phoenix-->>Remote : "JSON结果"
Remote-->>API : "返回结果"
API->>Remote : "algoExamine(labelEntity)"
Remote->>Phoenix : "POST /algo_examine"
Phoenix-->>Remote : "JSON结果"
Remote-->>API : "返回结果"
```

**图表来源**
- [RemoteLabelService.java:16-31](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteLabelService.java#L16-L31)

**章节来源**
- [RemoteLabelService.java:16-31](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteLabelService.java#L16-L31)

## 依赖分析
- 组件耦合
  - 系统API模块通过Feign接口依赖外部“phoenix”服务，标签实体与查询对象作为请求/响应载体。
  - 脏器标签与结构标签的查询参数/返回对象相互独立，分别服务于不同的业务维度。
- 外部依赖
  - 远程服务地址通过配置注入（${forward.phyonUrl}），需确保网关或环境变量正确配置。
- 潜在风险
  - 远程服务不可用时，调用方需具备降级与重试策略；请求体为JSON对象，需保证字段命名与类型一致。

```mermaid
graph TB
API["系统API模块"] --> FEIGN["RemoteLabelService"]
FEIGN --> PHOENIX["phoenix服务"]
API --> MODELS["标签实体/查询对象"]
```

**图表来源**
- [RemoteLabelService.java:16-31](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteLabelService.java#L16-L31)

**章节来源**
- [RemoteLabelService.java:16-31](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteLabelService.java#L16-L31)

## 性能考虑
- 远程调用
  - 批量标注接口（/marking）建议控制单次请求数量，避免过大JSON导致网络与解析压力。
- 查询优化
  - 分页查询参数支持时间范围与ID集合过滤，建议在后端实现索引与缓存以提升查询效率。
- 数据结构
  - 坐标点采用整数列表，建议在前端/后端统一归一化处理，减少冗余计算。

## 故障排查指南
- 常见问题
  - 远程服务不可达：检查配置项与网关路由，确认服务实例健康状态。
  - 请求体格式错误：核对JSON字段与类型，确保与LabelEntity及各查询对象一致。
  - 响应异常：查看远程服务日志，定位具体接口失败原因。
- 建议流程
  - 先验证标签实体字段完整性，再逐步调用获取标签、标准化、批量标注与算法审核接口。
  - 对于分页查询，优先缩小过滤条件，逐步定位性能瓶颈。

## 结论
标签服务API通过清晰的实体与查询对象定义，配合远程服务接口，实现了从标签获取、标准化到批量标注与算法审核的闭环。结合脏器标签与结构标签的查询能力，能够满足病理图片处理场景下的标签管理与展示需求。建议在生产环境中完善容错、限流与监控机制，确保高并发下的稳定性与一致性。

## 附录

### 接口调用示例（步骤说明）
- 获取标签
  - 步骤：构造标签实体，调用远程接口“/get_label”，传入JSON对象，接收JSON响应。
  - 参考路径：[RemoteLabelService.java:19](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteLabelService.java#L19)
- 标准化
  - 步骤：构造标签实体，调用远程接口“/Standard”，传入JSON对象，接收JSON响应。
  - 参考路径：[RemoteLabelService.java:22](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteLabelService.java#L22)
- 批量标注
  - 步骤：准备多个标签实体的JSON对象列表，调用远程接口“/marking”，传入列表，接收JSON响应。
  - 参考路径：[RemoteLabelService.java:25](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteLabelService.java#L25)
- 算法审核
  - 步骤：构造标签实体，调用远程接口“/algo_examine”，传入JSON对象，接收JSON响应。
  - 参考路径：[RemoteLabelService.java:28](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteLabelService.java#L28)

### 数据结构说明（摘要）
- 标签实体（LabelEntity）
  - 字段：source_image_path、point、status、tier、start_location、end_location、user、imageId。
  - 参考路径：[LabelEntity.java:14-41](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/LabelEntity.java#L14-L41)
- 脏器标签查询（OrganTagQuery / OrganTagQueryVo）
  - 参数：organTagIds。
  - 返回：organTagId、speciesId、organName、organEn、organTagCode、abbreviation、organizationId、rgb、chromaticValue、createTime/updateTime/createBy/updateBy、delFlag、algorithmSupportStatus。
  - 参考路径：
    - [OrganTagQuery.java:15-21](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/OrganTagQuery.java#L15-L21)
    - [OrganTagQueryVo.java:12-89](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/OrganTagQueryVo.java#L12-L89)
- 结构标签分页查询（StructureTagPageQuery / StructureTagPageVo）
  - 参数：structureTagSetId、structureTagName、structureId、structureName、createTimeParams、organizationId、structureTagIds。
  - 返回：organCode、name/nameEn、structureTagName、color/rgb/hex、structureId、orderNumber、userName、createTime、structureTagId。
  - 参考路径：
    - [StructureTagPageQuery.java:18-37](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/StructureTagPageQuery.java#L18-L37)
    - [StructureTagPageVo.java:11-42](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/biz/StructureTagPageVo.java#L11-L42)