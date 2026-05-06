# 配置管理API

<cite>
**本文引用的文件**
- [SysConfigController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java)
- [ISysConfigService.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysConfigService.java)
- [SysConfigServiceImpl.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysConfigServiceImpl.java)
- [SysConfig.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysConfig.java)
- [SysConfigMapper.xml](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysConfigMapper.xml)
- [Constants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/Constants.java)
- [RedisService.java](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/service/RedisService.java)
- [UserConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/UserConstants.java)
- [RSAUtils.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/RSAUtils.java)
- [messages.properties](file://staitech-modules/staitech-system/src/main/resources/i18n/messages.properties)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能与缓存策略](#性能与缓存策略)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介
本文件为系统“配置管理”模块的API接口文档，覆盖配置列表查询、配置详情获取、配置新增、配置修改、配置删除、配置导出、缓存刷新等能力。同时说明配置项的分类管理机制（系统内置/自定义）、配置数据的缓存策略（Redis）、动态更新与热加载机制，以及敏感配置的加密存储与访问控制思路。文档还解释了配置在系统启动与运行时的不同处理方式。

## 项目结构
配置管理模块位于系统模块中，采用典型的分层架构：
- 控制器层：对外暴露REST接口
- 服务层：业务逻辑与缓存交互
- 数据访问层：MyBatis映射XML
- 基础设施：Redis缓存、常量与工具类

```mermaid
graph TB
subgraph "系统模块"
C["SysConfigController<br/>控制器"]
S["SysConfigServiceImpl<br/>服务实现"]
M["SysConfigMapper.xml<br/>数据访问"]
E["SysConfig.java<br/>领域模型"]
end
subgraph "基础设施"
R["RedisService<br/>Redis工具"]
K["Constants<br/>缓存键前缀"]
U["UserConstants<br/>业务常量"]
I18N["messages.properties<br/>国际化提示"]
end
C --> S
S --> M
S --> R
S --> K
S --> U
C --> I18N
E --> M
```

图表来源
- [SysConfigController.java:1-121](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L1-L121)
- [SysConfigServiceImpl.java:1-189](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysConfigServiceImpl.java#L1-L189)
- [SysConfigMapper.xml:1-112](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysConfigMapper.xml#L1-L112)
- [SysConfig.java:1-116](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysConfig.java#L1-L116)
- [RedisService.java:1-257](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/service/RedisService.java#L1-L257)
- [Constants.java:115-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/Constants.java#L115-L120)
- [UserConstants.java:60-65](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/UserConstants.java#L60-L65)
- [messages.properties:1-141](file://staitech-modules/staitech-system/src/main/resources/i18n/messages.properties#L1-L141)

章节来源
- [SysConfigController.java:1-121](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L1-L121)
- [SysConfigServiceImpl.java:1-189](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysConfigServiceImpl.java#L1-L189)
- [SysConfigMapper.xml:1-112](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysConfigMapper.xml#L1-L112)
- [SysConfig.java:1-116](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysConfig.java#L1-L116)
- [RedisService.java:1-257](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/service/RedisService.java#L1-L257)
- [Constants.java:115-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/Constants.java#L115-L120)
- [UserConstants.java:60-65](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/UserConstants.java#L60-L65)
- [messages.properties:1-141](file://staitech-modules/staitech-system/src/main/resources/i18n/messages.properties#L1-L141)

## 核心组件
- 控制器：提供REST接口，负责鉴权、分页、导出、缓存刷新等
- 服务：封装业务逻辑，协调缓存与数据库
- 数据模型：SysConfig，承载配置项字段
- 数据访问：MyBatis XML，提供CRUD与查询条件
- 缓存：RedisService，提供KV缓存读写与批量清理
- 常量：Constants（缓存键前缀）、UserConstants（内置标志）

章节来源
- [SysConfigController.java:35-121](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L35-L121)
- [ISysConfigService.java:11-82](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysConfigService.java#L11-L82)
- [SysConfigServiceImpl.java:25-189](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysConfigServiceImpl.java#L25-L189)
- [SysConfig.java:18-116](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysConfig.java#L18-L116)
- [SysConfigMapper.xml:6-112](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysConfigMapper.xml#L6-L112)
- [RedisService.java:21-257](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/service/RedisService.java#L21-L257)
- [Constants.java:115-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/Constants.java#L115-L120)
- [UserConstants.java:60-65](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/UserConstants.java#L60-L65)

## 架构总览
配置管理的典型调用链路如下：

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Ctrl as "SysConfigController"
participant Svc as "SysConfigServiceImpl"
participant Redis as "RedisService"
participant Mapper as "SysConfigMapper.xml"
Client->>Ctrl : GET /config/list
Ctrl->>Svc : selectConfigList(config)
Svc->>Mapper : selectConfigList(...)
Mapper-->>Svc : List<SysConfig>
Svc-->>Ctrl : List<SysConfig>
Ctrl-->>Client : 分页响应
Client->>Ctrl : GET /config/{configId}
Ctrl->>Svc : selectConfigById(configId)
Svc->>Mapper : selectConfig(...)
Mapper-->>Svc : SysConfig
Svc-->>Ctrl : SysConfig
Ctrl-->>Client : 单条配置
Client->>Ctrl : GET /config/configKey/{configKey}
Ctrl->>Svc : selectConfigByKey(configKey)
Svc->>Redis : getCacheObject(key)
alt 命中缓存
Redis-->>Svc : configValue
else 未命中缓存
Svc->>Mapper : selectConfig(...)
Mapper-->>Svc : SysConfig
Svc->>Redis : setCacheObject(key, value)
end
Svc-->>Ctrl : configValue
Ctrl-->>Client : 配置值
```

图表来源
- [SysConfigController.java:38-69](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L38-L69)
- [SysConfigServiceImpl.java:47-74](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysConfigServiceImpl.java#L47-L74)
- [RedisService.java:105-109](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/service/RedisService.java#L105-L109)
- [SysConfigMapper.xml:36-60](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysConfigMapper.xml#L36-L60)

## 详细组件分析

### 接口清单与说明
- 获取配置列表
  - 方法：GET
  - 路径：/config/list
  - 权限：system:config:list
  - 功能：分页查询配置列表，支持按名称、类型、键名、时间范围过滤
  - 返回：TableDataInfo（分页数据）
  - 章节来源
    - [SysConfigController.java:38-44](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L38-L44)
    - [SysConfigMapper.xml:41-60](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysConfigMapper.xml#L41-L60)

- 导出配置
  - 方法：POST
  - 路径：/config/export
  - 权限：system:config:export
  - 功能：将查询结果导出为Excel
  - 返回：void（响应写入Excel流）
  - 章节来源
    - [SysConfigController.java:46-53](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L46-L53)
    - [SysConfigMapper.xml:41-60](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysConfigMapper.xml#L41-L60)

- 获取配置详情
  - 方法：GET
  - 路径：/config/{configId}
  - 权限：system:config:list
  - 功能：根据ID获取配置详情
  - 返回：AjaxResult（包含SysConfig）
  - 章节来源
    - [SysConfigController.java:55-61](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L55-L61)
    - [SysConfigServiceImpl.java:47-52](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysConfigServiceImpl.java#L47-L52)

- 根据键名查询配置值
  - 方法：GET
  - 路径：/config/configKey/{configKey}
  - 权限：system:config:list
  - 功能：从缓存或数据库读取配置值
  - 返回：AjaxResult（包含配置值字符串）
  - 章节来源
    - [SysConfigController.java:63-69](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L63-L69)
    - [SysConfigServiceImpl.java:60-74](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysConfigServiceImpl.java#L60-L74)

- 新增配置
  - 方法：POST
  - 路径：/
  - 权限：system:config:add
  - 功能：校验键名唯一后入库，并写入缓存
  - 返回：AjaxResult（受影响行数）
  - 章节来源
    - [SysConfigController.java:71-83](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L71-L83)
    - [SysConfigServiceImpl.java:93-100](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysConfigServiceImpl.java#L93-L100)

- 修改配置
  - 方法：PUT
  - 路径：/
  - 权限：system:config:edit
  - 功能：校验键名唯一后更新，同步更新缓存
  - 返回：AjaxResult（受影响行数）
  - 章节来源
    - [SysConfigController.java:85-97](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L85-L97)
    - [SysConfigServiceImpl.java:107-115](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysConfigServiceImpl.java#L107-L115)

- 删除配置
  - 方法：DELETE
  - 路径：/config/{configIds}
  - 权限：system:config:remove
  - 功能：批量删除；若为系统内置配置则拒绝删除；删除后清理缓存
  - 返回：AjaxResult（成功）
  - 章节来源
    - [SysConfigController.java:99-108](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L99-L108)
    - [SysConfigServiceImpl.java:122-132](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysConfigServiceImpl.java#L122-L132)

- 刷新配置缓存
  - 方法：DELETE
  - 路径：/config/refreshCache
  - 权限：system:config:remove
  - 功能：清空并重新加载所有配置到缓存
  - 返回：AjaxResult（成功提示）
  - 章节来源
    - [SysConfigController.java:110-119](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L110-L119)
    - [SysConfigServiceImpl.java:137-161](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysConfigServiceImpl.java#L137-L161)

### 配置项字段说明
- 配置主键：configId（数值型，用于唯一标识）
- 配置名称：configName（字符串，长度限制见校验）
- 配置键名：configKey（字符串，唯一性约束）
- 配置键值：configValue（字符串，长度限制见校验）
- 配置类型：configType（系统内置/自定义标识，Y/N）
- 创建人/时间、更新人/时间、备注：继承自基础实体

章节来源
- [SysConfig.java:23-97](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysConfig.java#L23-L97)
- [SysConfigMapper.xml:7-17](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysConfigMapper.xml#L7-L17)
- [messages.properties:114-119](file://staitech-modules/staitech-system/src/main/resources/i18n/messages.properties#L114-L119)

### 配置分类管理机制
- 内置配置：configType = Y 的配置被视为系统内置，不允许删除
- 自定义配置：configType = N 的配置可由管理员维护
- 删除拦截：删除时检查内置标志，抛出异常阻止删除

章节来源
- [SysConfigServiceImpl.java:126-128](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysConfigServiceImpl.java#L126-L128)
- [UserConstants.java:60-65](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/UserConstants.java#L60-L65)

### 配置数据缓存策略
- 缓存键前缀：Constants.SYS_CONFIG_KEY（sys_config:）
- 读取流程：优先从Redis读取；未命中则查库并回填缓存
- 写入/更新：入库成功后同步写入Redis
- 删除：入库成功后删除对应缓存键
- 启动加载：应用启动时加载全部配置到Redis
- 手动刷新：清空匹配前缀的键并重新加载

```mermaid
flowchart TD
Start(["读取配置"]) --> GetCache["Redis 获取 configValue"]
GetCache --> Hit{"命中？"}
Hit --> |是| ReturnCache["返回缓存值"]
Hit --> |否| QueryDB["查询数据库"]
QueryDB --> Found{"找到记录？"}
Found --> |是| SetCache["写入Redis缓存"]
SetCache --> ReturnDB["返回数据库值"]
Found --> |否| ReturnEmpty["返回空字符串"]
ReturnCache --> End(["结束"])
ReturnDB --> End
ReturnEmpty --> End
```

图表来源
- [SysConfigServiceImpl.java:60-74](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysConfigServiceImpl.java#L60-L74)
- [Constants.java:117-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/Constants.java#L117-L120)
- [RedisService.java:34-50](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/service/RedisService.java#L34-L50)

### 动态更新与热加载
- 热加载：服务层在PostConstruct阶段加载全部配置到缓存，确保启动后即可直接从缓存读取
- 动态更新：新增/修改/删除均会同步更新Redis缓存，保证多实例一致性
- 手动刷新：提供接口一键清空并重新加载，适用于运维场景

章节来源
- [SysConfigServiceImpl.java:33-39](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysConfigServiceImpl.java#L33-L39)
- [SysConfigServiceImpl.java:137-161](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysConfigServiceImpl.java#L137-L161)

### 敏感配置的加密存储与访问控制
- 加密工具：RSAUtils 提供RSA加解密能力（公钥加密、私钥解密）
- 应用建议：
  - 将敏感配置（如密钥、密码）使用公钥加密后入库
  - 读取时通过私钥解密，避免明文存储
  - 严格控制私钥持有与访问权限，结合权限注解system:config:*进行访问控制
- 注意：当前代码未直接体现敏感配置的加解密字段，需在业务侧扩展

章节来源
- [RSAUtils.java:13-146](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/RSAUtils.java#L13-L146)
- [SysConfigController.java:38-119](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L38-L119)

### 配置在系统启动与运行时的不同处理
- 启动时：服务层在初始化阶段加载全部配置到Redis，确保后续读取高性能
- 运行时：所有变更均写入数据库并同步更新Redis，保持一致性；支持手动刷新

章节来源
- [SysConfigServiceImpl.java:33-39](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysConfigServiceImpl.java#L33-L39)
- [SysConfigServiceImpl.java:137-161](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysConfigServiceImpl.java#L137-L161)

## 依赖关系分析
```mermaid
classDiagram
class SysConfigController {
+list(config)
+export(response, config)
+getInfo(configId)
+getConfigKey(configKey)
+add(config)
+edit(config)
+remove(configIds)
+refreshCache()
}
class ISysConfigService {
<<interface>>
+selectConfigById(configId)
+selectConfigByKey(configKey)
+selectConfigList(config)
+insertConfig(config)
+updateConfig(config)
+deleteConfigByIds(configIds)
+loadingConfigCache()
+clearConfigCache()
+resetConfigCache()
+checkConfigKeyUnique(config)
}
class SysConfigServiceImpl {
-configMapper
-redisService
+init()
+selectConfigById(...)
+selectConfigByKey(...)
+selectConfigList(...)
+insertConfig(...)
+updateConfig(...)
+deleteConfigByIds(...)
+loadingConfigCache()
+clearConfigCache()
+resetConfigCache()
+checkConfigKeyUnique(...)
}
class SysConfig {
+configId
+configName
+configKey
+configValue
+configType
}
class RedisService {
+setCacheObject(key, value)
+getCacheObject(key)
+keys(pattern)
+deleteObject(key)
}
SysConfigController --> ISysConfigService : "依赖"
SysConfigServiceImpl ..|> ISysConfigService : "实现"
SysConfigServiceImpl --> RedisService : "使用"
SysConfigController --> SysConfig : "参数/返回"
```

图表来源
- [SysConfigController.java:31-121](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L31-L121)
- [ISysConfigService.java:11-82](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysConfigService.java#L11-L82)
- [SysConfigServiceImpl.java:25-189](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysConfigServiceImpl.java#L25-L189)
- [SysConfig.java:18-116](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysConfig.java#L18-L116)
- [RedisService.java:21-257](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/service/RedisService.java#L21-L257)

## 性能与缓存策略
- 读性能：从Redis读取，避免频繁数据库访问
- 写性能：入库后立即写入缓存，减少后续读取延迟
- 缓存键设计：统一前缀sys_config:，便于批量清理
- 启动预热：应用启动即加载全部配置，降低首次访问延迟
- 批量清理：提供精确前缀匹配的批量删除，避免碎片化

章节来源
- [SysConfigServiceImpl.java:60-74](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysConfigServiceImpl.java#L60-L74)
- [SysConfigServiceImpl.java:137-161](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysConfigServiceImpl.java#L137-L161)
- [Constants.java:117-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/Constants.java#L117-L120)
- [RedisService.java:252-255](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/service/RedisService.java#L252-L255)

## 故障排查指南
- 导出失败
  - 检查权限system:config:export
  - 确认查询条件是否导致数据过多导致内存压力
  - 章节来源
    - [SysConfigController.java:46-53](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L46-L53)

- 新增/修改失败（键名重复）
  - 校验checkConfigKeyUnique返回值
  - 国际化提示参考messages.properties中的键名冲突提示
  - 章节来源
    - [SysConfigController.java:77-96](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L77-L96)
    - [SysConfigServiceImpl.java:169-177](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysConfigServiceImpl.java#L169-L177)
    - [messages.properties:4-6](file://staitech-modules/staitech-system/src/main/resources/i18n/messages.properties#L4-L6)

- 删除失败（内置配置）
  - 删除时检查configType=Y触发异常
  - 章节来源
    - [SysConfigServiceImpl.java:126-128](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysConfigServiceImpl.java#L126-L128)
    - [UserConstants.java:60-65](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/UserConstants.java#L60-L65)

- 缓存未命中
  - 检查Redis连接与可用性
  - 使用刷新缓存接口重载
  - 章节来源
    - [SysConfigController.java:110-119](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L110-L119)
    - [SysConfigServiceImpl.java:137-161](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysConfigServiceImpl.java#L137-L161)

## 结论
配置管理模块通过“数据库+Redis”的双写策略实现了高性能与一致性的平衡。其接口覆盖了全生命周期的配置管理需求，并提供了内置配置保护、权限控制与缓存刷新等关键能力。对于敏感配置，建议结合RSA加解密工具在业务层实现加密存储与访问控制。

## 附录
- 权限前缀
  - system:config:list
  - system:config:export
  - system:config:add
  - system:config:edit
  - system:config:remove
- 国际化键示例
  - ARGUMENT_DATA：参数数据
  - ADD_ARGUMENT_DATA：新增参数'
  - UPDATE_ARGUMENT_DATA：修改参数'
  - ADD_UPDATE_ARGUMENT_DATA_ERROR：'失败，参数键名已存在
  - INNER_ARGUMENT：内置参数
  - NOT_DELETE：不能删除
  - OPERATE_SUCCEED：操作成功

章节来源
- [SysConfigController.java:38-119](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L38-L119)
- [messages.properties:1-141](file://staitech-modules/staitech-system/src/main/resources/i18n/messages.properties#L1-L141)