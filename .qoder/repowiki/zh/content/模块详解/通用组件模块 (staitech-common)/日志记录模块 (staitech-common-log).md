# 日志记录模块 (staitech-common-log)

<cite>
**本文引用的文件**
- [Log.java](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/annotation/Log.java)
- [LogAspect.java](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/aspect/LogAspect.java)
- [BusinessType.java](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/enums/BusinessType.java)
- [OperatorType.java](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/enums/OperatorType.java)
- [BusinessStatus.java](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/enums/BusinessStatus.java)
- [AsyncLogService.java](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/service/AsyncLogService.java)
- [OperLogESRepository.java](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/elasticsearchRepositories/OperLogESRepository.java)
- [LogConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/LogConstants.java)
- [SysOperLog.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysOperLog.java)
- [SysOperLogDoc.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/document/SysOperLogDoc.java)
- [RemoteLogService.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteLogService.java)
- [spring.factories](file://staitech-common/staitech-common-log/src/main/resources/META-INF/spring.factories)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖分析](#依赖分析)
7. [性能考量](#性能考量)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介
本文件面向“日志记录模块（staitech-common-log）”，系统性阐述以下内容：
- @Log 注解的使用方法与参数配置：模块名、菜单层级、业务类型、操作人类别、请求/响应参数保存策略等。
- LogAspect 切面的实现原理：方法拦截、参数提取、结果记录、异常捕获与异步落库流程。
- 枚举体系：BusinessType（业务类型）、OperatorType（操作人类别）、BusinessStatus（操作状态）的定义与使用场景。
- 异步日志服务 AsyncLogService 的实现机制与性能优势。
- 操作日志 Elasticsearch 存储 OperLogESRepository 的查询与管理能力。
- 日志记录最佳实践：敏感信息脱敏、日志格式标准化、日志分级管理。
- 日志分析与监控实用技巧。

## 项目结构
该模块位于公共依赖工程中，采用“注解 + 切面 + 异步服务 + ES 存储”的分层设计，自动装配通过 spring.factories 完成。

```mermaid
graph TB
subgraph "日志模块"
A["@Log 注解"]
B["LogAspect 切面"]
C["AsyncLogService 异步服务"]
D["OperLogESRepository ES 仓库"]
E["枚举：BusinessType/OperatorType/BusinessStatus"]
end
subgraph "系统API"
F["SysOperLog 数据库实体"]
G["SysOperLogDoc ES 文档实体"]
H["RemoteLogService 远程日志服务"]
end
subgraph "基础设施"
I["spring.factories 自动装配"]
J["LogConstants 常量"]
end
A --> B
B --> C
C --> H
B --> D
D --> G
B --> F
E --> B
J --> B
I --> B
I --> C
```

图表来源
- [spring.factories:1-4](file://staitech-common/staitech-common-log/src/main/resources/META-INF/spring.factories#L1-L4)
- [Log.java:1-60](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/annotation/Log.java#L1-L60)
- [LogAspect.java:1-280](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/aspect/LogAspect.java#L1-L280)
- [AsyncLogService.java:1-30](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/service/AsyncLogService.java#L1-L30)
- [OperLogESRepository.java:1-8](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/elasticsearchRepositories/OperLogESRepository.java#L1-L8)
- [BusinessType.java:1-66](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/enums/BusinessType.java#L1-L66)
- [OperatorType.java:1-25](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/enums/OperatorType.java#L1-L25)
- [BusinessStatus.java:1-21](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/enums/BusinessStatus.java#L1-L21)
- [SysOperLog.java:1-298](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysOperLog.java#L1-L298)
- [SysOperLogDoc.java:1-177](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/document/SysOperLogDoc.java#L1-L177)
- [RemoteLogService.java:1-42](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteLogService.java#L1-L42)
- [LogConstants.java:1-20](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/LogConstants.java#L1-L20)

章节来源
- [spring.factories:1-4](file://staitech-common/staitech-common-log/src/main/resources/META-INF/spring.factories#L1-L4)

## 核心组件
- @Log 注解：在控制器或方法上声明，用于标记需要记录操作日志的入口，并配置模块、菜单层级、业务类型、操作人类别以及是否保存请求/响应参数。
- LogAspect 切面：基于注解拦截请求，采集上下文信息（IP、URL、方法、请求方式、登录用户），解析注解参数，提取请求参数，记录响应结果，最后异步写入数据库与 ES。
- AsyncLogService：通过 @Async 异步调用远程日志服务，避免阻塞主线程，提升吞吐。
- OperLogESRepository：基于 Spring Data Elasticsearch 的仓储接口，负责 ES 文档的持久化与检索。
- 枚举体系：BusinessType、OperatorType、BusinessStatus 提供统一的业务语义与状态表达。
- SysOperLog/SysOperLogDoc：数据库与 ES 的数据模型，承载日志字段与查询字段映射。

章节来源
- [Log.java:1-60](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/annotation/Log.java#L1-L60)
- [LogAspect.java:1-280](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/aspect/LogAspect.java#L1-L280)
- [AsyncLogService.java:1-30](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/service/AsyncLogService.java#L1-L30)
- [OperLogESRepository.java:1-8](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/elasticsearchRepositories/OperLogESRepository.java#L1-L8)
- [BusinessType.java:1-66](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/enums/BusinessType.java#L1-L66)
- [OperatorType.java:1-25](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/enums/OperatorType.java#L1-L25)
- [BusinessStatus.java:1-21](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/enums/BusinessStatus.java#L1-L21)
- [SysOperLog.java:1-298](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysOperLog.java#L1-L298)
- [SysOperLogDoc.java:1-177](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/document/SysOperLogDoc.java#L1-L177)
- [RemoteLogService.java:1-42](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteLogService.java#L1-L42)

## 架构总览
整体流程：控制器方法被 @Log 标记后，由 LogAspect 在请求完成后（正常返回或异常抛出）收集上下文与参数，构造 SysOperLog 并异步提交至远程日志服务，同时复制为 SysOperLogDoc 写入 ES。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Controller as "控制器方法"
participant Aspect as "LogAspect 切面"
participant Async as "AsyncLogService"
participant Remote as "RemoteLogService"
participant DB as "数据库"
participant ES as "Elasticsearch"
Client->>Controller : 发起HTTP请求
Controller->>Aspect : 进入被@Log标记的方法
Aspect->>Aspect : 解析@Log注解与请求上下文
Aspect->>Aspect : 提取请求参数/响应结果
Aspect->>Async : 异步保存日志(SysOperLog)
Async->>Remote : 调用远程日志服务
Remote->>DB : 写入数据库
Aspect->>ES : 写入ES文档(SysOperLogDoc)
ES-->>Client : 可检索的日志数据
DB-->>Client : 可审计的日志数据
```

图表来源
- [LogAspect.java:58-123](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/aspect/LogAspect.java#L58-L123)
- [AsyncLogService.java:24-28](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/service/AsyncLogService.java#L24-L28)
- [RemoteLogService.java:29-30](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteLogService.java#L29-L30)
- [OperLogESRepository.java:6-7](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/elasticsearchRepositories/OperLogESRepository.java#L6-L7)

## 详细组件分析

### @Log 注解与参数配置
- 标题与菜单层级：title（模块）、menu（一级菜单）、subMenu（二级菜单），用于标识日志归属与导航层级。
- 业务类型：businessType，默认 OTHER，支持新增、修改、删除、授权、导出、导入、强退、生成代码、查询、清空数据等。
- 操作人类别：operatorType，默认 MANAGE（后台用户），支持 OTHER、MOBILE。
- 请求/响应参数保存：isSaveRequestData 默认 true，isSaveResponseData 默认 true，控制是否记录请求体与响应体。
- 使用建议：
  - 对关键业务（新增/修改/删除）明确设置 businessType。
  - 对外部接口调用或移动端接口设置 operatorType 为 MOBILE。
  - 对涉及大对象或敏感字段的接口，谨慎开启 isSaveResponseData，必要时进行脱敏。

章节来源
- [Log.java:22-59](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/annotation/Log.java#L22-L59)

### LogAspect 切面实现原理
- 方法拦截：通过 @AfterReturning 与 @AfterThrowing 拦截带 @Log 注解的方法，分别处理正常返回与异常场景。
- 上下文采集：
  - IP、URL、请求方式、方法签名、登录用户信息（用户名、用户ID）。
  - 异常时记录错误消息与失败状态。
- 注解参数应用：将 @Log 的 businessType、title、operatorType 等映射到 SysOperLog。
- 请求参数提取：
  - 仅对 POST/PUT 请求提取参数。
  - 过滤掉 MultipartFile、HttpServletRequest、HttpServletResponse、BindingResult 等非业务对象。
  - 支持数组、集合、Map 中包含 MultipartFile 的场景识别。
- 响应结果记录：当 isSaveResponseData 为真且存在响应时，序列化响应并截断长度。
- 异步落库与 ES 写入：
  - 异步调用 AsyncLogService.saveSysLog，内部通过 Feign 调用 RemoteLogService 写库。
  - 将 SysOperLog 复制为 SysOperLogDoc，补充菜单信息、时间戳等字段，写入 ES。

```mermaid
flowchart TD
Start(["进入切面处理"]) --> BuildLog["构建 SysOperLog<br/>填充IP/URL/方法/请求方式/用户信息"]
BuildLog --> CheckErr{"是否存在异常?"}
CheckErr --> |是| SetFail["设置状态为失败<br/>记录错误消息"]
CheckErr --> |否| SetSuccess["设置状态为成功"]
SetFail --> ApplyAnno["应用@Log注解参数<br/>业务类型/标题/操作人类别"]
SetSuccess --> ApplyAnno
ApplyAnno --> SaveDB["异步保存数据库"]
SaveDB --> CopyES["复制为 SysOperLogDoc"]
CopyES --> WriteES["写入 Elasticsearch"]
WriteES --> End(["结束"])
```

图表来源
- [LogAspect.java:74-123](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/aspect/LogAspect.java#L74-L123)
- [LogAspect.java:132-148](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/aspect/LogAspect.java#L132-L148)
- [LogAspect.java:156-191](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/aspect/LogAspect.java#L156-L191)

章节来源
- [LogAspect.java:58-123](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/aspect/LogAspect.java#L58-L123)
- [LogAspect.java:132-191](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/aspect/LogAspect.java#L132-L191)

### BusinessType 业务类型枚举
- 定义覆盖：其它、新增、修改、删除、授权、导出、导入、强退、生成代码、查询、清空数据。
- 使用场景：
  - 对于 CRUD 场景，优先选择 INSERT/UPDATE/DELETE。
  - 导入导出场景使用 IMPORT/EXPORT。
  - 权限变更使用 GRANT。
  - 清理数据使用 CLEAN。
  - 其他自定义行为使用 OTHER。

章节来源
- [BusinessType.java:8-66](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/enums/BusinessType.java#L8-L66)

### OperatorType 操作人类别枚举
- 定义：其它、后台用户（MANAGE）、手机端用户（MOBILE）。
- 使用场景：区分后台管理端与移动端用户的操作来源，便于统计与审计。

章节来源
- [OperatorType.java:8-25](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/enums/OperatorType.java#L8-L25)

### BusinessStatus 操作状态枚举
- 定义：成功、失败。
- 使用场景：与异常捕获结合，自动标注日志状态，便于后续分析。

章节来源
- [BusinessStatus.java:9-21](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/enums/BusinessStatus.java#L9-L21)

### AsyncLogService 异步日志服务
- 实现机制：
  - 通过 @Async 注解启用异步执行。
  - 调用 RemoteLogService.saveLog，传递 SysOperLog 与内部来源标识。
- 性能优势：
  - 将 IO 操作与业务线程解耦，降低请求延迟。
  - 通过 Feign 远程调用，实现跨服务的日志聚合。

```mermaid
classDiagram
class AsyncLogService {
+saveSysLog(sysOperLog)
}
class RemoteLogService {
+saveLog(sysOperLog, source) R<Boolean>
}
AsyncLogService --> RemoteLogService : "异步调用"
```

图表来源
- [AsyncLogService.java:16-29](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/service/AsyncLogService.java#L16-L29)
- [RemoteLogService.java:20-30](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteLogService.java#L20-L30)

章节来源
- [AsyncLogService.java:16-29](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/service/AsyncLogService.java#L16-L29)
- [RemoteLogService.java:20-30](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteLogService.java#L20-L30)

### OperLogESRepository 操作日志 ES 仓储
- 角色：基于 Spring Data Elasticsearch 的仓储接口，负责 SysOperLogDoc 的存取。
- 能力：提供标准的保存与查询能力，配合 SysOperLogDoc 的字段映射，支撑日志检索与分析。

章节来源
- [OperLogESRepository.java:6-7](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/elasticsearchRepositories/OperLogESRepository.java#L6-L7)
- [SysOperLogDoc.java:17-177](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/document/SysOperLogDoc.java#L17-L177)

### 数据模型与字段映射
- SysOperLog（数据库实体）：承载日志的完整字段，含业务类型、操作人、IP、URL、请求/响应参数、状态与错误信息等。
- SysOperLogDoc（ES 文档）：面向检索优化的字段映射，包含菜单字段、文本型/关键字型字段组合，便于全文检索与聚合分析。

```mermaid
erDiagram
SYS_OPER_LOG {
bigint operId PK
string title
int businessType
string method
string requestMethod
int operatorType
string operName
bigint userId
string operUrl
string operIp
string operParam
string jsonResult
bigint projectId
bigint slideId
int status
string errorMsg
datetime operTime
}
SYS_OPER_LOG_DOC {
keyword id
keyword menu
keyword subMenu
keyword title
keyword businessType
keyword method
keyword requestMethod
keyword operatorType
keyword operName
keyword userId
keyword operUrl
keyword operIp
keyword operParam
keyword jsonResult
keyword projectId
keyword slideId
keyword status
keyword errorMsg
keyword operTime
keyword beforeUpdating
keyword afterUpdating
keyword accessTime
long time
}
```

图表来源
- [SysOperLog.java:15-298](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysOperLog.java#L15-L298)
- [SysOperLogDoc.java:22-177](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/document/SysOperLogDoc.java#L22-L177)

章节来源
- [SysOperLog.java:15-298](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysOperLog.java#L15-L298)
- [SysOperLogDoc.java:22-177](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/document/SysOperLogDoc.java#L22-L177)

## 依赖分析
- 组件耦合：
  - LogAspect 依赖 AsyncLogService、OperLogESRepository、SecurityUtils、ServletUtils、IpUtils、LogConstants 等。
  - AsyncLogService 依赖 RemoteLogService。
  - ES 仓储依赖 SysOperLogDoc。
- 自动装配：
  - spring.factories 将 LogAspect 与 AsyncLogService 自动注册为 Spring 组件，便于全局生效。

```mermaid
graph LR
LogAspect --> AsyncLogService
LogAspect --> OperLogESRepository
LogAspect --> SecurityUtils
LogAspect --> ServletUtils
LogAspect --> IpUtils
LogAspect --> LogConstants
AsyncLogService --> RemoteLogService
OperLogESRepository --> SysOperLogDoc
```

图表来源
- [spring.factories:1-4](file://staitech-common/staitech-common-log/src/main/resources/META-INF/spring.factories#L1-L4)
- [LogAspect.java:48-51](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/aspect/LogAspect.java#L48-L51)
- [AsyncLogService.java:18-19](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/service/AsyncLogService.java#L18-L19)
- [OperLogESRepository.java:6-7](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/elasticsearchRepositories/OperLogESRepository.java#L6-L7)

章节来源
- [spring.factories:1-4](file://staitech-common/staitech-common-log/src/main/resources/META-INF/spring.factories#L1-L4)
- [LogAspect.java:48-51](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/aspect/LogAspect.java#L48-L51)
- [AsyncLogService.java:18-19](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/service/AsyncLogService.java#L18-L19)

## 性能考量
- 异步写入：通过 @Async 与 Feign 远程调用，避免同步 IO 阻塞主线程，提高接口响应速度。
- 参数截断：请求/响应参数序列化后按最大长度截断，防止超长日志影响性能与存储成本。
- 过滤对象：自动过滤上传文件、请求/响应对象与绑定结果，减少无关数据写入。
- ES 字段类型：根据检索需求选择 Text/Keyword/Long 等字段类型，兼顾查询性能与存储效率。
- 建议：
  - 对高频接口谨慎开启 isSaveResponseData。
  - 对大字段（如附件）避免记录完整内容，仅记录标识或摘要。
  - 合理设置日志保留周期与索引滚动策略。

## 故障排查指南
- 切面未生效：
  - 检查是否正确引入 spring.factories 自动装配。
  - 确认目标方法被 @Log 标注且处于可被 AOP 拦截的作用域内。
- 日志未入库：
  - 检查 AsyncLogService 是否成功调用 RemoteLogService。
  - 关注远程服务返回值与网络连通性。
- ES 写入失败：
  - 检查 OperLogESRepository 的索引映射与字段类型。
  - 确认 SysOperLogDoc 的字段与注解一致。
- 参数缺失或异常：
  - 检查 isSaveRequestData 与请求方法（POST/PUT）是否匹配。
  - 确认未被过滤的对象类型（MultipartFile、HttpServletRequest 等）。
- 异常信息不全：
  - 确认异常捕获分支已触发（@AfterThrowing）。
  - 检查错误消息截断长度与字符集。

章节来源
- [spring.factories:1-4](file://staitech-common/staitech-common-log/src/main/resources/META-INF/spring.factories#L1-L4)
- [LogAspect.java:58-72](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/aspect/LogAspect.java#L58-L72)
- [AsyncLogService.java:24-28](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/service/AsyncLogService.java#L24-L28)
- [OperLogESRepository.java:6-7](file://staitech-common/staitech-common-log/src/main/java/cn/staitech/common/log/elasticsearchRepositories/OperLogESRepository.java#L6-L7)

## 结论
日志记录模块以注解驱动为核心，通过切面统一采集上下文与参数，结合异步写库与 ES 存储，实现了高可用、可扩展、易检索的操作日志体系。配合完善的枚举与数据模型，能够满足多场景下的审计与分析需求。建议在实际使用中遵循参数保存策略、字段类型设计与异步写入原则，持续优化日志质量与性能。

## 附录
- 最佳实践清单
  - 敏感信息脱敏：对密码、手机号、身份证等字段在记录前进行脱敏处理。
  - 日志格式标准化：统一字段命名、时间格式与时区，便于跨系统集成。
  - 日志分级管理：按业务重要性与风险等级设置不同级别，合理分配存储与查询资源。
  - 监控与告警：对日志写入失败率、ES 延迟、远程调用耗时建立监控指标。
  - 审计合规：确保日志保留期限符合法规要求，支持快速检索与导出。