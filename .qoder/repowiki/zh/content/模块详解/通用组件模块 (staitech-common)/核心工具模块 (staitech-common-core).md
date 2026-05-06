# 核心工具模块 (staitech-common-core)

<cite>
**本文引用的文件**
- [R.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java)
- [BaseController.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/controller/BaseController.java)
- [SecurityUtils.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java)
- [Constants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/Constants.java)
- [SecurityConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java)
- [UserConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/UserConstants.java)
- [CacheConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/CacheConstants.java)
- [BaseException.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/base/BaseException.java)
- [ServiceException.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/ServiceException.java)
- [NotLoginException.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/auth/NotLoginException.java)
- [NotPermissionException.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/auth/NotPermissionException.java)
- [AjaxResult.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/domain/AjaxResult.java)
- [TableDataInfo.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/page/TableDataInfo.java)
- [JwtUtils.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/JwtUtils.java)
- [SecurityContextHolder.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/context/SecurityContextHolder.java)
- [ServletUtils.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/ServletUtils.java)
- [DateUtils.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/DateUtils.java)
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
本文件面向“核心工具模块（staitech-common-core）”，系统性梳理并文档化以下关键能力：
- 统一响应包装类 R<T> 的设计理念与使用方法
- BaseController 基类的功能与继承关系
- SecurityUtils 安全工具类的用户信息获取、权限判断、加密解密等实用方法
- Constants 常量类中的系统常量定义（缓存、安全、用户等）
- 异常处理机制（自定义异常分类与使用场景）
- 具体的使用示例与最佳实践，帮助开发者正确使用这些核心工具类

## 项目结构
核心工具模块位于 common 子工程下，主要包含以下子包：
- domain：统一响应包装类 R<T> 及其配套的 AjaxResult、TableDataInfo
- web.controller：基础控制器 BaseController
- constant：系统常量（Constants、SecurityConstants、UserConstants、CacheConstants 等）
- exception：异常体系（BaseException、ServiceException、认证相关异常）
- utils：常用工具类（ServletUtils、DateUtils、JwtUtils 等）
- context：上下文持有器 SecurityContextHolder
- security 工具：SecurityUtils（安全工具类）

```mermaid
graph TB
subgraph "核心工具模块"
A["domain<br/>R<T>, AjaxResult, TableDataInfo"]
B["web.controller<br/>BaseController"]
C["constant<br/>Constants, SecurityConstants, UserConstants, CacheConstants"]
D["exception<br/>BaseException, ServiceException,<br/>NotLoginException, NotPermissionException"]
E["utils<br/>ServletUtils, DateUtils, JwtUtils"]
F["context<br/>SecurityContextHolder"]
G["security.utils<br/>SecurityUtils"]
end
G --> F
G --> E
B --> A
B --> E
B --> C
D --> A
E --> C
```

