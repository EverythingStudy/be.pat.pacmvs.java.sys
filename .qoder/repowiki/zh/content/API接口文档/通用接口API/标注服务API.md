# 标注服务API

<cite>
**本文引用的文件**
- [RemoteAnnotationService.java](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteAnnotationService.java)
- [RemoteAnnotationFallbackFactory.java](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\factory\RemoteAnnotationFallbackFactory.java)
- [RemoteLabelService.java](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteLabelService.java)
- [ForwardController.java](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\ForwardController.java)
- [LabelEntity.java](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\LabelEntity.java)
- [CheckUserOperation.java](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\biz\CheckUserOperation.java)
- [ImageLoadBalancer.java](file://staitech-gateway\src\main\java\cn\staitech\gateway\loadbalancer\ImageLoadBalancer.java)
- [ExampleServiceProperties.java](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\config\ExampleServiceProperties.java)
- [OperationTypeEnum.java](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\enums\OperationTypeEnum.java)
- [SubImage.java](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\domain\SubImage.java)
- [spring.factories](file://staitech-api\staitech-api-system\src\main\resources\META-INF\spring.factories)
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
本文件面向标注服务API，聚焦于图像标注、标注数据管理与标注状态跟踪等能力的接口规范与实现说明。标注服务在本系统中承担以下职责：
- 提供标注数据的查询统计与清理能力（按切片计数、批量清理）
- 对标注标签使用状态进行校验
- 对用户在特定切片上的标注操作进行权限/存在性校验
- 通过网关与远程标注引擎（如“phyon”）对接，实现点标注、标准化、批量标注、算法评审等高级能力
- 支持智能标注与智能评审的负载均衡分流

本文件同时给出标注数据结构、接口调用示例路径、版本与并发控制策略建议，帮助开发者快速集成与扩展。

## 项目结构
标注相关能力主要分布在以下模块与文件：
- 接口定义与降级工厂：RemoteAnnotationService、RemoteAnnotationFallbackFactory
- 远程标注引擎对接：RemoteLabelService、ForwardController
- 数据模型：LabelEntity、CheckUserOperation
- 网关负载均衡：ImageLoadBalancer
- 配置与自动装配：ExampleServiceProperties、spring.factories
- 业务枚举：OperationTypeEnum
- 关联实体：SubImage

```mermaid
graph TB
subgraph "系统API层"
RAS["RemoteAnnotationService<br/>标注服务接口"]
RAF["RemoteAnnotationFallbackFactory<br/>标注服务降级工厂"]
RLS["RemoteLabelService<br/>标注引擎接口"]
LBL["LabelEntity<br/>标注数据模型"]
CUS["CheckUserOperation<br/>用户操作校验模型"]
end
subgraph "系统模块"
FC["ForwardController<br/>标注请求转发控制器"]
OPE["OperationTypeEnum<br/>操作类型枚举"]
SI["SubImage<br/>切片与标注关联实体"]
end
subgraph "网关"
ILB["ImageLoadBalancer<br/>智能标注/评审负载均衡"]
end
subgraph "配置"
ESP["ExampleServiceProperties<br/>远端引擎URL配置"]
SF["spring.factories<br/>自动装配降级工厂"]
end
FC --> RLS
RLS --> ESP
RAS --> RAF
FC --> LBL
RAS --> CUS
FC --> OPE
FC --> SI
ILB --> RAS
ILB --> RLS
SF --> RAF
```

图表来源
- [RemoteAnnotationService.java:18-31](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteAnnotationService.java#L18-L31)
- [RemoteAnnotationFallbackFactory.java:19-54](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\factory\RemoteAnnotationFallbackFactory.java#L19-L54)
- [RemoteLabelService.java:16-31](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteLabelService.java#L16-L31)
- [ForwardController.java:25-45](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\ForwardController.java#L25-L45)
- [LabelEntity.java:14-41](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\LabelEntity.java#L14-L41)
- [CheckUserOperation.java:14-18](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\biz\CheckUserOperation.java#L14-L18)
- [ImageLoadBalancer.java:65-111](file://staitech-gateway\src\main\java\cn\staitech\gateway\loadbalancer\ImageLoadBalancer.java#L65-L111)
- [ExampleServiceProperties.java:8-19](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\config\ExampleServiceProperties.java#L8-L19)
- [spring.factories:1-7](file://staitech-api\staitech-api-system\src\main\resources\META-INF\spring.factories#L1-L7)

章节来源
- [RemoteAnnotationService.java:1-31](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteAnnotationService.java#L1-L31)
- [RemoteAnnotationFallbackFactory.java:1-54](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\factory\RemoteAnnotationFallbackFactory.java#L1-L54)
- [RemoteLabelService.java:1-32](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteLabelService.java#L1-L32)
- [ForwardController.java:1-45](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\ForwardController.java#L1-L45)
- [LabelEntity.java:1-42](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\LabelEntity.java#L1-L42)
- [CheckUserOperation.java:1-19](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\biz\CheckUserOperation.java#L1-L19)
- [ImageLoadBalancer.java:1-111](file://staitech-gateway\src\main\java\cn\staitech\gateway\loadbalancer\ImageLoadBalancer.java#L1-L111)
- [ExampleServiceProperties.java:1-19](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\config\ExampleServiceProperties.java#L1-L19)
- [spring.factories:1-7](file://staitech-api\staitech-api-system\src\main\resources\META-INF\spring.factories#L1-L7)

## 核心组件
- RemoteAnnotationService：标注服务对外接口，提供标签使用状态校验、用户操作校验、按切片/多切片计数、按切片批量删除等能力。
- RemoteAnnotationFallbackFactory：标注服务降级实现，当远程调用失败时返回统一错误包装。
- RemoteLabelService：对接标注引擎（如“phyon”），提供点标注、标准化、批量标注、算法评审等接口。
- ForwardController：系统侧的标注请求转发入口，负责注入当前登录用户并调用远程标注引擎。
- LabelEntity：标注数据模型，包含点坐标、层级、状态、用户、图像ID等字段。
- CheckUserOperation：用户在指定切片上进行标注操作的校验模型。
- ImageLoadBalancer：网关层的负载均衡策略，支持智能标注与智能评审的节点隔离与分流。
- ExampleServiceProperties：远端标注引擎URL配置项。
- OperationTypeEnum：系统操作类型枚举，包含“新增标注”、“修改标注”、“删除标注”等枚举项。
- SubImage：切片实体，包含与标注的关联字段（specialAnnotationId、specialImageId等）。

章节来源
- [RemoteAnnotationService.java:18-31](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteAnnotationService.java#L18-L31)
- [RemoteAnnotationFallbackFactory.java:19-54](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\factory\RemoteAnnotationFallbackFactory.java#L19-L54)
- [RemoteLabelService.java:16-31](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteLabelService.java#L16-L31)
- [ForwardController.java:25-45](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\ForwardController.java#L25-L45)
- [LabelEntity.java:14-41](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\LabelEntity.java#L14-L41)
- [CheckUserOperation.java:14-18](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\biz\CheckUserOperation.java#L14-L18)
- [ImageLoadBalancer.java:65-111](file://staitech-gateway\src\main\java\cn\staitech\gateway\loadbalancer\ImageLoadBalancer.java#L65-L111)
- [ExampleServiceProperties.java:8-19](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\config\ExampleServiceProperties.java#L8-L19)
- [OperationTypeEnum.java:100-110](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\enums\OperationTypeEnum.java#L100-L110)
- [SubImage.java:225-232](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\domain\SubImage.java#L225-L232)

## 架构总览
标注服务整体交互流程如下：
- 前端或业务模块通过系统模块的ForwardController发起标注请求
- ForwardController注入当前用户后，调用RemoteLabelService转发至标注引擎（如“phyon”）
- 网关ImageLoadBalancer根据路径关键字将请求路由到智能标注或智能评审节点
- 系统模块也可通过RemoteAnnotationService调用标注服务，进行标签使用状态校验、用户操作校验、计数与批量删除等

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Sys as "系统模块<br/>ForwardController"
participant GW as "网关<br/>ImageLoadBalancer"
participant Anno as "标注服务<br/>RemoteAnnotationService"
participant Eng as "标注引擎<br/>RemoteLabelService"
Client->>Sys : "POST /forward/label"
Sys->>Sys : "注入当前用户"
Sys->>GW : "转发标注请求"
GW->>GW : "根据路径关键字分流"
GW->>Eng : "调用标注引擎接口"
Eng-->>Sys : "返回标注结果"
Sys-->>Client : "返回响应"
Note over Sys,GW : "标注服务接口可通过Anno直接调用"
```

图表来源
- [ForwardController.java:29-44](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\ForwardController.java#L29-L44)
- [RemoteLabelService.java:19-30](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteLabelService.java#L19-L30)
- [ImageLoadBalancer.java:71-88](file://staitech-gateway\src\main\java\cn\staitech\gateway\loadbalancer\ImageLoadBalancer.java#L71-L88)
- [RemoteAnnotationService.java:21-31](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteAnnotationService.java#L21-L31)

## 详细组件分析

### RemoteAnnotationService 接口规范
- 功能概览
  - 标签使用状态校验：校验某个标签是否被使用
  - 用户操作校验：校验某用户在指定切片集合上是否存在标注数据
  - 按切片计数：统计单个切片的标注数量
  - 按多切片计数：统计多个切片的标注数量
  - 按切片批量删除：删除指定切片集合的标注数据
- 请求与响应
  - 统一返回包装对象，失败时由降级工厂返回错误信息
- 典型调用示例（路径）
  - 标签使用状态校验：[RemoteAnnotationService.java:21-22](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteAnnotationService.java#L21-L22)
  - 用户操作校验：[RemoteAnnotationService.java:23-24](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteAnnotationService.java#L23-L24)
  - 按切片计数：[RemoteAnnotationService.java:25-26](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteAnnotationService.java#L25-L26)
  - 按多切片计数：[RemoteAnnotationService.java:27-28](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteAnnotationService.java#L27-L28)
  - 按切片批量删除：[RemoteAnnotationService.java:29-30](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteAnnotationService.java#L29-L30)

```mermaid
flowchart TD
Start(["进入标注服务接口"]) --> OpSel{"选择操作"}
OpSel --> |标签使用状态校验| CheckTag["checkTagUsageStatus(id)"]
OpSel --> |用户操作校验| CheckUser["checkUserOperation(userId, slideIds)"]
OpSel --> |按切片计数| CountSlide["countAnnoBySlide(slideId)"]
OpSel --> |按多切片计数| CountSlides["countAnnoBySlides(slideIds)"]
OpSel --> |按切片批量删除| DeleteSlide["deleteBySlide(slideIds)"]
CheckTag --> End(["返回结果"])
CheckUser --> End
CountSlide --> End
CountSlides --> End
DeleteSlide --> End
```

图表来源
- [RemoteAnnotationService.java:21-31](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteAnnotationService.java#L21-L31)

章节来源
- [RemoteAnnotationService.java:18-31](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteAnnotationService.java#L18-L31)
- [RemoteAnnotationFallbackFactory.java:24-54](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\factory\RemoteAnnotationFallbackFactory.java#L24-L54)

### RemoteLabelService 与 ForwardController
- RemoteLabelService 定义了与标注引擎的对接接口，包括点标注、标准化、批量标注、算法评审等
- ForwardController 将前端请求转发给标注引擎，并注入当前登录用户
- 配置项 ExampleServiceProperties 提供远端引擎URL的动态配置

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Ctrl as "ForwardController"
participant Eng as "RemoteLabelService"
participant Conf as "ExampleServiceProperties"
Client->>Ctrl : "POST /forward/label"
Ctrl->>Conf : "读取远端引擎URL"
Ctrl->>Ctrl : "注入当前用户"
Ctrl->>Eng : "调用标注引擎接口"
Eng-->>Ctrl : "返回标注结果"
Ctrl-->>Client : "返回响应"
```

图表来源
- [ForwardController.java:30-44](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\ForwardController.java#L30-L44)
- [RemoteLabelService.java:19-30](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteLabelService.java#L19-L30)
- [ExampleServiceProperties.java:10-18](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\config\ExampleServiceProperties.java#L10-L18)

章节来源
- [RemoteLabelService.java:16-31](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteLabelService.java#L16-L31)
- [ForwardController.java:25-45](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\ForwardController.java#L25-L45)
- [ExampleServiceProperties.java:8-19](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\config\ExampleServiceProperties.java#L8-L19)

### 数据模型与结构
- LabelEntity：标注数据模型，包含源图像路径、点坐标、状态、层级、起止位置、用户、图像ID等字段
- CheckUserOperation：用户操作校验模型，包含用户ID与切片ID列表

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
class CheckUserOperation {
+Long userId
+Long[] slideId
}
```

图表来源
- [LabelEntity.java:14-41](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\LabelEntity.java#L14-L41)
- [CheckUserOperation.java:14-18](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\biz\CheckUserOperation.java#L14-L18)

章节来源
- [LabelEntity.java:1-42](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\LabelEntity.java#L1-L42)
- [CheckUserOperation.java:1-19](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\domain\biz\CheckUserOperation.java#L1-L19)

### 负载均衡与路由策略
- ImageLoadBalancer 在网关层根据请求路径关键字将“智能标注”与“智能评审”流量路由到不同主机实例，实现节点隔离
- 当服务实例数量大于1时，优先按路径关键字匹配目标实例；否则回退到随机选择

```mermaid
flowchart TD
Req(["接收请求"]) --> Path["解析请求路径"]
Path --> CheckAnno{"路径包含 'intelligentAnno' ?"}
CheckAnno --> |是| FindAnno["查找主机 == intelligentAnno"]
CheckAnno --> |否| CheckEval{"路径包含 'intelligentEvaluation' ?"}
CheckEval --> |是| FindEval["查找主机 == intelligentEvaluation"]
CheckEval --> |否| RandomSel["随机选择实例"]
FindAnno --> End(["返回实例"])
FindEval --> End
RandomSel --> End
```

图表来源
- [ImageLoadBalancer.java:71-88](file://staitech-gateway\src\main\java\cn\staitech\gateway\loadbalancer\ImageLoadBalancer.java#L71-L88)

章节来源
- [ImageLoadBalancer.java:65-111](file://staitech-gateway\src\main\java\cn\staitech\gateway\loadbalancer\ImageLoadBalancer.java#L65-L111)

### 版本管理与并发控制策略（建议）
- 版本管理
  - 使用语义化版本号管理标注数据结构与接口变更
  - 对外暴露的接口采用稳定的版本前缀，避免破坏性变更
- 并发控制
  - 对同一切片的标注写入采用乐观锁或分布式锁，防止并发覆盖
  - 对批量标注操作采用事务封装，确保原子性
  - 对标注计数与删除操作增加幂等性校验，避免重复执行
- 可观测性
  - 对标注操作记录操作类型枚举（新增/修改/删除标注），便于审计与追踪
  - 对标注引擎调用增加超时与重试策略，并记录失败原因

章节来源
- [OperationTypeEnum.java:100-110](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\enums\OperationTypeEnum.java#L100-L110)

## 依赖分析
- RemoteAnnotationService 依赖 RemoteAnnotationFallbackFactory 实现降级
- RemoteLabelService 通过 ExampleServiceProperties 注入远端引擎URL
- ForwardController 依赖 RemoteLabelService，并在请求中注入当前用户
- spring.factories 自动注册降级工厂，确保服务降级生效
- ImageLoadBalancer 依赖 DiscoveryClient 获取服务实例并进行路由

```mermaid
graph LR
RAS["RemoteAnnotationService"] --> RAF["RemoteAnnotationFallbackFactory"]
RLS["RemoteLabelService"] --> ESP["ExampleServiceProperties"]
FC["ForwardController"] --> RLS
FC --> ESP
SF["spring.factories"] --> RAF
GW["ImageLoadBalancer"] --> RAS
GW --> RLS
```

图表来源
- [RemoteAnnotationService.java:18-19](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteAnnotationService.java#L18-L19)
- [RemoteAnnotationFallbackFactory.java:19-21](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\factory\RemoteAnnotationFallbackFactory.java#L19-L21)
- [RemoteLabelService.java:16-17](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\RemoteLabelService.java#L16-L17)
- [ExampleServiceProperties.java:8-10](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\config\ExampleServiceProperties.java#L8-L10)
- [ForwardController.java:26-27](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\ForwardController.java#L26-L27)
- [spring.factories:1-7](file://staitech-api\staitech-api-system\src\main\resources\META-INF\spring.factories#L1-L7)
- [ImageLoadBalancer.java:34-38](file://staitech-gateway\src\main\java\cn\staitech\gateway\loadbalancer\ImageLoadBalancer.java#L34-L38)

章节来源
- [spring.factories:1-7](file://staitech-api\staitech-api-system\src\main\resources\META-INF\spring.factories#L1-L7)

## 性能考虑
- 负载均衡：通过路径关键字分流，避免智能标注与智能评审相互影响，提升吞吐与稳定性
- 批量操作：标注计数与批量删除应尽量减少网络往返，必要时在服务端聚合处理
- 超时与重试：标注引擎调用应设置合理超时与指数退避重试，避免雪崩效应
- 缓存：对标签使用状态与用户操作校验结果进行短期缓存，降低重复计算与调用成本

## 故障排查指南
- 标注服务降级
  - 现象：调用标注服务接口返回错误提示
  - 处理：检查标注服务可用性与网络连通性；查看降级工厂日志定位具体异常
  - 参考：[RemoteAnnotationFallbackFactory.java:24-54](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\factory\RemoteAnnotationFallbackFactory.java#L24-L54)
- 标注引擎调用失败
  - 现象：ForwardController返回错误码与消息
  - 处理：确认远端引擎URL配置正确；检查引擎服务状态与健康检查
  - 参考：[ForwardController.java:37-43](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\ForwardController.java#L37-L43)、[ExampleServiceProperties.java:10-18](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\config\ExampleServiceProperties.java#L10-L18)
- 路由异常
  - 现象：智能标注/评审请求未命中预期节点
  - 处理：检查网关负载均衡策略与主机名配置；确认路径关键字匹配规则
  - 参考：[ImageLoadBalancer.java:71-88](file://staitech-gateway\src\main\java\cn\staitech\gateway\loadbalancer\ImageLoadBalancer.java#L71-L88)

章节来源
- [RemoteAnnotationFallbackFactory.java:24-54](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\factory\RemoteAnnotationFallbackFactory.java#L24-L54)
- [ForwardController.java:37-43](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\controller\ForwardController.java#L37-L43)
- [ExampleServiceProperties.java:10-18](file://staitech-api\staitech-api-system\src\main\java\cn\staitech\system\api\config\ExampleServiceProperties.java#L10-L18)
- [ImageLoadBalancer.java:71-88](file://staitech-gateway\src\main\java\cn\staitech\gateway\loadbalancer\ImageLoadBalancer.java#L71-L88)

## 结论
本标注服务API通过清晰的接口契约与完善的降级机制，结合网关层的智能分流策略，实现了对图像标注、标注数据管理与状态跟踪的稳定支撑。配合版本管理与并发控制建议，可在高并发场景下保障数据一致性与系统可靠性。建议在生产环境中进一步完善监控与告警体系，持续优化批处理与缓存策略，以获得更优的性能与用户体验。

## 附录
- 操作类型枚举（标注相关）
  - 新增标注：[OperationTypeEnum.java:100-102](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\enums\OperationTypeEnum.java#L100-L102)
  - 修改标注：[OperationTypeEnum.java:104-106](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\enums\OperationTypeEnum.java#L104-L106)
  - 删除标注：[OperationTypeEnum.java:108-110](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\enums\OperationTypeEnum.java#L108-L110)
- 切片与标注关联
  - specialAnnotationId/specialImageId：[SubImage.java:225-229](file://staitech-modules\staitech-system\src\main\java\cn\staitech\system\domain\SubImage.java#L225-L229)