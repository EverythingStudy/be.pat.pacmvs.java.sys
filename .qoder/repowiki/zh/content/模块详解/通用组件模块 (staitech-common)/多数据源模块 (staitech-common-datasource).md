# 多数据源模块 (staitech-common-datasource)

<cite>
**本文引用的文件**
- [Master.java](file://staitech-common/staitech-common-datasource/src/main/java/cn/staitech/common/datasource/annotation/Master.java)
- [Slave.java](file://staitech-common/staitech-common-datasource/src/main/java/cn/staitech/common/datasource/annotation/Slave.java)
- [pom.xml](file://staitech-common/staitech-common-datasource/pom.xml)
- [LogAuditQueryMapper.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/LogAuditQueryMapper.java)
- [logback.xml](file://staitech-modules/staitech-system/src/main/resources/logback.xml)
- [bootstrap.yml](file://staitech-modules/staitech-system/src/main/resources/bootstrap.yml)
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
本文件面向“多数据源模块（staitech-common-datasource）”，系统性阐述读写分离场景下的主库与从库标识、路由与切换机制、配置方式以及最佳实践与运维诊断方法。该模块通过自定义注解对数据源进行声明式标记，并结合动态数据源能力实现主从库自动路由，支撑高并发读扩展与写入一致性保障。

## 项目结构
多数据源模块位于公共依赖层，提供注解与基础依赖；业务模块（如系统模块）通过注解标注Mapper或Service方法，实现按需路由到主库或从库。

```mermaid
graph TB
subgraph "公共模块"
A["staitech-common-datasource<br/>注解与依赖"]
A1["Master.java"]
A2["Slave.java"]
A3["pom.xml"]
end
subgraph "业务模块"
B["staitech-system<br/>业务应用"]
B1["LogAuditQueryMapper.java"]
B2["bootstrap.yml"]
B3["logback.xml"]
end
A1 --> B1
A2 --> B1
A3 --> B
B2 --> B
B3 --> B
```

图表来源
- [Master.java:1-22](file://staitech-common/staitech-common-datasource/src/main/java/cn/staitech/common/datasource/annotation/Master.java#L1-L22)
- [Slave.java:1-22](file://staitech-common/staitech-common-datasource/src/main/java/cn/staitech/common/datasource/annotation/Slave.java#L1-L22)
- [pom.xml:1-41](file://staitech-common/staitech-common-datasource/pom.xml#L1-L41)
- [LogAuditQueryMapper.java:1-23](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/LogAuditQueryMapper.java#L1-L23)
- [bootstrap.yml:1-40](file://staitech-modules/staitech-system/src/main/resources/bootstrap.yml#L1-L40)
- [logback.xml:1-79](file://staitech-modules/staitech-system/src/main/resources/logback.xml#L1-L79)

章节来源
- [Master.java:1-22](file://staitech-common/staitech-common-datasource/src/main/java/cn/staitech/common/datasource/annotation/Master.java#L1-L22)
- [Slave.java:1-22](file://staitech-common/staitech-common-datasource/src/main/java/cn/staitech/common/datasource/annotation/Slave.java#L1-L22)
- [pom.xml:1-41](file://staitech-common/staitech-common-datasource/pom.xml#L1-L41)
- [LogAuditQueryMapper.java:1-23](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/LogAuditQueryMapper.java#L1-L23)
- [bootstrap.yml:1-40](file://staitech-modules/staitech-system/src/main/resources/bootstrap.yml#L1-L40)
- [logback.xml:1-79](file://staitech-modules/staitech-system/src/main/resources/logback.xml#L1-L79)

## 核心组件
- 自定义注解
  - @Master：用于标记需要访问主库的方法或类，确保写操作（新增、修改、删除）在主库执行。
  - @Slave：用于标记需要访问从库的方法或类，通常用于只读查询，提升读取吞吐。
- 动态数据源集成
  - 模块引入动态数据源Starter，结合注解实现运行时数据源切换。
- 连接池与分布式事务
  - 引入Druid连接池以增强连接管理与监控；引入Seata以支持分布式事务一致性。

章节来源
- [Master.java:1-22](file://staitech-common/staitech-common-datasource/src/main/java/cn/staitech/common/datasource/annotation/Master.java#L1-L22)
- [Slave.java:1-22](file://staitech-common/staitech-common-datasource/src/main/java/cn/staitech/common/datasource/annotation/Slave.java#L1-L22)
- [pom.xml:18-40](file://staitech-common/staitech-common-datasource/pom.xml#L18-L40)

## 架构总览
下图展示读写分离在调用链路中的路由与切换：

```mermaid
sequenceDiagram
participant C as "客户端"
participant S as "业务服务"
participant M as "@Master 标记的写操作"
participant SL as "@Slave 标记的读操作"
participant DS as "动态数据源路由"
participant DBM as "主库 master"
participant DBS as "从库 slave"
C->>S : 发起请求
alt 写操作
S->>M : 调用被@Master标记的方法
M->>DS : 请求切换至 master
DS-->>DBM : 建立连接并执行
DBM-->>DS : 返回结果
DS-->>S : 返回写入结果
else 读操作
S->>SL : 调用被@Slave标记的方法
SL->>DS : 请求切换至 slave
DS-->>DBS : 建立连接并执行
DBS-->>DS : 返回结果
DS-->>S : 返回查询结果
end
S-->>C : 返回响应
```

图表来源
- [Master.java:15-19](file://staitech-common/staitech-common-datasource/src/main/java/cn/staitech/common/datasource/annotation/Master.java#L15-L19)
- [Slave.java:15-19](file://staitech-common/staitech-common-datasource/src/main/java/cn/staitech/common/datasource/annotation/Slave.java#L15-L19)
- [LogAuditQueryMapper.java:17-18](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/LogAuditQueryMapper.java#L17-L18)

## 详细组件分析

### 注解组件分析
- @Master
  - 作用域：类或方法级
  - 行为：绑定动态数据源键“master”，强制路由到主库
  - 使用建议：仅用于写操作，避免在长事务中频繁切换
- @Slave
  - 作用域：类或方法级
  - 行为：绑定动态数据源键“slave”，路由到从库
  - 使用建议：适用于只读查询，可配合负载均衡与故障转移

```mermaid
classDiagram
class Master {
+ "绑定数据源键 : master"
+ "作用域 : TYPE/METHOD"
}
class Slave {
+ "绑定数据源键 : slave"
+ "作用域 : TYPE/METHOD"
}
class DS_Annotation {
+ "com.baomidou.dynamic.datasource.annotation.DS"
}
Master --> DS_Annotation : "继承/委托"
Slave --> DS_Annotation : "继承/委托"
```

图表来源
- [Master.java:8-19](file://staitech-common/staitech-common-datasource/src/main/java/cn/staitech/common/datasource/annotation/Master.java#L8-L19)
- [Slave.java:8-19](file://staitech-common/staitech-common-datasource/src/main/java/cn/staitech/common/datasource/annotation/Slave.java#L8-L19)

章节来源
- [Master.java:1-22](file://staitech-common/staitech-common-datasource/src/main/java/cn/staitech/common/datasource/annotation/Master.java#L1-L22)
- [Slave.java:1-22](file://staitech-common/staitech-common-datasource/src/main/java/cn/staitech/common/datasource/annotation/Slave.java#L1-L22)

### Mapper使用示例分析
- 示例Mapper通过直接使用动态数据源注解标注接口，明确声明其应路由到从库，适合只读查询场景。
- 该模式与@Slave注解保持一致，便于统一管理读库路由。

```mermaid
flowchart TD
Start(["进入 Mapper 方法"]) --> Check["检查是否标注从库注解"]
Check --> |是| Route["路由到 slave 数据源"]
Check --> |否| DefaultRoute["按默认策略路由"]
Route --> Exec["执行数据库查询"]
DefaultRoute --> Exec
Exec --> End(["返回查询结果"])
```

图表来源
- [LogAuditQueryMapper.java:17-18](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/LogAuditQueryMapper.java#L17-L18)

章节来源
- [LogAuditQueryMapper.java:1-23](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/LogAuditQueryMapper.java#L1-L23)

### 配置与依赖
- 依赖说明
  - Druid：连接池与监控
  - Dynamic DataSource：运行时数据源切换
  - Seata：分布式事务支持
- 配置要点
  - 在业务模块中启用相关Starter后，即可通过注解驱动数据源路由
  - 日志层面开启动态数据源包的日志级别，便于观察路由行为

章节来源
- [pom.xml:18-40](file://staitech-common/staitech-common-datasource/pom.xml#L18-L40)
- [logback.xml:66-67](file://staitech-modules/staitech-system/src/main/resources/logback.xml#L66-L67)

## 依赖关系分析
- 组件耦合
  - 业务模块仅依赖注解与Starter，不直接感知具体数据源实现，降低耦合度
- 外部依赖
  - 动态数据源与Druid、Seata版本由父POM统一管理，确保兼容性
- 可能的循环依赖
  - 注解与业务模块之间为单向依赖，无循环风险

```mermaid
graph LR
POM["模块POM"] --> DYN["Dynamic DataSource Starter"]
POM --> DRUID["Druid Starter"]
POM --> SEATA["Seata Starter"]
ANNO["注解(Master/Slave)"] --> DYN
SYS["业务模块(staitech-system)"] --> ANNO
```

图表来源
- [pom.xml:18-40](file://staitech-common/staitech-common-datasource/pom.xml#L18-L40)
- [Master.java:8-19](file://staitech-common/staitech-common-datasource/src/main/java/cn/staitech/common/datasource/annotation/Master.java#L8-L19)
- [Slave.java:8-19](file://staitech-common/staitech-common-datasource/src/main/java/cn/staitech/common/datasource/annotation/Slave.java#L8-L19)

章节来源
- [pom.xml:1-41](file://staitech-common/staitech-common-datasource/pom.xml#L1-L41)

## 性能考虑
- 读写分离
  - 将只读查询路由至从库，显著降低主库压力，提升整体吞吐
- 连接池优化
  - 合理设置Druid连接池参数（最大活跃、最小空闲、获取超时），避免连接争用
- 负载均衡与故障转移
  - 从库侧可结合服务发现与网关负载均衡策略，实现多从库的健康探测与故障剔除
- 事务边界
  - 写操作在主库完成；若涉及跨库事务，需结合分布式事务框架（如Seata）确保一致性
- 缓存与一致性
  - 写操作成功后及时失效或更新缓存，避免脏读；读操作可利用本地缓存降低数据库压力

## 故障排查指南
- 开启动态数据源日志
  - 在日志配置中提高动态数据源包的日志级别，观察路由决策与数据源切换
- 常见问题定位
  - 路由错误：确认方法或类上注解是否正确；检查是否存在更细粒度覆盖
  - 连接异常：检查主从库连通性、账号权限与网络策略
  - 事务异常：核对事务边界与分布式事务配置，避免跨库状态不一致
- 监控建议
  - 关注连接池指标（活跃数、等待数、超时次数）
  - 记录慢查询与重试情况，定位热点SQL与拓扑问题

章节来源
- [logback.xml:66-67](file://staitech-modules/staitech-system/src/main/resources/logback.xml#L66-L67)

## 结论
多数据源模块通过简洁的注解与动态数据源能力，实现了读写分离的标准化接入。结合合理的连接池配置、负载均衡与分布式事务策略，可在保证数据一致性的前提下显著提升系统读取性能与可用性。建议在生产环境持续完善监控与告警体系，确保路由行为可追踪、故障可快速定位。

## 附录
- 最佳实践清单
  - 写操作一律使用@Master，读操作优先使用@Slave
  - 对热点只读接口增加本地缓存，写后失效
  - 定期评估从库延迟与负载，动态调整从库数量与权重
  - 对跨库事务严格限定范围，必要时采用分布式事务方案
- 配置参考
  - 在业务模块启用相关Starter后，即可通过注解驱动路由
  - 日志层面开启动态数据源包日志，便于排障