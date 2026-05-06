# 字典管理API

<cite>
**本文引用的文件**
- [SysDictTypeController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictTypeController.java)
- [SysDictDataController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictDataController.java)
- [ISysDictTypeService.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysDictTypeService.java)
- [ISysDictDataService.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysDictDataService.java)
- [SysDictTypeServiceImpl.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDictTypeServiceImpl.java)
- [SysDictDataServiceImpl.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDictDataServiceImpl.java)
- [SysDictType.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysDictType.java)
- [SysDictData.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysDictData.java)
- [SysDictTypeMapper.xml](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysDictTypeMapper.xml)
- [SysDictDataMapper.xml](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysDictDataMapper.xml)
- [DictUtils.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/DictUtils.java)
- [Constants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/Constants.java)
- [messages.properties](file://staitech-modules/staitech-system/src/main/resources/i18n/messages.properties)
- [messages_en.properties](file://staitech-modules/staitech-system/src/main/resources/i18n/messages_en.properties)
- [messages_zh.properties](file://staitech-modules/staitech-system/src/main/resources/i18n/messages_zh.properties)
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
10. [附录：API清单与字段说明](#附录api清单与字段说明)

## 简介
本文件为“字典管理API”的权威文档，覆盖字典类型与字典数据的全生命周期管理能力，包括：
- 字典类型：列表查询、详情获取、新增、修改、删除、刷新缓存、导出、选项选择等
- 字典数据：列表查询、详情获取、按类型查询、新增、修改、删除、导出、按类型统计等
- 字典标签、字典键值、字典排序、状态、样式属性、默认标识等字段的使用说明
- 字典缓存机制与实时更新策略
- 国际化支持与多语言处理机制
- 应用场景与最佳实践建议

## 项目结构
字典管理模块位于系统模块中，采用典型的分层架构：
- 控制器层：提供REST接口
- 业务层：定义服务接口与实现
- 数据访问层：MyBatis映射XML
- 领域模型：API领域对象
- 工具与常量：缓存键常量、缓存工具类
- 国际化：多语言消息资源

```mermaid
graph TB
subgraph "控制器层"
C1["SysDictTypeController"]
C2["SysDictDataController"]
end
subgraph "业务层"
S1["ISysDictTypeService"]
S2["ISysDictDataService"]
I1["SysDictTypeServiceImpl"]
I2["SysDictDataServiceImpl"]
end
subgraph "数据访问层"
M1["SysDictTypeMapper.xml"]
M2["SysDictDataMapper.xml"]
end
subgraph "领域模型"
D1["SysDictType"]
D2["SysDictData"]
end
subgraph "工具与常量"
U1["DictUtils"]
K1["Constants.SYS_DICT_KEY"]
end
subgraph "国际化"
L1["messages.properties"]
L2["messages_en.properties"]
L3["messages_zh.properties"]
end
C1 --> S1
C2 --> S2
S1 --> I1
S2 --> I2
I1 --> M1
I2 --> M2
I1 --> D1
I2 --> D2
I1 --> U1
I2 --> U1
U1 --> K1
C1 --> L1
C2 --> L1
```

图表来源
- [SysDictTypeController.java:30-120](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictTypeController.java#L30-L120)
- [SysDictDataController.java:34-142](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictDataController.java#L34-L142)
- [ISysDictTypeService.java:12-99](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysDictTypeService.java#L12-L99)
- [ISysDictDataService.java:11-61](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysDictDataService.java#L11-L61)
- [SysDictTypeServiceImpl.java:27-203](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDictTypeServiceImpl.java#L27-L203)
- [SysDictDataServiceImpl.java:16-112](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDictDataServiceImpl.java#L16-L112)
- [SysDictTypeMapper.xml:5-108](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysDictTypeMapper.xml#L5-L108)
- [SysDictDataMapper.xml:5-127](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysDictDataMapper.xml#L5-L127)
- [DictUtils.java:17-76](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/DictUtils.java#L17-L76)
- [Constants.java:123-124](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/Constants.java#L123-L124)
- [messages.properties:14-18](file://staitech-modules/staitech-system/src/main/resources/i18n/messages.properties#L14-L18)
- [messages_en.properties:14-18](file://staitech-modules/staitech-system/src/main/resources/i18n/messages_en.properties#L14-L18)
- [messages_zh.properties:14-18](file://staitech-modules/staitech-system/src/main/resources/i18n/messages_zh.properties#L14-L18)

章节来源
- [SysDictTypeController.java:30-120](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictTypeController.java#L30-L120)
- [SysDictDataController.java:34-142](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictDataController.java#L34-L142)

## 核心组件
- 控制器
  - 字典类型控制器：提供类型列表、详情、新增、修改、删除、刷新缓存、导出、选项选择等接口
  - 字典数据控制器：提供数据列表、详情、按类型查询、新增、修改、删除、导出、特殊业务查询等接口
- 服务接口与实现
  - 类型服务：分页查询、加载/清空/重置缓存、校验唯一性、新增/修改/删除等
  - 数据服务：分页查询、按类型查询、按键值取标签、新增/修改/删除等
- 数据访问
  - MyBatis XML映射类型与数据表的CRUD
- 工具与常量
  - 缓存工具：基于Redis的字典缓存读写与清理
  - 常量：统一的字典缓存键前缀
- 国际化
  - 多语言消息资源，支持导出标题等文案本地化

章节来源
- [ISysDictTypeService.java:12-99](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysDictTypeService.java#L12-L99)
- [ISysDictDataService.java:11-61](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysDictDataService.java#L11-L61)
- [SysDictTypeServiceImpl.java:27-203](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDictTypeServiceImpl.java#L27-L203)
- [SysDictDataServiceImpl.java:16-112](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDictDataServiceImpl.java#L16-L112)
- [DictUtils.java:17-76](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/DictUtils.java#L17-L76)
- [Constants.java:123-124](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/Constants.java#L123-L124)

## 架构总览
字典管理遵循“控制器-服务-数据访问-缓存”的分层设计，关键流程如下：
- 控制器接收请求，进行权限与参数校验
- 服务层执行业务逻辑，必要时访问缓存或数据库
- 数据访问层通过MyBatis执行SQL
- 缓存层通过Redis维护字典数据，提升读性能并保证写后一致性

```mermaid
sequenceDiagram
participant Client as "客户端"
participant TypeCtl as "SysDictTypeController"
participant TypeSvc as "ISysDictTypeService/SysDictTypeServiceImpl"
participant DictSvc as "ISysDictDataService/SysDictDataServiceImpl"
participant DictCache as "DictUtils"
participant Redis as "RedisService"
participant TypeMapper as "SysDictTypeMapper.xml"
participant DataMapper as "SysDictDataMapper.xml"
Client->>TypeCtl : GET /dict/type/list
TypeCtl->>TypeSvc : selectDictTypeList(...)
TypeSvc->>TypeMapper : selectDictTypeList(...)
TypeMapper-->>TypeSvc : List<SysDictType>
TypeSvc-->>TypeCtl : List<SysDictType>
TypeCtl-->>Client : 分页结果
Client->>TypeCtl : GET /dict/type/refreshCache
TypeCtl->>TypeSvc : resetDictCache()
TypeSvc->>TypeSvc : clearDictCache()
TypeSvc->>TypeSvc : loadingDictCache()
TypeSvc->>DataMapper : selectDictDataList(status=0)
DataMapper-->>TypeSvc : List<SysDictData>
TypeSvc->>DictCache : setDictCache(type, sorted)
DictCache->>Redis : setCacheObject(key, value)
TypeSvc-->>TypeCtl : 成功
TypeCtl-->>Client : 成功
```

图表来源
- [SysDictTypeController.java:35-109](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictTypeController.java#L35-L109)
- [SysDictTypeServiceImpl.java:125-151](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDictTypeServiceImpl.java#L125-L151)
- [SysDictDataMapper.xml:26-44](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysDictDataMapper.xml#L26-L44)
- [DictUtils.java:25-44](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/DictUtils.java#L25-L44)
- [Constants.java:123-124](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/Constants.java#L123-L124)

## 详细组件分析

### 字典类型管理
- 接口概览
  - 列表查询：GET /dict/type/list
  - 导出：POST /dict/type/export
  - 详情：GET /dict/type/{dictId}
  - 新增：POST /dict/type
  - 修改：PUT /dict/type
  - 删除：DELETE /dict/type/{dictIds}
  - 刷新缓存：DELETE /dict/type/refreshCache
  - 选项选择：GET /dict/type/optionselect
- 关键行为
  - 新增/修改前进行唯一性校验
  - 删除前检查是否存在关联数据，避免误删
  - 刷新缓存会清空并重新加载所有启用字典数据到缓存
- 权限控制
  - 列表、导出、查询：system:dict:list
  - 新增：system:dict:add
  - 修改：system:dict:edit
  - 删除：system:dict:remove

```mermaid
sequenceDiagram
participant Client as "客户端"
participant TypeCtl as "SysDictTypeController"
participant TypeSvc as "SysDictTypeServiceImpl"
participant DictCache as "DictUtils"
participant Redis as "RedisService"
participant TypeMapper as "SysDictTypeMapper.xml"
participant DataMapper as "SysDictDataMapper.xml"
Client->>TypeCtl : DELETE /dict/type/{ids}
TypeCtl->>TypeSvc : deleteDictTypeByIds(ids)
loop 对每个dictId
TypeSvc->>TypeSvc : selectDictTypeById(dictId)
TypeSvc->>DataMapper : countDictDataByType(dictType)
alt 存在关联数据
TypeSvc-->>TypeCtl : 抛出异常(不可删除)
else 可删除
TypeSvc->>TypeMapper : deleteDictTypeById(dictId)
TypeSvc->>DictCache : removeDictCache(dictType)
DictCache->>Redis : deleteObject(key)
end
end
TypeCtl-->>Client : 成功
```

图表来源
- [SysDictTypeController.java:92-98](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictTypeController.java#L92-L98)
- [SysDictTypeServiceImpl.java:111-121](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDictTypeServiceImpl.java#L111-L121)
- [SysDictTypeMapper.xml:63-72](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysDictTypeMapper.xml#L63-L72)
- [SysDictDataMapper.xml:62-64](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysDictDataDataMapper.xml#L62-L64)
- [DictUtils.java:51-54](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/DictUtils.java#L51-L54)

章节来源
- [SysDictTypeController.java:35-118](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictTypeController.java#L35-L118)
- [SysDictTypeServiceImpl.java:111-121](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDictTypeServiceImpl.java#L111-L121)
- [SysDictTypeMapper.xml:23-72](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysDictTypeMapper.xml#L23-L72)

### 字典数据管理
- 接口概览
  - 列表查询：GET /dict/data/list
  - 导出：POST /dict/data/export
  - 详情：GET /dict/data/{dictCode}
  - 按类型查询：GET /dict/data/type/{dictType}
  - 特殊查询：GET /dict/data/species、GET /dict/data/stainType
  - 新增：POST /dict/data
  - 修改：PUT /dict/data
  - 删除：DELETE /dict/data/{dictCodes}
- 关键行为
  - 按类型查询时优先从缓存读取，未命中则回源数据库并写入缓存
  - 新增/修改/删除后，针对对应类型的数据列表进行缓存更新
  - 支持按标签模糊查询、状态过滤
- 权限控制
  - 列表、导出、查询：system:dict:list
  - 新增：system:dict:add
  - 修改：system:dict:edit
  - 删除：system:dict:remove

```mermaid
sequenceDiagram
participant Client as "客户端"
participant DataCtl as "SysDictDataController"
participant DataSvc as "SysDictDataServiceImpl"
participant DictCache as "DictUtils"
participant Redis as "RedisService"
participant DataMapper as "SysDictDataMapper.xml"
Client->>DataCtl : GET /dict/data/type/{dictType}
DataCtl->>DataSvc : selectDictDataByType(dictType)
DataSvc->>DictCache : getDictCache(dictType)
alt 命中缓存
DictCache-->>DataSvc : List<SysDictData>
else 未命中
DataSvc->>DataMapper : selectDictDataByType(dictType)
DataMapper-->>DataSvc : List<SysDictData>
DataSvc->>DictCache : setDictCache(dictType, list)
DictCache->>Redis : setCacheObject(key, value)
end
DataSvc-->>DataCtl : List<SysDictData>
DataCtl-->>Client : 成功
```

图表来源
- [SysDictDataController.java:98-107](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictDataController.java#L98-L107)
- [SysDictDataServiceImpl.java:71-82](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDictDataServiceImpl.java#L71-L82)
- [SysDictTypeServiceImpl.java:71-82](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDictTypeServiceImpl.java#L71-L82)
- [DictUtils.java:36-44](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/DictUtils.java#L36-L44)

章节来源
- [SysDictDataController.java:71-140](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictDataController.java#L71-L140)
- [SysDictDataServiceImpl.java:71-110](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDictDataServiceImpl.java#L71-L110)
- [SysDictDataMapper.xml:47-55](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysDictDataMapper.xml#L47-L55)

### 字典模型与字段说明
- 字典类型（SysDictType）
  - 字段：dictId、dictName、dictType、status
  - 约束：dictType需满足正则规则；名称与类型长度限制
- 字典数据（SysDictData）
  - 字段：dictCode、dictSort、dictLabel、dictLabelEn、dictValue、dictType、cssClass、listClass、isDefault、status、filter、color
  - 约束：标签、键值、类型长度限制；默认值与状态枚举转换

```mermaid
classDiagram
class SysDictType {
+Long dictId
+String dictName
+String dictType
+String status
}
class SysDictData {
+Long dictCode
+Long dictSort
+String dictLabel
+String dictLabelEn
+String dictValue
+String dictType
+String cssClass
+String listClass
+String isDefault
+String status
+String filter
+String color
}
SysDictData --> SysDictType : "dictType 关联"
```

图表来源
- [SysDictType.java:19-103](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysDictType.java#L19-L103)
- [SysDictData.java:19-224](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysDictData.java#L19-L224)

章节来源
- [SysDictType.java:19-103](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysDictType.java#L19-L103)
- [SysDictData.java:19-224](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysDictData.java#L19-L224)

### 数据访问层（MyBatis）
- 类型映射
  - 列表查询：支持按名称、状态、类型模糊查询
  - 详情查询：按主键查询
  - 唯一性校验：按类型查询一条
  - 新增/修改/删除：按主键或主键集合
- 数据映射
  - 列表查询：支持按类型、标签模糊、状态过滤
  - 按类型查询：仅启用状态且按排序升序
  - 标签查询：按类型与键值返回标签
  - 统计：按类型统计数量
  - 更新：动态更新字段并设置更新时间

章节来源
- [SysDictTypeMapper.xml:23-85](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysDictTypeMapper.xml#L23-L85)
- [SysDictDataMapper.xml:31-125](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysDictDataMapper.xml#L31-L125)

## 依赖关系分析
- 控制器依赖服务接口，服务实现依赖Mapper与缓存工具
- 缓存工具依赖RedisService，RedisService依赖Redis
- 国际化消息用于导出标题与错误提示

```mermaid
graph LR
TypeCtl["SysDictTypeController"] --> TypeSvc["ISysDictTypeService"]
DataCtl["SysDictDataController"] --> DataSvc["ISysDictDataService"]
TypeSvc --> TypeImpl["SysDictTypeServiceImpl"]
DataSvc --> DataImpl["SysDictDataServiceImpl"]
TypeImpl --> TypeMapper["SysDictTypeMapper.xml"]
DataImpl --> DataMapper["SysDictDataMapper.xml"]
TypeImpl --> DictUtils["DictUtils"]
DataImpl --> DictUtils
DictUtils --> Redis["RedisService"]
TypeCtl --> Msg["messages.properties"]
DataCtl --> Msg
```

图表来源
- [SysDictTypeController.java:31-33](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictTypeController.java#L31-L33)
- [SysDictDataController.java:36-40](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictDataController.java#L36-L40)
- [SysDictTypeServiceImpl.java:28-33](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDictTypeServiceImpl.java#L28-L33)
- [SysDictDataServiceImpl.java:16-20](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDictDataServiceImpl.java#L16-L20)
- [DictUtils.java:17-28](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/DictUtils.java#L17-L28)

章节来源
- [SysDictTypeServiceImpl.java:28-33](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDictTypeServiceImpl.java#L28-L33)
- [SysDictDataServiceImpl.java:16-20](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDictDataServiceImpl.java#L16-L20)

## 性能与缓存策略
- 缓存命中流程
  - 读：按类型查询字典数据时，先查缓存，未命中再查数据库并写入缓存
  - 写：新增/修改/删除字典数据后，重新加载该类型的全部数据并写入缓存
  - 刷新：提供接口一键清空并重新加载所有启用字典数据
- 缓存键规范
  - 使用统一前缀“sys_dict:”拼接类型键
- 性能影响
  - 读多写少场景下，缓存显著降低数据库压力
  - 写操作后立即更新缓存，确保读写一致性

```mermaid
flowchart TD
Start(["开始"]) --> GetCache["读取缓存(sys_dict:type)"]
GetCache --> Hit{"命中?"}
Hit --> |是| ReturnCache["返回缓存数据"]
Hit --> |否| LoadDB["查询数据库(sys_dict_data)"]
LoadDB --> SaveCache["写入缓存(sys_dict:type)"]
SaveCache --> ReturnDB["返回数据库数据"]
ReturnCache --> End(["结束"])
ReturnDB --> End
```

图表来源
- [SysDictTypeServiceImpl.java:71-82](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDictTypeServiceImpl.java#L71-L82)
- [SysDictDataServiceImpl.java:82-92](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDictDataServiceImpl.java#L82-L92)
- [DictUtils.java:25-44](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/DictUtils.java#L25-L44)
- [Constants.java:123-124](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/Constants.java#L123-L124)

章节来源
- [SysDictTypeServiceImpl.java:125-151](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDictTypeServiceImpl.java#L125-L151)
- [SysDictDataServiceImpl.java:64-92](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDictDataServiceImpl.java#L64-L92)

## 故障排查指南
- 新增/修改失败（重复键）
  - 现象：返回唯一性校验错误
  - 处理：确认字典类型名称或类型键是否已存在
- 删除失败（已被使用）
  - 现象：抛出“已分配，不可删除”
  - 处理：先清理关联数据，再执行删除
- 缓存不一致
  - 现象：新增/修改后读取仍为旧值
  - 处理：调用“刷新字典缓存”接口或等待写后缓存更新
- 导出标题乱码
  - 现象：导出文件标题显示异常
  - 处理：确认国际化资源文件编码与浏览器编码一致

章节来源
- [SysDictTypeController.java:68-70](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictTypeController.java#L68-L70)
- [SysDictTypeServiceImpl.java:114-120](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDictTypeServiceImpl.java#L114-L120)
- [SysDictTypeServiceImpl.java:147-151](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDictTypeServiceImpl.java#L147-L151)
- [messages.properties:14-18](file://staitech-modules/staitech-system/src/main/resources/i18n/messages.properties#L14-L18)

## 结论
字典管理模块通过清晰的分层设计与完善的缓存策略，实现了对字典类型与数据的高效管理。其核心特性包括：
- 完整的CRUD与导出能力
- 基于Redis的高性能缓存与一致性保障
- 国际化支持与权限控制
- 易于扩展的业务查询（如按类型查询、特殊业务查询）

## 附录：API清单与字段说明

### 字典类型接口
- 列表查询
  - 方法：GET
  - 路径：/dict/type/list
  - 权限：system:dict:list
  - 查询参数：dictName、status、dictType、时间范围等
- 导出
  - 方法：POST
  - 路径：/dict/type/export
  - 权限：system:dict:export
- 详情
  - 方法：GET
  - 路径：/dict/type/{dictId}
  - 权限：system:dict:query
- 新增
  - 方法：POST
  - 路径：/dict/type
  - 权限：system:dict:add
  - 请求体：SysDictType
- 修改
  - 方法：PUT
  - 路径：/dict/type
  - 权限：system:dict:edit
  - 请求体：SysDictType
- 删除
  - 方法：DELETE
  - 路径：/dict/type/{dictIds}
  - 权限：system:dict:remove
- 刷新缓存
  - 方法：DELETE
  - 路径：/dict/type/refreshCache
  - 权限：system:dict:remove
- 选项选择
  - 方法：GET
  - 路径：/dict/type/optionselect
  - 返回：所有字典类型列表

章节来源
- [SysDictTypeController.java:35-118](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictTypeController.java#L35-L118)
- [SysDictTypeMapper.xml:23-46](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysDictTypeMapper.xml#L23-L46)

### 字典数据接口
- 列表查询
  - 方法：GET
  - 路径：/dict/data/list
  - 权限：system:dict:list
  - 查询参数：dictType、dictLabel、status
- 导出
  - 方法：POST
  - 路径：/dict/data/export
  - 权限：system:dict:export
- 详情
  - 方法：GET
  - 路径：/dict/data/{dictCode}
  - 权限：system:dict:query
- 按类型查询
  - 方法：GET
  - 路径：/dict/data/type/{dictType}
  - 权限：system:dict:query
- 特殊业务查询
  - 方法：GET
  - 路径：/dict/data/species
  - 路径：/dict/data/stainType
- 新增
  - 方法：POST
  - 路径：/dict/data
  - 权限：system:dict:add
  - 请求体：SysDictData
- 修改
  - 方法：PUT
  - 路径：/dict/data
  - 权限：system:dict:edit
  - 请求体：SysDictData
- 删除
  - 方法：DELETE
  - 路径：/dict/data/{dictCodes}
  - 权限：system:dict:remove

章节来源
- [SysDictDataController.java:71-140](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictDataController.java#L71-L140)
- [SysDictDataMapper.xml:31-60](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysDictDataMapper.xml#L31-L60)

### 字段说明（字典类型）
- dictId：主键
- dictName：类型名称
- dictType：类型键（字母开头，小写字母、数字、下划线）
- status：状态（0正常，1停用）

章节来源
- [SysDictType.java:43-86](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysDictType.java#L43-L86)
- [SysDictTypeMapper.xml:53-56](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysDictTypeMapper.xml#L53-L56)

### 字段说明（字典数据）
- dictCode：主键
- dictSort：排序
- dictLabel：标签
- dictLabelEn：英文标签
- dictValue：键值
- dictType：所属类型键
- cssClass：样式属性
- listClass：列表样式
- isDefault：是否默认（Y/N）
- status：状态（0正常，1停用）
- filter：过滤条件
- color：色值

章节来源
- [SysDictData.java:23-202](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysDictData.java#L23-L202)
- [SysDictDataMapper.xml:7-24](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysDictDataMapper.xml#L7-L24)

### 国际化与多语言
- 导出标题文案：DICT_DATA、DICT_TYPE
- 错误提示文案：ADD_DICT、UPDATE_DICT、ADD_UPDATE_DICT_ERROR
- 多语言资源：messages.properties、messages_en.properties、messages_zh.properties

章节来源
- [SysDictDataController.java:82-85](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictDataController.java#L82-L85)
- [SysDictTypeController.java:46-49](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictTypeController.java#L46-L49)
- [messages.properties:14-18](file://staitech-modules/staitech-system/src/main/resources/i18n/messages.properties#L14-L18)
- [messages_en.properties:14-18](file://staitech-modules/staitech-system/src/main/resources/i18n/messages_en.properties#L14-L18)
- [messages_zh.properties:14-18](file://staitech-modules/staitech-system/src/main/resources/i18n/messages_zh.properties#L14-L18)