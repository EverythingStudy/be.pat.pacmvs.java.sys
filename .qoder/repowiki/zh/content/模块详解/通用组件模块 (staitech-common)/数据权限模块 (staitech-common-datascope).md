# 数据权限模块（staitech-common-datascope）

<cite>
**本文引用的文件**
- [DataScope.java](file://staitech-common/staitech-common-datascope/src/main/java/cn/staitech/common/datascope/annotation/DataScope.java)
- [DataScopeAspect.java](file://staitech-common/staitech-common-datascope/src/main/java/cn/staitech/common/datascope/aspect/DataScopeAspect.java)
- [pom.xml（数据权限模块）](file://staitech-common/staitech-common-datascope/pom.xml)
- [BaseEntity.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/domain/BaseEntity.java)
- [LoginUser.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/model/LoginUser.java)
- [SysUser.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysUser.java)
- [SysDeptMapper.xml](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysDeptMapper.xml)
- [SecurityUtils.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java)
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
本文件面向“数据权限模块（staitech-common-datascope）”，系统性阐述注解式数据权限控制的设计与实现，重点覆盖：
- 注解 DataScope 的使用方法与配置参数（部门别名、用户别名）
- DataScopeAspect 切面的实现原理（SQL 条件拼接、权限注入、参数清理）
- 数据权限在 MyBatis 查询中的落地方式（通过 BaseEntity.params.put 注入）
- 安全性设计（防注入、权限边界控制）
- 最佳实践与常见问题处理建议

## 项目结构
数据权限模块位于公共依赖层，作为横切能力被系统各业务模块复用。其核心由注解与切面组成，并依赖通用安全工具与基础实体模型。

```mermaid
graph TB
subgraph "数据权限模块"
A["注解<br/>DataScope.java"]
B["切面<br/>DataScopeAspect.java"]
end
subgraph "通用依赖"
C["基础实体<br/>BaseEntity.java"]
D["安全工具<br/>SecurityUtils.java"]
E["用户模型<br/>SysUser.java"]
F["登录用户模型<br/>LoginUser.java"]
end
subgraph "系统模块"
G["部门Mapper XML<br/>SysDeptMapper.xml"]
end
A --> B
B --> C
B --> D
B --> E
B --> F
C --> G
```

图示来源
- [DataScope.java:1-29](file://staitech-common/staitech-common-datascope/src/main/java/cn/staitech/common/datascope/annotation/DataScope.java#L1-L29)
- [DataScopeAspect.java:1-129](file://staitech-common/staitech-common-datascope/src/main/java/cn/staitech/common/datascope/aspect/DataScopeAspect.java#L1-L129)
- [BaseEntity.java:1-128](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/domain/BaseEntity.java#L1-L128)
- [SecurityUtils.java:1-163](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java#L1-L163)
- [SysUser.java:1-200](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysUser.java#L1-L200)
- [LoginUser.java:1-84](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/model/LoginUser.java#L1-L84)
- [SysDeptMapper.xml:1-157](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysDeptMapper.xml#L1-L157)

章节来源
- [pom.xml（数据权限模块）:1-27](file://staitech-common/staitech-common-datascope/pom.xml#L1-L27)

## 核心组件
- 注解 DataScope：用于标注需要进行数据权限过滤的方法，支持设置部门表别名与用户表别名，以便切面在 SQL 条件中正确引用。
- 切面 DataScopeAspect：在目标方法执行前，基于当前登录用户的权限范围，动态拼接 SQL 过滤条件，并写入 BaseEntity.params，供后续查询使用。

章节来源
- [DataScope.java:14-28](file://staitech-common/staitech-common-datascope/src/main/java/cn/staitech/common/datascope/annotation/DataScope.java#L14-L28)
- [DataScopeAspect.java:55-127](file://staitech-common/staitech-common-datascope/src/main/java/cn/staitech/common/datascope/aspect/DataScopeAspect.java#L55-L127)

## 架构总览
数据权限的生效链路如下：
- 控制器/服务调用进入标注了 DataScope 的方法
- 切面在前置通知中获取当前登录用户
- 根据用户的角色数据范围策略，拼接 AND 条件
- 将条件写入请求参数 Map，供 MyBatis 查询时合并到最终 SQL

```mermaid
sequenceDiagram
participant Caller as "调用方"
participant Method as "标注@dataScope的方法"
participant Aspect as "DataScopeAspect"
participant Sec as "SecurityUtils"
participant User as "SysUser/LoginUser"
participant Params as "BaseEntity.params"
Caller->>Method : "发起查询"
Method->>Aspect : "@Before触发"
Aspect->>Sec : "获取登录用户"
Sec-->>Aspect : "返回LoginUser"
Aspect->>User : "读取角色与部门信息"
Aspect->>Aspect : "根据角色数据范围拼接SQL条件"
Aspect->>Params : "写入dataScope键值"
Method->>MyBatis : "执行查询含dataScope条件"
MyBatis-->>Caller : "返回结果"
```

图示来源
- [DataScopeAspect.java:55-116](file://staitech-common/staitech-common-datascope/src/main/java/cn/staitech/common/datascope/aspect/DataScopeAspect.java#L55-L116)
- [SecurityUtils.java:91-94](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java#L91-L94)
- [BaseEntity.java:114-126](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/domain/BaseEntity.java#L114-L126)

## 详细组件分析

### 注解 DataScope
- 作用域：方法级
- 属性
  - deptAlias：部门表别名，默认为空字符串
  - userAlias：用户表别名，默认为空字符串
- 使用建议
  - 在 MyBatis 查询中，若涉及多表关联，应确保 deptAlias 与 userAlias 与 SQL 中的表别名一致，避免条件无法生效
  - 当角色数据范围为“仅本人”且未提供 userAlias 时，切面会注入永不成立的条件，从而保证零数据可见，避免误放行

章节来源
- [DataScope.java:14-28](file://staitech-common/staitech-common-datascope/src/main/java/cn/staitech/common/datascope/annotation/DataScope.java#L14-L28)

### 切面 DataScopeAspect
- 关键常量
  - DATA_SCOPE_ALL：全部数据权限
  - DATA_SCOPE_CUSTOM：自定义数据权限（按角色绑定的部门集合）
  - DATA_SCOPE_DEPT：本部门数据权限
  - DATA_SCOPE_DEPT_AND_CHILD：本部门及子部门数据权限
  - DATA_SCOPE_SELF：仅本人数据权限
  - DATA_SCOPE：写入参数的键名
- 核心流程
  - 清理：每次执行前清空 params 中的 dataScope，防止历史残留
  - 获取用户：通过 SecurityUtils 获取当前登录用户
  - 过滤逻辑：遍历用户角色，依据角色的数据范围策略拼接 OR 条件
  - 写入：将 AND 组合后的条件写入 BaseEntity.params，键为 dataScope
- 安全要点
  - 通过格式化工具拼接 SQL 片段，避免直接字符串拼接引发注入风险
  - 对“仅本人”且缺少 userAlias 的情况，注入恒不成立条件，确保零泄露

```mermaid
flowchart TD
Start(["进入切面"]) --> Clear["清空params.dataScope"]
Clear --> GetUser["获取当前登录用户"]
GetUser --> IsAdmin{"是否超级管理员？"}
IsAdmin --> |是| Skip["跳过权限过滤"]
IsAdmin --> |否| Build["遍历角色构建SQL条件"]
Build --> Write["写入params.dataScope"]
Skip --> End(["结束"])
Write --> End
```

图示来源
- [DataScopeAspect.java:55-116](file://staitech-common/staitech-common-datascope/src/main/java/cn/staitech/common/datascope/aspect/DataScopeAspect.java#L55-L116)

章节来源
- [DataScopeAspect.java:21-127](file://staitech-common/staitech-common-datascope/src/main/java/cn/staitech/common/datascope/aspect/DataScopeAspect.java#L21-L127)

### 实体与安全工具
- BaseEntity.params：承载查询参数的 Map，切面通过该 Map 注入 dataScope 条件
- SecurityUtils：提供获取当前登录用户、角色列表等能力，支撑切面决策
- SysUser/LoginUser：包含用户基本信息、部门 ID、角色集合等，决定权限范围

章节来源
- [BaseEntity.java:114-126](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/domain/BaseEntity.java#L114-L126)
- [SecurityUtils.java:91-94](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java#L91-L94)
- [SysUser.java:164-171](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysUser.java#L164-L171)
- [LoginUser.java:61-67](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/model/LoginUser.java#L61-L67)

### MyBatis 查询集成
- 条件注入位置：切面将 dataScope 写入 BaseEntity.params，通常在查询入口处会被 MyBatis 合并到最终 SQL
- 示例参考：部门相关查询中包含树形祖先字段与子节点查询，体现“本部门及子部门”的权限需求

章节来源
- [SysDeptMapper.xml:75-81](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysDeptMapper.xml#L75-L81)

## 依赖分析
- 模块依赖
  - 数据权限模块依赖通用安全模块，以获取当前登录用户信息
  - 业务模块通过在查询方法上标注 DataScope 即可启用权限过滤
- 组件耦合
  - 切面与安全工具、实体模型存在运行时耦合，但注解层面保持低耦合
  - 与 MyBatis 的集成依赖于 BaseEntity.params 的约定

```mermaid
graph LR
DS["数据权限模块"] --> SEC["通用安全模块"]
DS --> CORE["通用核心模块(BaseEntity)"]
DS --> SYS["系统API模型(LoginUser/SysUser)"]
CORE --> MYBATIS["MyBatis查询"]
```

图示来源
- [pom.xml（数据权限模块）:18-26](file://staitech-common/staitech-common-datascope/pom.xml#L18-L26)
- [DataScopeAspect.java:10-14](file://staitech-common/staitech-common-datascope/src/main/java/cn/staitech/common/datascope/aspect/DataScopeAspect.java#L10-L14)
- [BaseEntity.java:1-128](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/domain/BaseEntity.java#L1-L128)

## 性能考量
- 条件拼接复杂度：与用户角色数量线性相关，通常角色数较少，开销可控
- SQL 执行：切面仅注入条件片段，不改变主查询结构，对索引与执行计划影响有限
- 建议
  - 在高频查询中尽量减少角色数量或采用更细粒度的权限策略
  - 确保部门与用户相关字段具备合适索引，以优化 IN 与祖先查询

## 故障排查指南
- 现象：查询结果不受权限限制
  - 排查：确认方法是否标注 DataScope，deptAlias/userAlias 是否与 SQL 别名一致
  - 参考：切面对“仅本人”且无 userAlias 的处理逻辑
- 现象：查询结果异常增多或减少
  - 排查：检查角色数据范围策略是否符合预期；确认是否存在多个角色导致条件 OR 组合
- 现象：SQL 注入风险担忧
  - 说明：切面通过格式化工具拼接条件，避免直接拼接；仍需确保传参来源可信
- 现象：权限边界异常（越权）
  - 排查：确认 SecurityUtils 返回的用户信息是否正确；检查 BaseEntity.params 是否被其他逻辑覆盖

章节来源
- [DataScopeAspect.java:81-116](file://staitech-common/staitech-common-datascope/src/main/java/cn/staitech/common/datascope/aspect/DataScopeAspect.java#L81-L116)
- [SecurityUtils.java:91-94](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java#L91-L94)

## 结论
数据权限模块通过注解与切面实现了声明式的权限控制，结合 BaseEntity.params 的约定，将权限条件无缝注入到查询中。其设计兼顾易用性与安全性，适用于部门、岗位等多维度的数据权限场景。在实际使用中，应关注注解参数与 SQL 别名的一致性、角色数据范围策略的合理性以及参数清理机制的有效性。

## 附录

### 使用场景与最佳实践
- 注解式权限控制
  - 在查询方法上标注 DataScope，合理设置 deptAlias 与 userAlias
  - 避免在“仅本人”场景下省略 userAlias，确保零泄露
- 编程式权限控制
  - 若需在运行时动态调整权限条件，可在业务层直接向 BaseEntity.params.put(DATA_SCOPE, "...") 注入
- 复杂权限场景
  - 多角色组合：OR 条件组合可能扩大范围，建议明确角色职责与范围
  - 子部门权限：利用祖先字段与 IN 查询，确保层级权限正确
- 安全加固
  - 严格校验与清理输入参数
  - 定期审计角色数据范围策略与用户授权映射