图表来源
- [R.java:1-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L1-L120)
- [BaseController.java:1-115](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/controller/BaseController.java#L1-L115)
- [SecurityUtils.java:1-163](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java#L1-L163)
- [Constants.java:1-152](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/Constants.java#L1-L152)
- [SecurityConstants.java:1-45](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java#L1-L45)
- [UserConstants.java:1-130](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/UserConstants.java#L1-L130)
- [CacheConstants.java:1-25](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/CacheConstants.java#L1-L25)
- [BaseException.java:1-80](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/base/BaseException.java#L1-L80)
- [ServiceException.java:1-73](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/ServiceException.java#L1-L73)
- [NotLoginException.java:1-17](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/auth/NotLoginException.java#L1-L17)
- [NotPermissionException.java:1-24](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/auth/NotPermissionException.java#L1-L24)
- [AjaxResult.java:1-163](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/domain/AjaxResult.java#L1-L163)
- [TableDataInfo.java:1-85](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/page/TableDataInfo.java#L1-L85)
- [JwtUtils.java:1-124](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/JwtUtils.java#L1-L124)
- [SecurityContextHolder.java:1-90](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/context/SecurityContextHolder.java#L1-L90)
- [ServletUtils.java:1-303](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/ServletUtils.java#L1-L303)
- [DateUtils.java:1-180](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/DateUtils.java#L1-L180)

章节来源
- [R.java:1-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L1-L120)
- [BaseController.java:1-115](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/controller/BaseController.java#L1-L115)

## 核心组件
本节聚焦四大核心组件：统一响应包装类 R<T>、基础控制器 BaseController、安全工具类 SecurityUtils、常量类 Constants。

- 统一响应包装类 R<T>：提供统一的响应结构（状态码、消息、数据），支持成功/失败的多种便捷构造方式，并可选地携带加密标记字段，便于配合响应加密注解使用。
- 基础控制器 BaseController：封装分页初始化、清理、分页表格数据组装、通用 AjaxResult 返回等通用逻辑，减少重复代码。
- 安全工具类 SecurityUtils：提供用户ID/名称/角色/组织ID获取、Token解析与前缀裁剪、管理员判定、密码加密与匹配等能力，底层依赖 SecurityContextHolder 与 ServletUtils。
- 常量类 Constants：集中定义字符集、HTTP协议、分页参数键、验证码键前缀、定时任务白名单/黑名单关键字、删除标记、用户/角色/组织字段键等通用常量。

章节来源
- [R.java:1-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L1-L120)
- [BaseController.java:1-115](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/controller/BaseController.java#L1-L115)
- [SecurityUtils.java:1-163](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java#L1-L163)
- [Constants.java:1-152](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/Constants.java#L1-L152)

## 架构总览
统一响应与控制器层、安全工具层、常量与工具层协同工作，形成清晰的职责边界与调用关系。

```mermaid
graph TB
Client["客户端/调用方"]
Ctrl["BaseController<br/>分页与AjaxResult"]
Resp["R<T><br/>统一响应"]
Ajax["AjaxResult<br/>轻量Ajax响应"]
Sec["SecurityUtils<br/>用户/权限/加密"]
Ctx["SecurityContextHolder<br/>线程上下文"]
Utils["ServletUtils/DateUtils/JwtUtils<br/>工具类"]
Const["Constants/SecurityConstants/UserConstants/CacheConstants<br/>常量"]
Client --> Ctrl
Ctrl --> Ajax
Ajax --> Resp
Sec --> Ctx
Sec --> Utils
Ctrl --> Const
Resp --> Const
```

图表来源
- [BaseController.java:1-115](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/controller/BaseController.java#L1-L115)
- [R.java:1-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L1-L120)
- [AjaxResult.java:1-163](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/domain/AjaxResult.java#L1-L163)
- [SecurityUtils.java:1-163](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java#L1-L163)
- [SecurityContextHolder.java:1-90](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/context/SecurityContextHolder.java#L1-L90)
- [ServletUtils.java:1-303](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/ServletUtils.java#L1-L303)
- [DateUtils.java:1-180](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/DateUtils.java#L1-L180)
- [Constants.java:1-152](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/Constants.java#L1-L152)
- [SecurityConstants.java:1-45](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java#L1-L45)
- [UserConstants.java:1-130](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/UserConstants.java#L1-L130)
- [CacheConstants.java:1-25](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/CacheConstants.java#L1-L25)

## 详细组件分析

### 统一响应包装类 R<T> 设计与使用
- 设计理念
  - 统一对外响应结构，便于前端与网关统一处理
  - 支持泛型数据承载，便于强类型返回
  - 提供静态工厂方法快速构建成功/失败响应
  - 可选的加密标记字段，配合响应加密注解使用
- 关键字段
  - code：状态码（继承自 Constants.SUCCESS/FAIL）
  - msg：消息
  - data：数据
  - encrypt：加密标记
- 常用构造
  - 成功：ok()、ok(data)、ok(data, msg)
  - 失败：fail()、fail(msg)、fail(data)、fail(data, msg)、fail(code, msg)
- 使用建议
  - 控制器层优先使用 R<T> 作为统一返回
  - 与 BaseController 的 toAjax、getDataTable 协作，提升一致性

```mermaid
classDiagram
class R_T_ {
+int code
+String msg
+T data
+String encrypt
+ok() R_T_
+ok(data) R_T_
+ok(data,msg) R_T_
+fail() R_T_
+fail(msg) R_T_
+fail(data) R_T_
+fail(data,msg) R_T_
+fail(code,msg) R_T_
}
class Constants {
+SUCCESS : int
+FAIL : int
}
R_T_ --> Constants : "使用常量"
```

图表来源
- [R.java:1-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L1-L120)
- [Constants.java:1-152](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/Constants.java#L1-L152)

章节来源
- [R.java:1-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L1-L120)
- [Constants.java:1-152](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/Constants.java#L1-L152)

### BaseController 基类功能与继承关系
- 功能要点
  - initBinder：自动将前端传入的日期字符串解析为 Date 类型
  - startPage/clearPage：与分页工具协作，设置/清理分页上下文
  - getDataTable：将列表封装为 TableDataInfo，包含总数、行数据、状态码与消息
  - toAjax：根据影响行数或布尔结果返回 AjaxResult
  - success/error：返回 AjaxResult 的快捷方法
- 继承关系
  - 业务控制器继承 BaseController，即可复用上述通用能力
  - 与 AjaxResult、TableDataInfo、PageUtils、DateUtils 等协作

```mermaid
classDiagram
class BaseController {
+initBinder(binder)
+startPage()
+clearPage()
+getDataTable(list) TableDataInfo
+toAjax(rows) AjaxResult
+toAjax(result) AjaxResult
+success() AjaxResult
+error() AjaxResult
+success(msg) AjaxResult
+error(msg) AjaxResult
}
class AjaxResult
class TableDataInfo
BaseController --> AjaxResult : "返回"
BaseController --> TableDataInfo : "封装分页"
```

图表来源
- [BaseController.java:1-115](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/controller/BaseController.java#L1-L115)
- [AjaxResult.java:1-163](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/domain/AjaxResult.java#L1-L163)
- [TableDataInfo.java:1-85](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/page/TableDataInfo.java#L1-L85)

章节来源
- [BaseController.java:1-115](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/controller/BaseController.java#L1-L115)
- [AjaxResult.java:1-163](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/domain/AjaxResult.java#L1-L163)
- [TableDataInfo.java:1-85](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/page/TableDataInfo.java#L1-L85)

### SecurityUtils 安全工具类方法详解
- 用户信息获取
  - getUserId/getUsername：从线程上下文或登录用户对象获取
  - getOrganizationId：从登录用户对象获取组织ID
  - getRoles：获取登录用户的角色集合
  - getLoginUser：从上下文获取登录用户对象
- Token 处理
  - getToken()/getToken(request)：从请求头获取 Token
  - replaceTokenPrefix：裁剪 Token 前缀（如“Bearer ”）
- 权限与角色
  - isOrgAdmin：判断是否组织管理员（依据角色级别）
  - isAdmin(userId)：判断是否超级管理员
- 加密与校验
  - encryptPassword：使用 BCrypt 加密密码
  - matchesPassword：校验原始密码与加密密码
- 底层支撑
  - 依赖 SecurityContextHolder（线程上下文）、TokenConstants、SecurityConstants、ServletUtils、StringUtils

```mermaid
sequenceDiagram
participant C as "调用方"
participant SU as "SecurityUtils"
participant SC as "SecurityContextHolder"
participant S as "ServletUtils"
C->>SU : "getUserId()"
SU->>SC : "getUserId()"
alt 上下文为空
SU->>SU : "getLoginUser()"
SU-->>C : "返回用户ID"
else 上下文存在
SU-->>C : "返回上下文中的用户ID"
end
C->>SU : "getToken()"
SU->>S : "getRequest()"
SU-->>C : "返回Token已裁剪前缀"
```

图表来源
- [SecurityUtils.java:1-163](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java#L1-L163)
- [SecurityContextHolder.java:1-90](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/context/SecurityContextHolder.java#L1-L90)
- [ServletUtils.java:1-303](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/ServletUtils.java#L1-L303)

章节来源
- [SecurityUtils.java:1-163](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java#L1-L163)
- [SecurityContextHolder.java:1-90](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/context/SecurityContextHolder.java#L1-L90)
- [ServletUtils.java:1-303](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/ServletUtils.java#L1-L303)

### Constants 常量类与相关常量
- 字符集与协议：UTF-8、HTTP/HTTPS
- 业务状态：登录成功/失败状态码与文案
- 分页参数键：pageNum、pageSize、orderByColumn、isAsc
- 缓存键前缀：验证码、系统配置、字典、资源路径前缀
- 定时任务：白名单包与禁止关键字
- 删除标记：正常/删除
- 用户/角色/组织字段键：用于跨模块约定

章节来源
- [Constants.java:1-152](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/Constants.java#L1-L152)
- [SecurityConstants.java:1-45](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java#L1-L45)
- [UserConstants.java:1-130](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/UserConstants.java#L1-L130)
- [CacheConstants.java:1-25](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/CacheConstants.java#L1-L25)

### 异常处理机制与分类
- 基础异常 BaseException：提供模块、错误码、参数、默认消息等字段，便于国际化与统一处理
- 业务异常 ServiceException：提供 code/message/detailMessage，适合业务层面抛出
- 认证相关异常：
  - NotLoginException：未登录
  - NotPermissionException：权限不足（支持单个权限或权限数组）
- 使用建议
  - 控制器/服务层捕获具体异常，转换为统一响应（R<T>/AjaxResult）
  - 在全局异常处理器中对 ServiceException/NotLoginException/NotPermissionException 进行差异化处理

```mermaid
classDiagram
class BaseException {
+String module
+String code
+Object[] args
+String defaultMessage
}
class ServiceException {
+Integer code
+String message
+String detailMessage
}
class NotLoginException
class NotPermissionException
ServiceException --|> RuntimeException
NotLoginException --|> RuntimeException
NotPermissionException --|> RuntimeException
```

图表来源
- [BaseException.java:1-80](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/base/BaseException.java#L1-L80)
- [ServiceException.java:1-73](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/ServiceException.java#L1-L73)
- [NotLoginException.java:1-17](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/auth/NotLoginException.java#L1-L17)
- [NotPermissionException.java:1-24](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/auth/NotPermissionException.java#L1-L24)

章节来源
- [BaseException.java:1-80](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/base/BaseException.java#L1-L80)
- [ServiceException.java:1-73](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/ServiceException.java#L1-L73)
- [NotLoginException.java:1-17](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/auth/NotLoginException.java#L1-L17)
- [NotPermissionException.java:1-24](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/auth/NotPermissionException.java#L1-L24)

## 依赖分析
- 组件耦合
  - BaseController 依赖 AjaxResult、TableDataInfo、PageUtils、DateUtils、HttpStatus
  - R<T> 依赖 Constants、AjaxResult（在某些场景下）
  - SecurityUtils 依赖 SecurityContextHolder、ServletUtils、TokenConstants、SecurityConstants、BCryptPasswordEncoder
  - ServletUtils 依赖 Constants、R<T>、HttpHeaders、JSON、Mono 等
  - JwtUtils 依赖 SecurityConstants、TokenConstants、Convert、io.jsonwebtoken
- 外部依赖
  - Spring Web/MVC、Reactor、FastJSON2、Apache Commons Lang3/Collection4、TransmittableThreadLocal

```mermaid
graph LR
BC["BaseController"] --> AR["AjaxResult"]
BC --> TDI["TableDataInfo"]
BC --> DU["DateUtils"]
BC --> HS["HttpStatus"]
R["R<T>"] --> CO["Constants"]
R --> AR
SU["SecurityUtils"] --> SCH["SecurityContextHolder"]
SU --> SEV["ServletUtils"]
SU --> TKC["TokenConstants"]
SU --> SCO["SecurityConstants"]
SEV --> CO
SEV --> R
JW["JwtUtils"] --> SCO
JW --> TKC
```

图表来源
- [BaseController.java:1-115](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/controller/BaseController.java#L1-L115)
- [R.java:1-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L1-L120)
- [AjaxResult.java:1-163](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/domain/AjaxResult.java#L1-L163)
- [TableDataInfo.java:1-85](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/page/TableDataInfo.java#L1-L85)
- [SecurityUtils.java:1-163](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java#L1-L163)
- [SecurityContextHolder.java:1-90](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/context/SecurityContextHolder.java#L1-L90)
- [ServletUtils.java:1-303](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/ServletUtils.java#L1-L303)
- [JwtUtils.java:1-124](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/JwtUtils.java#L1-L124)
- [Constants.java:1-152](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/Constants.java#L1-L152)
- [SecurityConstants.java:1-45](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java#L1-L45)

章节来源
- [BaseController.java:1-115](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/controller/BaseController.java#L1-L115)
- [R.java:1-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L1-L120)
- [SecurityUtils.java:1-163](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java#L1-L163)
- [ServletUtils.java:1-303](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/ServletUtils.java#L1-L303)
- [JwtUtils.java:1-124](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/JwtUtils.java#L1-L124)

## 性能考虑
- 线程上下文传递
  - 使用 TransmittableThreadLocal 保证多线程/异步场景下的上下文透传，避免重复获取与解析
- 分页与统计
  - BaseController 中使用 PageInfo 计算总数，注意大数据量时的内存与性能开销，必要时采用游标分页或服务端分页优化
- 响应序列化
  - 统一使用 R<T> 包装，结合 JSON 序列化策略，避免频繁创建临时对象
- 加密成本
  - BCrypt 加密适用于密码存储，不建议在高频读取场景重复加密；登录时一次性加密并缓存 Token

## 故障排查指南
- Token 无效或被截断
  - 检查请求头是否包含正确的前缀，使用 replaceTokenPrefix 裁剪后再解析
  - 确认网关/拦截器已将 Token 注入 SecurityContextHolder
- 用户信息为空
  - 确保 HeaderInterceptor 已将用户信息写入上下文；若为空，检查登录流程与拦截器顺序
- 分页数据异常
  - 确认 startPage/clearPage 的调用时机；避免跨线程误用分页上下文
- Ajax 与 JSON 响应混用
  - 使用 ServletUtils.isAjaxRequest 判断请求类型，确保统一的 JSON 响应格式
- 密码校验失败
  - 确认使用 matchesPassword 进行比对，避免直接比较明文

章节来源
- [SecurityUtils.java:1-163](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java#L1-L163)
- [SecurityContextHolder.java:1-90](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/context/SecurityContextHolder.java#L1-L90)
- [ServletUtils.java:1-303](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/ServletUtils.java#L1-L303)
- [BaseController.java:1-115](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/controller/BaseController.java#L1-L115)

## 结论
核心工具模块通过统一响应、基础控制器、安全工具与常量体系，提供了高内聚、低耦合的基础设施能力。遵循本文的最佳实践与使用建议，可在保证一致性的同时提升开发效率与系统稳定性。

## 附录
- 最佳实践清单
  - 控制器统一返回 R<T> 或 AjaxResult
  - 使用 BaseController 处理分页与通用返回
  - 通过 SecurityUtils 获取用户信息与执行权限判断
  - 将 Token 与用户信息注入 SecurityContextHolder，避免重复解析
  - 业务异常使用 ServiceException，认证异常使用 NotLoginException/NotPermissionException
  - 使用 Constants/SecurityConstants/UserConstants/CacheConstants 统一管理常量