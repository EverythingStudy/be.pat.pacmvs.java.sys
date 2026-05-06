# 通知公告API

<cite>
**本文引用的文件**
- [SysNoticeController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysNoticeController.java)
- [ISysNoticeService.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysNoticeService.java)
- [SysNoticeServiceImpl.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysNoticeServiceImpl.java)
- [SysNoticeMapper.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/SysNoticeMapper.java)
- [SysNoticeMapper.xml](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysNoticeMapper.xml)
- [SysNotice.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysNotice.java)
- [BaseController.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/controller/BaseController.java)
- [BaseEntity.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/domain/BaseEntity.java)
- [messages_zh.properties](file://staitech-modules/staitech-system/src/main/resources/i18n/messages_zh.properties)
- [bootstrap.yml](file://staitech-modules/staitech-system/src/main/resources/bootstrap.yml)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能与扩展性](#性能与扩展性)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录：接口清单与字段说明](#附录接口清单与字段说明)

## 简介
本文件为“通知公告”模块的API接口文档，覆盖公告列表查询、公告详情获取、公告新增、公告修改、公告删除等管理接口，并对公告发布流程、状态管理、字段约束、权限控制、分页与返回结构进行统一说明。同时补充公告在系统中的展示位置与推送机制的通用说明，帮助前后端协同开发与联调。

## 项目结构
通知公告模块位于系统子模块中，采用经典的分层架构：控制器层负责HTTP接口暴露与权限校验；服务层封装业务逻辑；持久层通过MyBatis映射数据库表；领域模型承载实体属性与校验规则。

```mermaid
graph TB
subgraph "系统模块"
C["SysNoticeController<br/>REST接口"]
S["ISysNoticeService<br/>服务接口"]
SI["SysNoticeServiceImpl<br/>服务实现"]
M["SysNoticeMapper<br/>Mapper接口"]
XML["SysNoticeMapper.xml<br/>SQL映射"]
E["SysNotice<br/>领域模型"]
B["BaseController<br/>分页与响应工具"]
BE["BaseEntity<br/>通用字段"]
end
C --> S
S --> SI
SI --> M
M --> XML
SI --> E
C --> B
E --> BE
```

**图表来源**
- [SysNoticeController.java:31-99](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysNoticeController.java#L31-L99)
- [ISysNoticeService.java:11-60](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysNoticeService.java#L11-L60)
- [SysNoticeServiceImpl.java:15-91](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysNoticeServiceImpl.java#L15-L91)
- [SysNoticeMapper.java:11-60](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/SysNoticeMapper.java#L11-L60)
- [SysNoticeMapper.xml:1-89](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysNoticeMapper.xml#L1-L89)
- [SysNotice.java:18-105](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysNotice.java#L18-L105)
- [BaseController.java:23-114](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/controller/BaseController.java#L23-L114)
- [BaseEntity.java:18-127](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/domain/BaseEntity.java#L18-L127)

**章节来源**
- [SysNoticeController.java:31-99](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysNoticeController.java#L31-L99)
- [bootstrap.yml:1-40](file://staitech-modules/staitech-system/src/main/resources/bootstrap.yml#L1-L40)

## 核心组件
- 控制器层：SysNoticeController 提供REST接口，负责权限校验、分页、入参绑定与返回封装。
- 服务层：ISysNoticeService 定义公告CRUD与批量删除能力；SysNoticeServiceImpl 实现具体逻辑。
- 持久层：SysNoticeMapper 接口声明方法；SysNoticeMapper.xml 定义SQL映射与条件拼接。
- 领域模型：SysNotice 承载公告字段与校验规则；继承 BaseEntity，具备创建/更新时间与操作人等通用字段。
- 基础设施：BaseController 提供分页与统一响应；国际化消息用于字段校验提示。

**章节来源**
- [ISysNoticeService.java:11-60](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysNoticeService.java#L11-L60)
- [SysNoticeServiceImpl.java:15-91](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysNoticeServiceImpl.java#L15-L91)
- [SysNoticeMapper.java:11-60](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/SysNoticeMapper.java#L11-L60)
- [SysNoticeMapper.xml:1-89](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysNoticeMapper.xml#L1-L89)
- [SysNotice.java:18-105](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysNotice.java#L18-L105)
- [BaseController.java:23-114](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/controller/BaseController.java#L23-L114)
- [BaseEntity.java:18-127](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/domain/BaseEntity.java#L18-L127)

## 架构总览
通知公告模块遵循“控制器-服务-持久层-数据模型”的分层设计，接口通过权限注解进行访问控制，服务层调用Mapper执行数据库操作，返回统一的AjaxResult或TableDataInfo结构。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Ctrl as "SysNoticeController"
participant Svc as "ISysNoticeService"
participant Impl as "SysNoticeServiceImpl"
participant Mapper as "SysNoticeMapper"
participant XML as "SysNoticeMapper.xml"
Client->>Ctrl : 调用REST接口
Ctrl->>Svc : 转发业务请求
Svc->>Impl : 调用实现
Impl->>Mapper : 执行SQL映射
Mapper->>XML : 解析SQL与条件
XML-->>Mapper : 返回结果集
Mapper-->>Impl : 返回影响行数/实体
Impl-->>Svc : 返回结果
Svc-->>Ctrl : 返回结果
Ctrl-->>Client : 统一响应
```

**图表来源**
- [SysNoticeController.java:31-99](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysNoticeController.java#L31-L99)
- [ISysNoticeService.java:11-60](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysNoticeService.java#L11-L60)
- [SysNoticeServiceImpl.java:15-91](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysNoticeServiceImpl.java#L15-L91)
- [SysNoticeMapper.java:11-60](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/SysNoticeMapper.java#L11-L60)
- [SysNoticeMapper.xml:1-89](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysNoticeMapper.xml#L1-L89)

## 详细组件分析

### 控制器层：SysNoticeController
- 接口路径前缀：/notice
- 权限注解：
  - 列表查询：system:notice:list
  - 详情查询：system:notice:query
  - 新增：system:notice:add
  - 修改：system:notice:edit
  - 删除：system:notice:remove
- 分页与响应：
  - 使用 BaseController.startPage() 进行分页初始化
  - 使用 BaseController.getDataTable(...) 包装分页结果
  - 使用 BaseController.toAjax(...) 统一封装影响行数

关键接口行为：
- GET /notice/list：分页查询公告列表，支持按标题、类型、创建人过滤
- GET /notice/{noticeId}：根据ID获取公告详情
- POST /notice：新增公告，自动填充创建人ID
- PUT /notice：修改公告，自动填充更新人ID与更新时间
- DELETE /notice/{noticeIds}：批量删除公告

**章节来源**
- [SysNoticeController.java:31-99](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysNoticeController.java#L31-L99)
- [BaseController.java:23-114](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/controller/BaseController.java#L23-L114)

### 服务层：ISysNoticeService 与 SysNoticeServiceImpl
- ISysNoticeService 定义：
  - selectNoticeById(Long)
  - selectNoticeList(SysNotice)
  - insertNotice(SysNotice)
  - updateNotice(SysNotice)
  - deleteNoticeById(Long)
  - deleteNoticeByIds(Long[])
- SysNoticeServiceImpl 实现：
  - 直接委托给 SysNoticeMapper 对应方法
  - 保持事务边界由上层框架或调用方控制

**章节来源**
- [ISysNoticeService.java:11-60](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysNoticeService.java#L11-L60)
- [SysNoticeServiceImpl.java:15-91](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysNoticeServiceImpl.java#L15-L91)

### 持久层：SysNoticeMapper 与 SysNoticeMapper.xml
- Mapper接口方法与XML映射一一对应，支持：
  - 按ID查询
  - 列表查询（模糊匹配标题、精确匹配类型、模糊匹配创建人）
  - 新增（可选字段插入）
  - 更新（动态SET，仅更新非空字段）
  - 删除（单条与批量）

SQL特性：
- 动态SQL：通过 <if test="..."> 条件拼接查询与更新
- 字段选择：notice_content 使用 CAST 转换为字符类型以便前端处理
- 批量删除：使用 foreach 遍历数组

**章节来源**
- [SysNoticeMapper.java:11-60](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/SysNoticeMapper.java#L11-L60)
- [SysNoticeMapper.xml:1-89](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysNoticeMapper.xml#L1-L89)

### 领域模型：SysNotice
- 字段定义与约束：
  - noticeId：公告ID（主键）
  - noticeTitle：公告标题（必填，长度限制，XSS过滤）
  - noticeType：公告类型（1通知 2公告）
  - noticeContent：公告内容（文本）
  - status：公告状态（0正常 1关闭）
  - 继承 BaseEntity：createBy、createTime、updateBy、updateTime、remark
- 国际化校验消息：
  - 标题必填、长度、XSS校验错误提示来自国际化资源文件

**章节来源**
- [SysNotice.java:18-105](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysNotice.java#L18-L105)
- [BaseEntity.java:18-127](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/domain/BaseEntity.java#L18-L127)
- [messages_zh.properties:126-135](file://staitech-modules/staitech-system/src/main/resources/i18n/messages_zh.properties#L126-L135)

## 依赖关系分析

```mermaid
classDiagram
class SysNoticeController {
+list(notice)
+getInfo(noticeId)
+add(notice)
+edit(notice)
+remove(noticeIds)
}
class ISysNoticeService {
+selectNoticeById(noticeId)
+selectNoticeList(notice)
+insertNotice(notice)
+updateNotice(notice)
+deleteNoticeById(noticeId)
+deleteNoticeByIds(noticeIds)
}
class SysNoticeServiceImpl {
-noticeMapper
+selectNoticeById(...)
+selectNoticeList(...)
+insertNotice(...)
+updateNotice(...)
+deleteNoticeById(...)
+deleteNoticeByIds(...)
}
class SysNoticeMapper {
+selectNoticeById(noticeId)
+selectNoticeList(notice)
+insertNotice(notice)
+updateNotice(notice)
+deleteNoticeById(noticeId)
+deleteNoticeByIds(noticeIds)
}
class SysNotice {
+noticeId
+noticeTitle
+noticeType
+noticeContent
+status
}
SysNoticeController --> ISysNoticeService : "依赖"
ISysNoticeService <|.. SysNoticeServiceImpl : "实现"
SysNoticeServiceImpl --> SysNoticeMapper : "调用"
SysNoticeController --> SysNotice : "参数/返回"
```

**图表来源**
- [SysNoticeController.java:31-99](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysNoticeController.java#L31-L99)
- [ISysNoticeService.java:11-60](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysNoticeService.java#L11-L60)
- [SysNoticeServiceImpl.java:15-91](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysNoticeServiceImpl.java#L15-L91)
- [SysNoticeMapper.java:11-60](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/SysNoticeMapper.java#L11-L60)
- [SysNotice.java:18-105](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysNotice.java#L18-L105)

**章节来源**
- [SysNoticeController.java:31-99](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysNoticeController.java#L31-L99)
- [ISysNoticeService.java:11-60](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysNoticeService.java#L11-L60)
- [SysNoticeServiceImpl.java:15-91](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysNoticeServiceImpl.java#L15-L91)
- [SysNoticeMapper.java:11-60](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/SysNoticeMapper.java#L11-L60)
- [SysNotice.java:18-105](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysNotice.java#L18-L105)

## 性能与扩展性
- 分页与大数据量
  - 控制器已集成分页初始化与总数统计，建议前端传入合理的分页参数，避免一次性加载过多数据。
- SQL优化
  - 列表查询支持按标题、类型、创建人过滤，建议在相关字段建立索引以提升查询效率。
- 动态SQL
  - 更新与新增均采用动态字段，避免冗余写入，减少IO开销。
- 可扩展点
  - 若需支持公告优先级、发布时间控制、阅读统计与推送，可在现有模型基础上扩展字段与接口，保持与当前分层一致。

[本节为通用建议，不直接分析具体文件]

## 故障排查指南
- 参数校验失败
  - 标题为空、超长或包含脚本字符会触发国际化校验错误，请检查请求体字段与长度限制。
- 权限不足
  - 缺少 system:notice:* 权限会导致接口返回无权限，请确认用户角色是否包含相应权限。
- 分页异常
  - 若未正确分页或总数统计异常，检查 BaseController 的分页初始化与总数赋值逻辑。
- 数据库异常
  - 若新增/更新失败，检查 SysNoticeMapper.xml 中的动态SQL条件与字段映射是否正确。

**章节来源**
- [messages_zh.properties:126-135](file://staitech-modules/staitech-system/src/main/resources/i18n/messages_zh.properties#L126-L135)
- [SysNoticeController.java:42-98](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysNoticeController.java#L42-L98)
- [BaseController.java:43-65](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/controller/BaseController.java#L43-L65)
- [SysNoticeMapper.xml:30-76](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysNoticeMapper.xml#L30-L76)

## 结论
通知公告模块提供了完善的公告管理接口，具备标准的分页、权限控制与统一响应结构。当前实现聚焦于基础CRUD与状态字段，若需引入优先级、发布时间、阅读统计与推送机制，可在现有模型上平滑扩展，保持接口与分层的一致性。

[本节为总结性内容，不直接分析具体文件]

## 附录：接口清单与字段说明

### 接口清单
- GET /notice/list
  - 权限：system:notice:list
  - 功能：分页查询公告列表
  - 支持过滤：noticeTitle（模糊）、noticeType（精确）、createBy（模糊）
  - 返回：TableDataInfo（rows、total、code、msg）
- GET /notice/{noticeId}
  - 权限：system:notice:query
  - 功能：获取公告详情
  - 返回：AjaxResult（data为SysNotice）
- POST /notice
  - 权限：system:notice:add
  - 功能：新增公告
  - 入参：SysNotice（除ID外）
  - 自动填充：createBy（当前登录用户ID）、createTime（当前时间）
  - 返回：AjaxResult（成功/失败）
- PUT /notice
  - 权限：system:notice:edit
  - 功能：修改公告
  - 入参：SysNotice（含noticeId）
  - 自动填充：updateBy（当前登录用户ID）、updateTime（当前时间）
  - 返回：AjaxResult（成功/失败）
- DELETE /notice/{noticeIds}
  - 权限：system:notice:remove
  - 功能：批量删除公告
  - 入参：路径参数 noticeIds（Long数组）
  - 返回：AjaxResult（成功/失败）

**章节来源**
- [SysNoticeController.java:31-99](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysNoticeController.java#L31-L99)
- [BaseController.java:43-75](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/controller/BaseController.java#L43-L75)

### 字段说明
- noticeId：公告ID（Long）
- noticeTitle：公告标题（String，必填，长度限制，XSS过滤）
- noticeType：公告类型（String，1通知 2公告）
- noticeContent：公告内容（String）
- status：公告状态（String，0正常 1关闭）
- createBy/updateBy：创建/更新人ID（Long）
- createTime/updateTime：创建/更新时间（Date）
- remark：备注（String）

**章节来源**
- [SysNotice.java:18-105](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysNotice.java#L18-L105)
- [BaseEntity.java:18-127](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/domain/BaseEntity.java#L18-L127)
- [messages_zh.properties:126-135](file://staitech-modules/staitech-system/src/main/resources/i18n/messages_zh.properties#L126-L135)

### 发布流程与状态管理
- 发布流程（建议）
  - 新增公告：填写标题、类型、内容与状态（默认0正常），提交后进入待发布状态
  - 审核与发布：管理员审核后将状态置为0正常，系统即可对外展示
  - 关闭公告：将状态置为1关闭，停止对外展示
- 状态字段
  - status：0正常 1关闭
- 优先级与发布时间（扩展建议）
  - 可新增 priority（整型，数值越大优先级越高）与 publishTime（发布时间）字段，配合排序与定时任务实现精准投放
- 阅读统计与推送（扩展建议）
  - 可新增阅读人数统计字段与推送策略配置，结合消息队列或定时任务实现多渠道推送

[本节为概念性说明，不直接分析具体文件]