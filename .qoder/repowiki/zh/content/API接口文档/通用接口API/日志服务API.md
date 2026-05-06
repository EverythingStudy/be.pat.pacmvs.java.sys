# 日志服务API

<cite>
**本文引用的文件**
- [SysOperLogDoc.java](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\document\SysOperLogDoc.java)
- [SysLoginInfoDoc.java](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\document\SysLoginInfoDoc.java)
- [EsConsts.java](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\document\EsConsts.java)
- [OperLogESRepository.java](file://staitech-common\staitech-common-log\src\main\java\cn\staitech\common\log\elasticsearchRepositories\OperLogESRepository.java)
- [LoginInfoLogESRepository.java](file://staitech-auth\src\main\java\cn\staitech\auth\elasticsearchRepositories\LoginInfoLogESRepository.java)
- [SysOperlogController.java](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\SysOperlogController.java)
- [SysLogininforController.java](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\SysLogininforController.java)
- [ILogService.java](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\service\ILogService.java)
- [LogServiceImpl.java](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\service\impl\LogServiceImpl.java)
- [AsyncLogService.java](file://staitech-common\staitech-common-log\src\main\java\cn\staitech\common\log\service\AsyncLogService.java)
- [RemoteLogService.java](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteLogService.java)
- [RemoteLogFallbackFactory.java](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\factory\RemoteLogFallbackFactory.java)
- [ElasticRestClientConfig.java（认证模块）](file://staitech-auth\src\main\java\cn\staitech\auth\config\ElasticRestClientConfig.java)
- [ElasticRestClientConfig.java（作业模块）](file://staitech-modules\staitech-job\src\main\java\cn\staitech\job\config\ElasticRestClientConfig.java)
- [SysOperLog.java](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\SysOperLog.java)
- [SysLogininfor.java](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\SysLogininfor.java)
- [ISysOperLogService.java](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\service\ISysOperLogService.java)
- [ISysLogininforService.java](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\service\ISysLogininforService.java)
- [LogFieldConvertConstants.java](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\utils\LogFieldConvertConstants.java)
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
本文件面向日志服务API，覆盖操作日志、登录日志与异常日志等日志相关接口的完整规范，包括日志记录、查询、导出等能力；解释日志系统与Elasticsearch的集成方式与存储策略；提供批量日志上传、日志查询过滤等高级功能的接口调用示例；并记录日志数据的结构化存储与性能优化方案。

## 项目结构
日志服务由“API定义”“控制器”“服务实现”“Elasticsearch集成”“异步日志发送”等模块协同组成，采用Feign进行跨服务调用，使用Spring Data Elasticsearch进行查询与分页，Elasticsearch索引通过注解在文档类中声明。

```mermaid
graph TB
subgraph "系统模块system"
C1["SysOperlogController<br/>操作日志控制器"]
C2["SysLogininforController<br/>登录日志控制器"]
S1["ILogService<br/>日志查询接口"]
S2["LogServiceImpl<br/>日志查询实现"]
ESRepo1["OperLogESRepository<br/>操作日志仓库"]
ESRepo2["LoginInfoLogESRepository<br/>登录日志仓库"]
end
subgraph "公共模块common/log"
A1["AsyncLogService<br/>异步日志发送"]
end
subgraph "API模块api-system"
F1["RemoteLogService<br/>远程日志服务接口"]
D1["SysOperLogDoc/SysLoginInfoDoc<br/>ES文档模型"]
E1["EsConsts<br/>ES索引常量"]
end
subgraph "认证模块auth"
EC1["ElasticRestClientConfig<br/>ES客户端配置"]
end
C1 --> S1
C2 --> S1
S1 --> S2
S2 --> ESRepo1
S2 --> ESRepo2
A1 --> F1
F1 --> C1
F1 --> C2
EC1 --> ESRepo1
EC1 --> ESRepo2
D1 --> ESRepo1
D1 --> ESRepo2
E1 --> D1
```

图表来源
- [SysOperlogController.java:30-78](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\SysOperlogController.java#L30-L78)
- [SysLogininforController.java:34-90](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\SysLogininforController.java#L34-L90)
- [ILogService.java:11-21](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\service\ILogService.java#L11-L21)
- [LogServiceImpl.java:40-237](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\service\impl\LogServiceImpl.java#L40-L237)
- [OperLogESRepository.java:1-8](file://staitech-common\staitech-common-log\src\main\java\cn\staitech\common\log\elasticsearchRepositories\OperLogESRepository.java#L1-L8)
- [LoginInfoLogESRepository.java:1-9](file://staitech-auth\src\main\java\cn\staitech\auth\elasticsearchRepositories\LoginInfoLogESRepository.java#L1-L9)
- [AsyncLogService.java:15-30](file://staitech-common\staitech-common-log\src\main\java\cn\staitech\common\log\service\AsyncLogService.java#L15-L30)
- [RemoteLogService.java:19-41](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteLogService.java#L19-L41)
- [SysOperLogDoc.java:17-177](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\document\SysOperLogDoc.java#L17-L177)
- [SysLoginInfoDoc.java:21-76](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\document\SysLoginInfoDoc.java#L21-L76)
- [EsConsts.java:4-25](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\document\EsConsts.java#L4-L25)
- [ElasticRestClientConfig.java（认证模块）:15-54](file://staitech-auth\src\main\java\cn\staitech\auth\config\ElasticRestClientConfig.java#L15-L54)

章节来源
- [SysOperlogController.java:30-78](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\SysOperlogController.java#L30-L78)
- [SysLogininforController.java:34-90](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\SysLogininforController.java#L34-L90)
- [LogServiceImpl.java:40-237](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\service\impl\LogServiceImpl.java#L40-L237)

## 核心组件
- 文档模型与索引
  - 操作日志文档：SysOperLogDoc，映射索引“operlog”，字段覆盖模块、业务类型、请求方法、操作人、IP、状态、时间等。
  - 登录日志文档：SysLoginInfoDoc，映射索引“loginlog”，字段覆盖用户名、状态、IP、消息、浏览器、访问时间等。
  - 索引常量：EsConsts统一维护索引名与默认类型名。
- 仓储接口
  - OperLogESRepository、LoginInfoLogESRepository分别基于Spring Data Elasticsearch对两类文档进行CRUD。
- 控制器
  - SysOperlogController：提供操作日志分页查询、导出、删除、清空、新增等接口。
  - SysLogininforController：提供登录日志分页查询、导出、删除、清空、新增等接口。
- 查询服务
  - ILogService定义查询契约；LogServiceImpl实现基于Elasticsearch的分页查询、权限控制、时间范围过滤、通配匹配等。
- 异步日志发送
  - AsyncLogService通过Feign远程调用RemoteLogService，异步保存日志，避免阻塞主流程。
- 远程日志服务
  - RemoteLogService定义保存操作日志与登录日志的远程接口，并通过降级工厂RemoteLogFallbackFactory保证容错。

章节来源
- [SysOperLogDoc.java:17-177](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\document\SysOperLogDoc.java#L17-L177)
- [SysLoginInfoDoc.java:21-76](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\document\SysLoginInfoDoc.java#L21-L76)
- [EsConsts.java:4-25](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\document\EsConsts.java#L4-L25)
- [OperLogESRepository.java:1-8](file://staitech-common\staitech-common-log\src\main\java\cn\staitech\common\log\elasticsearchRepositories\OperLogESRepository.java#L1-L8)
- [LoginInfoLogESRepository.java:1-9](file://staitech-auth\src\main\java\cn\staitech\auth\elasticsearchRepositories\LoginInfoLogESRepository.java#L1-L9)
- [SysOperlogController.java:30-78](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\SysOperlogController.java#L30-L78)
- [SysLogininforController.java:34-90](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\SysLogininforController.java#L34-L90)
- [ILogService.java:11-21](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\service\ILogService.java#L11-L21)
- [LogServiceImpl.java:40-237](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\service\impl\LogServiceImpl.java#L40-L237)
- [AsyncLogService.java:15-30](file://staitech-common\staitech-common-log\src\main\java\cn\staitech\common\log\service\AsyncLogService.java#L15-L30)
- [RemoteLogService.java:19-41](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteLogService.java#L19-L41)

## 架构总览
日志服务整体采用“控制器—服务—Elasticsearch”的分层设计，结合异步发送与Feign远程调用，确保高吞吐与低耦合。

```mermaid
sequenceDiagram
participant Caller as "调用方"
participant Ctrl as "SysOperlogController"
participant Svc as "ILogService/LogServiceImpl"
participant Repo as "Elasticsearch"
participant Remote as "RemoteLogService"
Caller->>Ctrl : POST /operlog新增
Ctrl->>Svc : insertOperlog(...)
Note right of Svc : 写入数据库或本地缓存
Ctrl-->>Caller : AjaxResult
Caller->>Ctrl : POST /operlog/queryOperLogByPage/es/v01
Ctrl->>Svc : queryOperLogByPage(params)
Svc->>Repo : 构建查询DSL并执行
Repo-->>Svc : 分页结果
Svc-->>Ctrl : TableDataInfo
Ctrl-->>Caller : 分页响应
Caller->>Ctrl : POST /operlog/export
Ctrl->>Svc : queryOperLog(params)
Svc->>Repo : 查询ES
Repo-->>Svc : 列表
Svc-->>Ctrl : 列表
Ctrl-->>Caller : Excel导出
Caller->>Ctrl : 异步保存内部
Ctrl->>Remote : saveLog(...)
Remote-->>Ctrl : R<Boolean>
```

图表来源
- [SysOperlogController.java:40-76](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\SysOperlogController.java#L40-L76)
- [ILogService.java:11-21](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\service\ILogService.java#L11-L21)
- [LogServiceImpl.java:50-203](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\service\impl\LogServiceImpl.java#L50-L203)
- [RemoteLogService.java:29-30](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteLogService.java#L29-L30)

## 详细组件分析

### 数据模型与存储策略
- 操作日志文档（SysOperLogDoc）
  - 索引：operlog
  - 关键字段：业务类型、请求方法、请求方式、操作人、部门、URL、IP、请求/返回参数、项目ID/切片ID、状态、错误消息、操作时间、前后数据、访问时间、时间戳等。
  - 字段类型策略：文本用于全文检索（如标题、菜单），关键字用于精确匹配与聚合（如业务类型、状态、IP），长整型用于时间排序与范围查询。
- 登录日志文档（SysLoginInfoDoc）
  - 索引：loginlog
  - 关键字段：用户名、状态、IP、消息、浏览器、访问时间、时间戳。
  - 字段类型策略：文本用于描述性字段，关键字用于精确匹配与排序。
- 存储策略
  - 使用Spring Data Elasticsearch注解声明索引与字段映射，便于自动创建与字段类型控制。
  - 通过Elasticsearch模板构建查询DSL，支持通配匹配、短语匹配、范围查询与多字段匹配。

章节来源
- [SysOperLogDoc.java:17-177](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\document\SysOperLogDoc.java#L17-L177)
- [SysLoginInfoDoc.java:21-76](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\document\SysLoginInfoDoc.java#L21-L76)
- [EsConsts.java:4-25](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\document\EsConsts.java#L4-L25)

### 查询与分页逻辑
- 权限控制
  - 登录日志查询：非管理员仅能查询自己的记录；管理员可查询全部。
  - 操作日志查询：非管理员仅能查询自己的记录；管理员可查询全部。
- 时间范围过滤
  - 基于“time”字段的范围查询，支持起止日期转换与毫秒级边界处理。
- 多字段匹配
  - 操作日志：标题、菜单/子菜单、操作人、IP、业务类型、状态等。
  - 登录日志：用户名、IP、状态等。
- 分页与排序
  - 默认按ID倒序；开启总命中数跟踪以支持大数据集分页。

```mermaid
flowchart TD
Start(["进入查询"]) --> Parse["解析分页参数"]
Parse --> Build["构建布尔查询"]
Build --> Filter1{"是否设置用户名/操作人?"}
Filter1 --> |是| AddTerm1["添加通配/短语匹配"]
Filter1 --> |否| TimeCheck["检查时间范围"]
AddTerm1 --> TimeCheck
TimeCheck --> Range{"是否存在起止时间?"}
Range --> |是| AddRange["添加time范围查询"]
Range --> |否| SortSet["设置排序规则"]
AddRange --> SortSet
SortSet --> Page{"是否分页?"}
Page --> |是| Track["开启总命中数跟踪"]
Page --> |否| Exec["执行查询"]
Track --> Pageable["设置分页参数"]
Pageable --> Exec
Exec --> End(["返回结果"])
```

图表来源
- [LogServiceImpl.java:90-203](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\service\impl\LogServiceImpl.java#L90-L203)

章节来源
- [LogServiceImpl.java:50-237](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\service\impl\LogServiceImpl.java#L50-L237)

### 异步日志发送与远程调用
- 异步发送
  - AsyncLogService通过@Async异步调用RemoteLogService.saveLog/saveLogininfor，避免阻塞主流程。
- 远程调用
  - RemoteLogService基于Feign，声明保存接口并使用降级工厂RemoteLogFallbackFactory，保证服务不可用时的稳定性。

```mermaid
sequenceDiagram
participant Biz as "业务模块"
participant Async as "AsyncLogService"
participant Feign as "RemoteLogService"
participant Ctrl as "SysOperlogController/SysLogininforController"
Biz->>Async : saveSysLog(operLog)
Async->>Feign : saveLog(operLog, INNER)
Feign-->>Async : R<Boolean>
note over Async : 异步执行，不阻塞业务线程
Biz->>Ctrl : POST /operlog新增
Ctrl-->>Biz : AjaxResult
```

图表来源
- [AsyncLogService.java:15-30](file://staitech-common\staitech-common-log\src\main\java\cn\staitech\common\log\service\AsyncLogService.java#L15-L30)
- [RemoteLogService.java:29-30](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteLogService.java#L29-L30)
- [SysOperlogController.java:72-76](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\SysOperlogController.java#L72-L76)
- [SysLogininforController.java:82-88](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\SysLogininforController.java#L82-L88)

章节来源
- [AsyncLogService.java:15-30](file://staitech-common\staitech-common-log\src\main\java\cn\staitech\common\log\service\AsyncLogService.java#L15-L30)
- [RemoteLogService.java:19-41](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteLogService.java#L19-L41)
- [RemoteLogFallbackFactory.java:17-42](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\factory\RemoteLogFallbackFactory.java#L17-L42)

### 控制器接口与权限
- 操作日志
  - 分页查询：POST /operlog/queryOperLogByPage/es/v01
  - 导出：POST /operlog/export
  - 删除：DELETE /operlog/{operIds}
  - 清空：DELETE /operlog/clean
  - 新增：POST /operlog（内部异步保存）
- 登录日志
  - 分页查询：POST /logininfor/queryLoginLogByPage/es/v01
  - 导出：POST /logininfor/export
  - 删除：DELETE /logininfor/{infoIds}
  - 清空：DELETE /logininfor/clean
  - 新增：POST /logininfor（内部异步保存）

章节来源
- [SysOperlogController.java:40-76](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\SysOperlogController.java#L40-L76)
- [SysLogininforController.java:47-88](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\SysLogininforController.java#L47-L88)

## 依赖分析
- 组件耦合
  - 控制器依赖服务接口；服务实现依赖Elasticsearch模板与仓库接口；异步服务依赖远程日志接口。
- 外部依赖
  - Elasticsearch客户端通过配置类初始化；索引常量集中管理；文档模型与仓库接口解耦。
- 可能的循环依赖
  - 当前结构清晰，控制器—服务—仓库—ES之间单向依赖，未见循环。

```mermaid
graph LR
CtrlO["SysOperlogController"] --> SvcI["ILogService"]
CtrlL["SysLogininforController"] --> SvcI
SvcI --> SvcImpl["LogServiceImpl"]
SvcImpl --> ESRepo1["OperLogESRepository"]
SvcImpl --> ESRepo2["LoginInfoLogESRepository"]
Async["AsyncLogService"] --> Remote["RemoteLogService"]
Remote --> CtrlO
Remote --> CtrlL
DocO["SysOperLogDoc"] --> ESRepo1
DocL["SysLoginInfoDoc"] --> ESRepo2
Const["EsConsts"] --> DocO
Const --> DocL
```

图表来源
- [SysOperlogController.java:34-38](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\SysOperlogController.java#L34-L38)
- [SysLogininforController.java:39-42](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\SysLogininforController.java#L39-L42)
- [ILogService.java:11-21](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\service\ILogService.java#L11-L21)
- [LogServiceImpl.java:47-48](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\service\impl\LogServiceImpl.java#L47-L48)
- [OperLogESRepository.java:6](file://staitech-common\staitech-common-log\src\main\java\cn\staitech\common\log\elasticsearchRepositories\OperLogESRepository.java#L6)
- [LoginInfoLogESRepository.java:6](file://staitech-auth\src\main\java\cn\staitech\auth\elasticsearchRepositories\LoginInfoLogESRepository.java#L6)
- [AsyncLogService.java:18-19](file://staitech-common\staitech-common-log\src\main\java\cn\staitech\common\log\service\AsyncLogService.java#L18-L19)
- [RemoteLogService.java:29-40](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteLogService.java#L29-L40)
- [SysOperLogDoc.java:17](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\document\SysOperLogDoc.java#L17)
- [SysLoginInfoDoc.java:21](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\document\SysLoginInfoDoc.java#L21)
- [EsConsts.java:14-19](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\document\EsConsts.java#L14-L19)

章节来源
- [SysOperlogController.java:34-38](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\SysOperlogController.java#L34-L38)
- [SysLogininforController.java:39-42](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\SysLogininforController.java#L39-L42)
- [LogServiceImpl.java:47-48](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\service\impl\LogServiceImpl.java#L47-L48)
- [AsyncLogService.java:18-19](file://staitech-common\staitech-common-log\src\main\java\cn\staitech\common\log\service\AsyncLogService.java#L18-L19)
- [RemoteLogService.java:29-40](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteLogService.java#L29-L40)

## 性能考虑
- 查询性能
  - 对高频过滤字段（如状态、业务类型、IP）使用关键字类型，提升匹配效率。
  - 使用通配匹配时尽量缩小范围，避免前缀通配导致的全表扫描。
  - 合理设置分页大小与总命中数跟踪，避免超大分页带来的内存压力。
- 写入性能
  - 异步写入RemoteLogService，降低业务线程阻塞风险。
  - 批量写入建议在上游聚合后再调用保存接口。
- ES客户端
  - 合理配置连接池大小与保活策略，避免高并发下的连接瓶颈。
- 字段映射
  - 将时间字段映射为长整型，便于范围查询与排序。
  - 文本字段按需启用分词，避免不必要的全文索引开销。

## 故障排查指南
- 远程调用失败
  - 检查RemoteLogService的降级实现，确认异常日志输出与返回值处理。
- 查询无结果或分页异常
  - 核对权限参数（管理员/普通用户）与分页参数（pageNum/pageSize）。
  - 确认时间范围参数格式与边界值。
- ES连接问题
  - 检查ElasticRestClientConfig中的节点URI、连接池配置与保活策略。
- 字段类型不匹配
  - 确认文档模型字段类型与实际查询DSL一致（关键字/文本/范围）。

章节来源
- [RemoteLogFallbackFactory.java:17-42](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\factory\RemoteLogFallbackFactory.java#L17-L42)
- [LogServiceImpl.java:50-237](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\service\impl\LogServiceImpl.java#L50-L237)
- [ElasticRestClientConfig.java（认证模块）:15-54](file://staitech-auth\src\main\java\cn\staitech\auth\config\ElasticRestClientConfig.java#L15-L54)

## 结论
本日志服务API通过清晰的分层设计与Elasticsearch集成，提供了稳定、可扩展的日志记录、查询与导出能力。异步发送与远程调用机制降低了耦合度与延迟风险；权限控制与时间范围过滤提升了查询安全性与准确性。建议在生产环境中持续关注ES集群健康、字段映射合理性与查询DSL优化，以保障高并发场景下的稳定性与性能。

## 附录：接口规范与调用示例

### 接口清单
- 操作日志
  - 分页查询（ES）：POST /operlog/queryOperLogByPage/es/v01
  - 导出Excel：POST /operlog/export
  - 删除：DELETE /operlog/{operIds}
  - 清空：DELETE /operlog/clean
  - 新增（内部异步）：POST /operlog
- 登录日志
  - 分页查询（ES）：POST /logininfor/queryLoginLogByPage/es/v01
  - 导出Excel：POST /logininfor/export
  - 删除：DELETE /logininfor/{infoIds}
  - 清空：DELETE /logininfor/clean
  - 新增（内部异步）：POST /logininfor

### 请求与响应要点
- 分页请求体
  - 包含pageNum、pageSize、过滤条件（如用户名、IP、状态、业务类型、时间范围等）。
- 过滤条件
  - 操作日志：title、menu/subMenu、operName、operIp、businessType、status、accessTime（包含beginTime、endTime）。
  - 登录日志：userName、ipaddr、status、accessTime（包含beginTime、endTime）。
- 响应
  - 分页查询返回TableDataInfo，包含code、rows、total、msg。
  - 导出接口直接输出Excel文件流。

### 调用示例（路径参考）
- 批量日志上传（异步）
  - 路径：[AsyncLogService.java:24-28](file://staitech-common\staitech-common-log\src\main\java\cn\staitech\common\log\service\AsyncLogService.java#L24-L28)
  - 说明：通过Feign调用RemoteLogService.saveLog，传入操作日志实体与内部来源标识。
- 操作日志分页查询
  - 路径：[SysOperlogController.java:41-44](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\SysOperlogController.java#L41-L44)
  - 路径：[ILogService.java:17-18](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\service\ILogService.java#L17-L18)
  - 路径：[LogServiceImpl.java:125-143](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\service\impl\LogServiceImpl.java#L125-L143)
- 登录日志导出
  - 路径：[SysLogininforController.java:57-62](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\SysLogininforController.java#L57-L62)
  - 路径：[ILogService.java:13-15](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\service\ILogService.java#L13-L15)
  - 路径：[LogServiceImpl.java:78-88](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\service\impl\LogServiceImpl.java#L78-L88)
- 权限与角色
  - 路径：[LogServiceImpl.java:61-72](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\service\impl\LogServiceImpl.java#L61-L72)
  - 路径：[LogServiceImpl.java:129-139](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\service\impl\LogServiceImpl.java#L129-L139)

### 数据模型字段参考
- 操作日志文档字段
  - 路径：[SysOperLogDoc.java:26-176](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\document\SysOperLogDoc.java#L26-L176)
- 登录日志文档字段
  - 路径：[SysLoginInfoDoc.java:29-74](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\document\SysLoginInfoDoc.java#L29-L74)
- 字段转换常量（用于扩展字段映射）
  - 路径：[LogFieldConvertConstants.java:9-56](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\utils\LogFieldConvertConstants.java#L9-L56)