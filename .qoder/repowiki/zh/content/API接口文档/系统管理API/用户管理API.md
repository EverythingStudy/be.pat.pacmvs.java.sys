# 用户管理API

<cite>
**本文引用的文件**
- [SysUserController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java)
- [ISysUserService.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysUserService.java)
- [SysUser.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysUser.java)
- [UserListQeuryIn.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/UserListQeuryIn.java)
- [UserAddIn.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/UserAddIn.java)
- [UserUpdateIn.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/UserUpdateIn.java)
- [DeleteUserReq.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/DeleteUserReq.java)
- [ResetPwdIn.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/ResetPwdIn.java)
- [PassWordUpdateIn.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/PassWordUpdateIn.java)
- [ChangeStatusIn.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/ChangeStatusIn.java)
- [R.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java)
- [BaseController.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/controller/BaseController.java)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细接口文档](#详细接口文档)
6. [依赖关系分析](#依赖关系分析)
7. [性能与分页特性](#性能与分页特性)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)

## 简介
本文件为“用户管理模块”的完整API接口文档，覆盖用户CRUD、列表查询、详情获取、密码重置、状态变更、密码修改以及批量删除等能力。文档详细说明每个接口的HTTP方法、URL路径、请求参数、响应格式与状态码，并提供分页查询、条件筛选、排序字段的使用方法，同时记录权限校验与业务约束（例如禁止删除当前登录用户），并给出批量操作与数据校验规则的使用指南。

## 项目结构
用户管理API位于系统模块中，控制器负责对外暴露REST接口，服务层封装业务逻辑，领域模型承载用户实体与输入输出对象，统一响应体封装在公共模块中。

```mermaid
graph TB
subgraph "系统模块"
C["SysUserController<br/>控制器"]
S["ISysUserService<br/>服务接口"]
end
subgraph "API领域模型"
U["SysUser<br/>用户实体"]
end
subgraph "输入输出对象"
Q["UserListQeuryIn<br/>列表查询入参"]
A["UserAddIn<br/>新增入参"]
E["UserUpdateIn<br/>修改入参"]
D["DeleteUserReq<br/>删除入参"]
Rst["ResetPwdIn<br/>重置密码入参"]
P["PassWordUpdateIn<br/>修改密码入参"]
Cst["ChangeStatusIn<br/>状态变更入参"]
end
subgraph "公共响应"
R["R<T><br/>统一响应体"]
end
C --> S
C --> R
S --> U
C --> Q
C --> A
C --> E
C --> D
C --> Rst
C --> P
C --> Cst
```

图表来源
- [SysUserController.java:1-289](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L1-L289)
- [ISysUserService.java:1-335](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysUserService.java#L1-L335)
- [SysUser.java:1-551](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysUser.java#L1-L551)
- [UserListQeuryIn.java:1-44](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/UserListQeuryIn.java#L1-L44)
- [UserAddIn.java:1-140](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/UserAddIn.java#L1-L140)
- [UserUpdateIn.java:1-77](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/UserUpdateIn.java#L1-L77)
- [DeleteUserReq.java:1-16](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/DeleteUserReq.java#L1-L16)
- [ResetPwdIn.java:1-22](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/ResetPwdIn.java#L1-L22)
- [PassWordUpdateIn.java:1-22](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/PassWordUpdateIn.java#L1-L22)
- [ChangeStatusIn.java:1-45](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/ChangeStatusIn.java#L1-L45)
- [R.java:1-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L1-L120)

章节来源
- [SysUserController.java:1-289](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L1-L289)
- [ISysUserService.java:1-335](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysUserService.java#L1-L335)
- [R.java:1-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L1-L120)

## 核心组件
- 控制器：SysUserController 提供用户管理相关REST接口，负责鉴权注解、参数绑定、调用服务层并返回统一响应体。
- 服务接口：ISysUserService 定义用户管理的业务契约，包括分页查询、新增、修改、删除、状态变更、密码重置与修改等。
- 统一响应体：R<T> 封装code/msg/data/encrypt等字段，所有接口统一返回该结构。
- 输入输出模型：UserListQeuryIn、UserAddIn、UserUpdateIn、DeleteUserReq、ResetPwdIn、PassWordUpdateIn、ChangeStatusIn 等承载请求参数与审计字段。
- 用户实体：SysUser 描述用户字段及校验规则，用于查询、新增、修改等场景。

章节来源
- [SysUserController.java:1-289](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L1-L289)
- [ISysUserService.java:1-335](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysUserService.java#L1-L335)
- [SysUser.java:1-551](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysUser.java#L1-L551)
- [R.java:1-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L1-L120)

## 架构总览
用户管理API采用典型的分层架构：控制器层接收请求并做权限与参数校验，服务层执行业务逻辑，数据访问层由MyBatis Plus承担，统一响应体R<T>贯穿各层。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Ctrl as "SysUserController"
participant Svc as "ISysUserService"
participant Model as "SysUser/User*"
participant Resp as "R<T>"
Client->>Ctrl : "HTTP请求"
Ctrl->>Ctrl : "鉴权/参数校验"
Ctrl->>Svc : "调用业务方法"
Svc->>Model : "读写用户实体"
Svc-->>Ctrl : "业务结果"
Ctrl->>Resp : "封装统一响应体"
Ctrl-->>Client : "JSON响应"
```

图表来源
- [SysUserController.java:1-289](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L1-L289)
- [ISysUserService.java:1-335](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysUserService.java#L1-L335)
- [SysUser.java:1-551](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysUser.java#L1-L551)
- [R.java:1-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L1-L120)

## 详细接口文档

### 通用约定
- 基础路径：/user
- 统一响应体字段
  - code：整型，业务状态码
  - msg：字符串，提示信息
  - data：任意对象或数组，具体业务数据
  - encrypt：字符串，当接口标注响应加密时返回
- 分页查询
  - 列表查询入参继承分页基类，支持页码与每页大小
  - 具体分页字段定义于分页请求模型中

章节来源
- [R.java:1-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L1-L120)
- [UserListQeuryIn.java:1-44](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/UserListQeuryIn.java#L1-L44)

### 1. 用户列表查询（分页）
- 方法与路径
  - POST /user/list
- 权限要求
  - 可选权限：system:user:query 或 projectConfig:users:list（OR逻辑）
- 请求体
  - UserListQeuryIn：包含分页参数与筛选条件
    - 字段：userName、nickName、phonenumber、organizationName、roleId、status、beginTime、endTime、createTime、roleIds
- 响应
  - R<PageResponse<SysUser>>
  - PageResponse包含data、total等分页信息
- 示例
  - 请求示例（JSON）：包含分页与筛选字段
  - 响应示例（JSON）：包含data与total

章节来源
- [SysUserController.java:100-107](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L100-L107)
- [UserListQeuryIn.java:1-44](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/UserListQeuryIn.java#L1-L44)
- [ISysUserService.java:51](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysUserService.java#L51)

### 2. 用户列表查询（不分页）
- 方法与路径
  - POST /user/query
- 请求体
  - SysUser：作为查询条件的对象
- 响应
  - R<List<SysUser>>

章节来源
- [SysUserController.java:109-114](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L109-L114)
- [SysUser.java:1-551](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysUser.java#L1-L551)

### 3. 当前用户信息
- 方法与路径
  - GET /user/info/{username}
- 路径参数
  - username：用户名
- 响应
  - R<LoginUser>：包含用户基础信息、角色集合、权限集合等

章节来源
- [SysUserController.java:124-148](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L124-L148)

### 4. 获取用户信息（按用户ID）
- 方法与路径
  - GET /user/{userId}
- 路径参数
  - userId：用户ID
- 响应
  - R<UserQeuryOut>：包含用户详情与角色ID数组等

章节来源
- [SysUserController.java:185-198](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L185-L198)

### 5. 获取当前登录用户信息
- 方法与路径
  - GET /user/getInfo
- 响应
  - R<UserInfoGetOut>：当前登录用户信息

章节来源
- [SysUserController.java:174-178](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L174-L178)

### 6. 新增用户
- 方法与路径
  - POST /user
- 权限要求
  - system:user:add
- 请求体
  - UserAddIn：包含用户基本信息、角色组、机构等
- 响应
  - R：成功/失败

章节来源
- [SysUserController.java:206-210](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L206-L210)
- [UserAddIn.java:1-140](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/UserAddIn.java#L1-L140)
- [ISysUserService.java:186](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysUserService.java#L186)

### 7. 修改用户
- 方法与路径
  - PUT /user
- 权限要求
  - system:user:edit
- 请求体
  - UserUpdateIn：包含用户ID、昵称、性别、手机号、邮箱、组织、部门、角色组等
- 响应
  - R：成功/失败

章节来源
- [SysUserController.java:218-222](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L218-L222)
- [UserUpdateIn.java:1-77](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/UserUpdateIn.java#L1-L77)
- [ISysUserService.java:210](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysUserService.java#L210)

### 8. 删除用户
- 方法与路径
  - POST /user/delete
- 权限要求
  - system:user:remove
- 请求体
  - DeleteUserReq：包含待删除用户ID数组
- 业务约束
  - 禁止删除当前登录用户（若请求包含当前用户ID则拒绝）
- 响应
  - R：成功/失败

章节来源
- [SysUserController.java:230-237](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L230-L237)
- [DeleteUserReq.java:1-16](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/DeleteUserReq.java#L1-L16)

### 9. 重置密码
- 方法与路径
  - POST /user/resetPwd
- 权限要求
  - system:user:resetpwd
- 请求体
  - ResetPwdIn：包含userId
- 响应
  - R：成功/失败

章节来源
- [SysUserController.java:247-255](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L247-L255)
- [ResetPwdIn.java:1-22](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/ResetPwdIn.java#L1-L22)
- [ISysUserService.java:277](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysUserService.java#L277)

### 10. 状态修改
- 方法与路径
  - PUT /user/changeStatus
- 请求体
  - ChangeStatusIn：包含userId与status
- 响应
  - R：成功/失败

章节来源
- [SysUserController.java:263-267](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L263-L267)
- [ChangeStatusIn.java:1-45](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/ChangeStatusIn.java#L1-L45)
- [ISysUserService.java:252](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysUserService.java#L252)

### 11. 修改密码
- 方法与路径
  - POST /user/updatePwd
- 请求体
  - PassWordUpdateIn：包含oldPassword与newPassword
- 响应
  - R：成功/失败

章节来源
- [SysUserController.java:275-279](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L275-L279)
- [PassWordUpdateIn.java:1-22](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/PassWordUpdateIn.java#L1-L22)
- [ISysUserService.java:228](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysUserService.java#L228)

### 12. 机构下拉框
- 方法与路径
  - GET /user/getOrganizationList
- 响应
  - R<List<OrganizationListQueryOut>>

章节来源
- [SysUserController.java:282-287](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L282-L287)

## 依赖关系分析
- 控制器到服务层：SysUserController 通过注解与参数校验后，直接调用 ISysUserService 的业务方法。
- 服务层到模型：ISysUserService 以 SysUser 及其输入输出对象为载体，完成数据读写与业务处理。
- 响应统一：所有接口最终以 R<T> 返回，便于前端统一处理。

```mermaid
classDiagram
class SysUserController {
+list(req)
+query(sysUser)
+info(username)
+getInfo()
+getInfo(userId)
+add(userAddIn)
+edit(userUpdateIn)
+remove(deleteUserReq)
+resetPwd(resetPwdIn)
+changeStatus(changeStatusIn)
+updatePwd(passWordUpdateIn)
+getOrganizationList()
}
class ISysUserService {
+selectUserListExt(...)
+insertUserExt(...)
+updateUserExt(...)
+deleteUserByIds(...)
+resetPwd(...)
+updateUserStatusExt(...)
+updatePwd(...)
+selectOrganizationList()
+getInfo()
}
class SysUser {
+userId
+userName
+nickName
+email
+phonenumber
+sex
+status
+roleIds
+postIds
}
SysUserController --> ISysUserService : "调用"
SysUserController --> SysUser : "使用"
ISysUserService --> SysUser : "读写"
```

图表来源
- [SysUserController.java:1-289](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L1-L289)
- [ISysUserService.java:1-335](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysUserService.java#L1-L335)
- [SysUser.java:1-551](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysUser.java#L1-L551)

## 性能与分页特性
- 分页查询
  - 使用 PageRequest 基类传入分页参数，服务层返回 PageResponse，包含 total 与 data。
  - 支持多字段筛选与时间范围查询，建议结合索引优化数据库查询性能。
- 响应加密
  - 接口可标注响应加密注解，统一响应体将携带加密标识字段。
- 日志审计
  - 多数写操作接口启用日志审计注解，记录字段变更或删除行为，便于追踪。

章节来源
- [UserListQeuryIn.java:1-44](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/UserListQeuryIn.java#L1-L44)
- [R.java:1-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L1-L120)
- [SysUserController.java:100-107](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L100-L107)

## 故障排查指南
- 权限不足
  - 若返回失败且提示权限问题，请确认当前登录用户是否具备对应权限（如 system:user:add、system:user:edit、system:user:remove、system:user:resetpwd）。
- 参数校验失败
  - 新增/修改接口对必填字段与格式有严格校验，检查请求体字段是否满足校验规则。
- 禁止删除当前登录用户
  - 删除接口会拒绝删除当前登录用户ID，避免自我锁定。
- 统一响应体
  - 所有接口均返回 R<T>，请优先检查 code 与 msg 字段定位问题。

章节来源
- [SysUserController.java:204-204](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L204-L204)
- [SysUserController.java:216-216](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L216-L216)
- [SysUserController.java:228-228](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L228-L228)
- [SysUserController.java:245-245](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L245-L245)
- [SysUserController.java:233-236](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L233-L236)
- [R.java:1-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L1-L120)

## 结论
本文档基于现有代码梳理了用户管理模块的完整API清单，明确了接口职责、参数与响应规范、权限与业务约束，并提供了分页与筛选的使用指导。建议在集成时遵循统一响应体与权限校验机制，确保系统安全性与一致性。