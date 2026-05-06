# 系统管理API

<cite>
**本文引用的文件**
- [SysUserController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java)
- [SysDeptController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java)
- [SysRoleController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java)
- [SysMenuController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java)
- [SysDictDataController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictDataController.java)
- [SysConfigController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java)
- [SysNoticeController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysNoticeController.java)
- [UserListQeuryIn.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/UserListQeuryIn.java)
- [SysRoleQueryVO.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/SysRoleQueryVO.java)
- [SysRoleInsertVO.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/SysRoleInsertVO.java)
- [SysRoleUpdateVO.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/SysRoleUpdateVO.java)
- [PageRequest.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/PageRequest.java)
- [AjaxResult.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/domain/AjaxResult.java)
- [R.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java)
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
本文件为系统管理模块的API接口文档，覆盖用户管理、部门管理、角色管理、菜单管理、字典管理、配置管理和通知公告等核心业务接口。文档逐项给出HTTP方法、URL路径、请求参数、响应格式与状态码说明，并提供分页查询、条件筛选、排序等高级查询参数的使用方法；同时记录数据验证规则与业务约束条件，并包含批量操作、导入导出等特殊接口的使用指南。

## 项目结构
系统管理模块采用按功能域划分的分层结构，控制器位于系统模块的controller包中，领域模型与查询参数位于domain与vo包中，统一通过通用响应体R或AjaxResult返回结果。

```mermaid
graph TB
subgraph "系统模块"
C1["用户控制器<br/>SysUserController"]
C2["部门控制器<br/>SysDeptController"]
C3["角色控制器<br/>SysRoleController"]
C4["菜单控制器<br/>SysMenuController"]
C5["字典控制器<br/>SysDictDataController"]
C6["配置控制器<br/>SysConfigController"]
C7["公告控制器<br/>SysNoticeController"]
end
subgraph "通用响应"
R1["R<T><br/>统一响应体"]
A1["AjaxResult<br/>传统响应体"]
end
C1 --> R1
C2 --> A1
C3 --> R1
C4 --> A1
C5 --> A1
C6 --> A1
C7 --> A1
```

**图表来源**
- [SysUserController.java:100-107](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L100-L107)
- [SysDeptController.java:38-43](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java#L38-L43)
- [SysRoleController.java:77-85](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L77-L85)
- [SysMenuController.java:47-54](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L47-L54)
- [SysDictDataController.java:71-77](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictDataController.java#L71-L77)
- [SysConfigController.java:38-44](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L38-L44)
- [SysNoticeController.java:42-49](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysNoticeController.java#L42-L49)
- [R.java:12-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L12-L120)
- [AjaxResult.java:12-163](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/domain/AjaxResult.java#L12-L163)

**章节来源**
- [SysUserController.java:60-289](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L60-L289)
- [SysDeptController.java:28-145](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java#L28-L145)
- [SysRoleController.java:50-330](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L50-L330)
- [SysMenuController.java:34-243](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L34-L243)
- [SysDictDataController.java:32-142](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictDataController.java#L32-L142)
- [SysConfigController.java:28-121](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L28-L121)
- [SysNoticeController.java:31-100](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysNoticeController.java#L31-L100)

## 核心组件
- 统一响应体
  - R<T>：用于返回泛型数据，包含code、msg、data、encrypt字段，适用于JSON响应场景。
  - AjaxResult：用于返回表格分页与列表数据，包含code、msg、data等字段，适用于表格/列表场景。
- 分页请求基类
  - PageRequest：提供pageNum与pageSize两个必填分页参数，作为查询入参的父类。

**章节来源**
- [R.java:12-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L12-L120)
- [AjaxResult.java:12-163](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/domain/AjaxResult.java#L12-L163)
- [PageRequest.java:12-49](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/PageRequest.java#L12-L49)

## 架构总览
系统管理模块的API遵循REST风格，控制器负责接收请求、参数校验、调用服务层并返回统一响应体。各模块控制器职责清晰，分别面向用户、部门、角色、菜单、字典、配置与公告等业务域。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Ctrl as "控制器"
participant Svc as "服务层"
participant Mapper as "持久层"
participant Resp as "响应体"
Client->>Ctrl : 发送HTTP请求
Ctrl->>Ctrl : 参数校验/分页解析
Ctrl->>Svc : 调用业务逻辑
Svc->>Mapper : 访问数据库
Mapper-->>Svc : 返回数据
Svc-->>Ctrl : 业务结果
Ctrl->>Resp : 封装统一响应
Resp-->>Client : 返回JSON/表格数据
```

[本图为概念性流程图，无需图表来源]

## 详细组件分析

### 用户管理API
- 接口列表
  - 获取用户列表（分页）
    - 方法：POST
    - 路径：/user/list
    - 请求体：UserListQeuryIn（继承PageRequest，含分页参数与多维筛选）
    - 响应体：R<PageResponse<SysUser>>
    - 权限：无硬性要求（注释中存在权限注解）
  - 获取用户列表（不分页）
    - 方法：POST
    - 路径：/user/query
    - 请求体：SysUser（按字段匹配查询）
    - 响应体：R<List<SysUser>>
  - 获取当前用户信息
    - 方法：GET
    - 路径：/user/info/{username}
    - 路径参数：username
    - 响应体：R<LoginUser>
  - 获取当前登录用户信息
    - 方法：GET
    - 路径：/user/getInfo
    - 响应体：R<UserInfoGetOut>
  - 根据用户ID获取详情
    - 方法：GET
    - 路径：/user/{userId}
    - 路径参数：userId
    - 响应体：R<UserQeuryOut>
  - 新增用户
    - 方法：POST
    - 路径：/user
    - 请求体：UserAddIn
    - 响应体：R
    - 权限：system:user:add
  - 修改用户
    - 方法：PUT
    - 路径：/user
    - 请求体：UserUpdateIn
    - 响应体：R
    - 权限：system:user:edit
  - 删除用户
    - 方法：POST
    - 路径：/user/delete
    - 请求体：DeleteUserReq（数组）
    - 响应体：R
    - 权限：system:user:remove
  - 重置密码
    - 方法：POST
    - 路径：/user/resetPwd
    - 请求体：ResetPwdIn
    - 响应体：R
    - 权限：system:user:resetpwd
  - 状态修改
    - 方法：PUT
    - 路径：/user/changeStatus
    - 请求体：ChangeStatusIn
    - 响应体：R
  - 修改密码
    - 方法：POST
    - 路径：/user/updatePwd
    - 请求体：PassWordUpdateIn
    - 响应体：R
  - 机构下拉框
    - 方法：GET
    - 路径：/user/getOrganizationList
    - 响应体：R<List<OrganizationListQueryOut>>

- 高级查询参数
  - 分页：pageNum、pageSize（来自PageRequest）
  - 筛选：userName、nickName、phonenumber、organizationName、roleId、status、beginTime、endTime、createTime（Map）、roleIds（数组）

- 数据验证与业务约束
  - 新增/修改用户时，服务端会执行字段校验与业务规则检查（如不可删除当前登录用户等）。
  - 密码重置与修改密码接口对异常进行捕获并返回统一响应。

- 响应格式
  - 成功：R.ok(data, msg) 或 R.fail(code, msg)
  - 失败：R.fail(msg) 或 R.fail(code, msg)

**章节来源**
- [SysUserController.java:100-107](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L100-L107)
- [SysUserController.java:123-148](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L123-L148)
- [SysUserController.java:173-178](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L173-L178)
- [SysUserController.java:183-198](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L183-L198)
- [SysUserController.java:206-210](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L206-L210)
- [SysUserController.java:218-222](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L218-L222)
- [SysUserController.java:230-237](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L230-L237)
- [SysUserController.java:247-255](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L247-L255)
- [SysUserController.java:263-267](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L263-L267)
- [SysUserController.java:275-279](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L275-L279)
- [SysUserController.java:282-287](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L282-L287)
- [UserListQeuryIn.java:12-44](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/UserListQeuryIn.java#L12-L44)
- [PageRequest.java:12-49](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/PageRequest.java#L12-L49)
- [R.java:33-80](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L33-L80)

### 部门管理API
- 接口列表
  - 获取部门列表
    - 方法：GET
    - 路径：/dept/list
    - 查询参数：SysDept（按字段匹配）
    - 响应体：AjaxResult.success(data)
    - 权限：system:dept:list
  - 查询部门列表（排除节点）
    - 方法：GET
    - 路径：/dept/list/exclude/{deptId}
    - 路径参数：deptId
    - 响应体：AjaxResult.success(data)
    - 权限：system:dept:list
  - 根据部门ID获取详情
    - 方法：GET
    - 路径：/dept/{deptId}
    - 路径参数：deptId
    - 响应体：AjaxResult.success(data)
    - 权限：system:dept:query
  - 获取部门下拉树
    - 方法：GET
    - 路径：/dept/treeselect
    - 查询参数：SysDept
    - 响应体：AjaxResult.success(data)
  - 加载对应角色部门树
    - 方法：GET
    - 路径：/dept/roleDeptTreeselect/{roleId}
    - 路径参数：roleId
    - 响应体：AjaxResult.success({ checkedKeys, depts })
    - 权限：system:dept:list
  - 新增部门
    - 方法：POST
    - 路径：/dept
    - 请求体：SysDept
    - 响应体：toAjax(result)
    - 权限：system:dept:add
  - 修改部门
    - 方法：PUT
    - 路径：/dept
    - 请求体：SysDept
    - 响应体：toAjax(result)
    - 权限：system:dept:edit
  - 删除部门
    - 方法：DELETE
    - 路径：/dept/{deptId}
    - 路径参数：deptId
    - 响应体：toAjax(result)
    - 权限：system:dept:remove

- 数据验证与业务约束
  - 名称唯一性校验；禁止将自身设为父节点；停用状态需无正常子部门；删除前需确认无用户关联。

**章节来源**
- [SysDeptController.java:38-43](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java#L38-L43)
- [SysDeptController.java:48-61](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java#L48-L61)
- [SysDeptController.java:66-71](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java#L66-L71)
- [SysDeptController.java:76-80](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java#L76-L80)
- [SysDeptController.java:85-92](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java#L85-L92)
- [SysDeptController.java:98-106](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java#L98-L106)
- [SysDeptController.java:111-126](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java#L111-L126)
- [SysDeptController.java:131-143](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java#L131-L143)

### 角色管理API
- 接口列表
  - 角色列表（不分页）
    - 方法：GET
    - 路径：/role/roleList
    - 响应体：R<List<SysRole>>
  - 角色列表（分页）
    - 方法：POST
    - 路径：/role/list
    - 请求体：SysRoleQueryVO（含pageNum、pageSize、角色筛选条件）
    - 响应体：R<PageMaster<SysRole>>
    - 权限：system:role:query
  - 新增角色
    - 方法：POST
    - 路径：/role/add
    - 请求体：SysRoleInsertVO
    - 响应体：R<Integer>
    - 权限：system:role:add
  - 修改角色
    - 方法：PUT
    - 路径：/role/edit
    - 请求体：SysRoleUpdateVO
    - 响应体：R<Integer>
    - 权限：system:role:edit
  - 修改角色状态
    - 方法：PUT
    - 路径：/role/changeStatus
    - 请求体：RoleChangeStatusReq
    - 响应体：R<Integer>
    - 权限：system:role:status
  - 删除角色
    - 方法：POST
    - 路径：/role/del
    - 请求体：DelRoleReq
    - 响应体：R<Integer>
    - 权限：system:role:remove
  - 获取角色选择框列表
    - 方法：GET
    - 路径：/role/optionselect
    - 响应体：R<List<SysRole>>
  - 根据角色ID获取详情
    - 方法：GET
    - 路径：/role/{roleId}
    - 路径参数：roleId
    - 响应体：R<RoleInfoOut>
    - 权限：system:role:query
  - 角色导出Excel
    - 方法：POST
    - 路径：/role/export
    - 请求体：SysRoleQueryVO
    - 响应体：void（下载Excel）
    - 权限：system:role:export
  - 修改保存数据权限
    - 方法：PUT
    - 路径：/role/dataScope
    - 请求体：SysRole
    - 响应体：AjaxResult
    - 权限：system:role:edit
  - 已分配用户角色列表
    - 方法：GET
    - 路径：/role/authUser/allocatedList
    - 查询参数：SysUser
    - 响应体：TableDataInfo
  - 未分配用户角色列表
    - 方法：GET
    - 路径：/role/authUser/unallocatedList
    - 查询参数：SysUser
    - 响应体：TableDataInfo
  - 取消授权用户
    - 方法：PUT
    - 路径：/role/authUser/cancel
    - 请求体：SysUserRole
    - 响应体：AjaxResult
  - 批量取消授权用户
    - 方法：PUT
    - 路径：/role/authUser/cancelAll
    - 请求体：Long roleId, Long[] userIds
    - 响应体：AjaxResult
  - 批量选择用户授权
    - 方法：PUT
    - 路径：/role/authUser/selectAll
    - 请求体：Long roleId, Long[] userIds
    - 响应体：AjaxResult

- 数据验证与业务约束
  - 角色名称与角色键唯一性校验；编辑时需存在且可更新；状态变更需记录审计字段；数据权限修改需满足角色范围校验。

- 响应格式
  - 成功：R.ok(data, msg) 或 AjaxResult.success(data)
  - 失败：R.fail(...) 或 AjaxResult.error(msg)

**章节来源**
- [SysRoleController.java:61-69](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L61-L69)
- [SysRoleController.java:77-85](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L77-L85)
- [SysRoleController.java:93-115](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L93-L115)
- [SysRoleController.java:117-143](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L117-L143)
- [SysRoleController.java:145-160](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L145-L160)
- [SysRoleController.java:167-174](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L167-L174)
- [SysRoleController.java:177-186](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L177-L186)
- [SysRoleController.java:189-215](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L189-L215)
- [SysRoleController.java:218-232](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L218-L232)
- [SysRoleController.java:234-249](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L234-L249)
- [SysRoleController.java:252-281](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L252-L281)
- [SysRoleController.java:283-329](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L283-L329)
- [SysRoleQueryVO.java:25-65](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/SysRoleQueryVO.java#L25-L65)
- [SysRoleInsertVO.java:29-76](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/SysRoleInsertVO.java#L29-L76)
- [SysRoleUpdateVO.java:33-87](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/SysRoleUpdateVO.java#L33-L87)

### 菜单管理API
- 接口列表
  - 获取菜单列表
    - 方法：GET
    - 路径：/menu/list
    - 查询参数：SysMenu
    - 响应体：AjaxResult.success(data)
  - 根据菜单ID获取详情
    - 方法：GET
    - 路径：/menu/{menuId}
    - 路径参数：menuId
    - 响应体：AjaxResult.success(data)
  - 获取菜单下拉树
    - 方法：GET
    - 路径：/menu/treeselect
    - 查询参数：SysMenu
    - 响应体：AjaxResult.success(data)
  - 加载对应角色菜单树
    - 方法：GET
    - 路径：/menu/roleMenuTreeselects/{roleId}
    - 路径参数：roleId
    - 响应体：AjaxResult.success({ menus })
  - 获取角色菜单树（含勾选项）
    - 方法：GET
    - 路径：/menu/roleMenuTreeSelect/{roleId}
    - 路径参数：roleId
    - 响应体：R<RoleMenuTreeSelectOut>
  - 新增菜单
    - 方法：POST
    - 路径：/menu
    - 请求体：SysMenu
    - 响应体：toAjax(result)
  - 修改菜单
    - 方法：PUT
    - 路径：/menu
    - 请求体：SysMenu
    - 响应体：toAjax(result)
  - 删除菜单
    - 方法：DELETE
    - 路径：/menu/{menuId}
    - 路径参数：menuId
    - 响应体：toAjax(result)
  - 获取路由信息
    - 方法：GET
    - 路径：/menu/getRouters
    - 响应体：R<List<RouterVo>>
  - 获取路由信息（定制版）
    - 方法：GET
    - 路径：/menu/getRoutersCustom
    - 响应体：R<List<SysMenu>>
  - 获取菜单树（按用户）
    - 方法：GET
    - 路径：/menu/getList
    - 响应体：R<List<SysMenu>>
  - 获取菜单树（扩展-功能模块）
    - 方法：GET
    - 路径：/menu/getListExt
    - 响应体：R<MenuTreeByUserIdOut>

- 数据验证与业务约束
  - 菜单名称唯一性校验；外链需为合法URL；禁止将自身设为父节点；删除前需确认无子菜单。

**章节来源**
- [SysMenuController.java:47-54](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L47-L54)
- [SysMenuController.java:59-64](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L59-L64)
- [SysMenuController.java:72-78](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L72-L78)
- [SysMenuController.java:87-98](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L87-L98)
- [SysMenuController.java:107-121](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L107-L121)
- [SysMenuController.java:129-138](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L129-L138)
- [SysMenuController.java:147-161](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L147-L161)
- [SysMenuController.java:170-176](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L170-L176)
- [SysMenuController.java:184-189](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L184-L189)
- [SysMenuController.java:192-200](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L192-L200)
- [SysMenuController.java:223-228](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L223-L228)
- [SysMenuController.java:237-242](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L237-L242)

### 字典管理API
- 接口列表
  - 查询种属类型数据
    - 方法：GET
    - 路径：/dict/data/species
    - 响应体：AjaxResult.success(data)
  - 查询染色类型数据
    - 方法：GET
    - 路径：/dict/data/stainType
    - 响应体：AjaxResult.success(data)
  - 字典数据列表
    - 方法：GET
    - 路径：/dict/data/list
    - 查询参数：SysDictData
    - 响应体：TableDataInfo
    - 权限：system:dict:list
  - 字典数据导出Excel
    - 方法：POST
    - 路径：/dict/data/export
    - 请求体：SysDictData
    - 响应体：void（下载Excel）
    - 权限：system:dict:export
  - 根据字典编码获取详情
    - 方法：GET
    - 路径：/dict/data/{dictCode}
    - 路径参数：dictCode
    - 响应体：AjaxResult.success(data)
    - 权限：system:dict:query
  - 根据字典类型获取字典数据
    - 方法：GET
    - 路径：/dict/data/type/{dictType}
    - 路径参数：dictType
    - 响应体：AjaxResult.success(data)
  - 新增字典数据
    - 方法：POST
    - 路径：/dict/data
    - 请求体：SysDictData
    - 响应体：toAjax(result)
    - 权限：system:dict:add
  - 修改字典数据
    - 方法：PUT
    - 路径：/dict/data
    - 请求体：SysDictData
    - 响应体：toAjax(result)
    - 权限：system:dict:edit
  - 删除字典数据
    - 方法：DELETE
    - 路径：/dict/data/{dictCodes}
    - 路径参数：dictCodes（数组）
    - 响应体：success()
    - 权限：system:dict:remove

- 数据验证与业务约束
  - 字典键唯一性校验；删除时支持批量。

**章节来源**
- [SysDictDataController.java:46-55](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictDataController.java#L46-L55)
- [SysDictDataController.java:58-69](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictDataController.java#L58-L69)
- [SysDictDataController.java:71-77](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictDataController.java#L71-L77)
- [SysDictDataController.java:79-86](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictDataController.java#L79-L86)
- [SysDictDataController.java:91-95](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictDataController.java#L91-L95)
- [SysDictDataController.java:99-107](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictDataController.java#L99-L107)
- [SysDictDataController.java:114-118](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictDataController.java#L114-L118)
- [SysDictDataController.java:125-129](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictDataController.java#L125-L129)
- [SysDictDataController.java:136-140](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictDataController.java#L136-L140)

### 配置管理API
- 接口列表
  - 配置列表
    - 方法：GET
    - 路径：/config/list
    - 查询参数：SysConfig
    - 响应体：TableDataInfo
    - 权限：system:config:list
  - 配置导出Excel
    - 方法：POST
    - 路径：/config/export
    - 请求体：SysConfig
    - 响应体：void（下载Excel）
    - 权限：system:config:export
  - 根据配置ID获取详情
    - 方法：GET
    - 路径：/config/{configId}
    - 路径参数：configId
    - 响应体：AjaxResult.success(data)
  - 根据配置键名查询配置值
    - 方法：GET
    - 路径：/config/configKey/{configKey}
    - 路径参数：configKey
    - 响应体：AjaxResult.success(data)
  - 新增参数配置
    - 方法：POST
    - 路径：/config
    - 请求体：SysConfig
    - 响应体：toAjax(result)
    - 权限：system:config:add
  - 修改参数配置
    - 方法：PUT
    - 路径：/config
    - 请求体：SysConfig
    - 响应体：toAjax(result)
    - 权限：system:config:edit
  - 删除参数配置
    - 方法：DELETE
    - 路径：/config/{configIds}
    - 路径参数：configIds（数组）
    - 响应体：success()
    - 权限：system:config:remove
  - 刷新参数缓存
    - 方法：DELETE
    - 路径：/config/refreshCache
    - 响应体：AjaxResult.success(data)
    - 权限：system:config:remove

- 数据验证与业务约束
  - 配置键唯一性校验；删除与刷新缓存需具备相应权限。

**章节来源**
- [SysConfigController.java:38-44](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L38-L44)
- [SysConfigController.java:47-53](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L47-L53)
- [SysConfigController.java:58-61](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L58-L61)
- [SysConfigController.java:66-69](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L66-L69)
- [SysConfigController.java:74-83](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L74-L83)
- [SysConfigController.java:89-97](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L89-L97)
- [SysConfigController.java:104-108](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L104-L108)
- [SysConfigController.java:115-119](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L115-L119)

### 通知公告API
- 接口列表
  - 公告列表
    - 方法：GET
    - 路径：/notice/list
    - 查询参数：SysNotice
    - 响应体：TableDataInfo
    - 权限：system:notice:list
  - 根据公告ID获取详情
    - 方法：GET
    - 路径：/notice/{noticeId}
    - 路径参数：noticeId
    - 响应体：AjaxResult.success(data)
    - 权限：system:notice:query
  - 新增通知公告
    - 方法：POST
    - 路径：/notice
    - 请求体：SysNotice
    - 响应体：toAjax(result)
    - 权限：system:notice:add
  - 修改通知公告
    - 方法：PUT
    - 路径：/notice
    - 请求体：SysNotice
    - 响应体：toAjax(result)
    - 权限：system:notice:edit
  - 删除通知公告
    - 方法：DELETE
    - 路径：/notice/{noticeIds}
    - 路径参数：noticeIds（数组）
    - 响应体：toAjax(result)
    - 权限：system:notice:remove

- 数据验证与业务约束
  - 删除与修改需具备相应权限；新增/修改时自动记录操作人。

**章节来源**
- [SysNoticeController.java:42-49](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysNoticeController.java#L42-L49)
- [SysNoticeController.java:54-59](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysNoticeController.java#L54-L59)
- [SysNoticeController.java:66-71](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysNoticeController.java#L66-L71)
- [SysNoticeController.java:83-87](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysNoticeController.java#L83-L87)
- [SysNoticeController.java:95-98](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysNoticeController.java#L95-L98)

## 依赖分析
- 控制器与响应体
  - 用户与角色控制器广泛使用R<T>统一响应体，便于前端统一处理。
  - 部门、菜单、字典、配置、公告控制器使用AjaxResult，适合表格/列表场景。
- 分页与查询参数
  - 用户列表查询继承PageRequest，支持pageNum、pageSize必填参数。
  - 角色列表查询使用SysRoleQueryVO，支持createTimeParams等时间范围参数。
- 权限控制
  - 多数写操作接口标注了权限注解（如system:user:add、system:role:edit等），确保最小权限原则。

```mermaid
graph LR
U["用户控制器"] --> R["R<T>统一响应"]
R1["角色控制器"] --> R
D["部门控制器"] --> A["AjaxResult响应"]
M["菜单控制器"] --> A
DT["字典控制器"] --> A
C["配置控制器"] --> A
N["公告控制器"] --> A
UL["用户列表查询"] --> PR["PageRequest分页"]
RL["角色列表查询"] --> SRV["SysRoleQueryVO"]
```

**图表来源**
- [SysUserController.java:100-107](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L100-L107)
- [SysRoleController.java:77-85](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysRoleController.java#L77-L85)
- [SysDeptController.java:38-43](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java#L38-L43)
- [SysMenuController.java:47-54](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L47-L54)
- [SysDictDataController.java:71-77](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDictDataController.java#L71-L77)
- [SysConfigController.java:38-44](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysConfigController.java#L38-L44)
- [SysNoticeController.java:42-49](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysNoticeController.java#L42-L49)
- [UserListQeuryIn.java:12-44](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/UserListQeuryIn.java#L12-L44)
- [SysRoleQueryVO.java:25-65](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/SysRoleQueryVO.java#L25-L65)
- [PageRequest.java:12-49](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/PageRequest.java#L12-L49)
- [R.java:12-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L12-L120)
- [AjaxResult.java:12-163](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/domain/AjaxResult.java#L12-L163)

**章节来源**
- [R.java:12-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L12-L120)
- [AjaxResult.java:12-163](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/domain/AjaxResult.java#L12-L163)
- [PageRequest.java:12-49](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/PageRequest.java#L12-L49)

## 性能考虑
- 分页查询
  - 使用PageRequest或内置分页工具，避免一次性返回大量数据。
- 缓存与导出
  - 配置管理支持刷新缓存接口，减少重复读取成本。
  - 角色与字典支持Excel导出，建议在后台任务中生成并提供下载链接，避免阻塞请求线程。
- 审计与日志
  - 写操作均记录业务类型与审计字段，便于问题追踪与性能分析。

[本节为通用指导，无需章节来源]

## 故障排查指南
- 统一响应码
  - 成功：SUCCESS（常量），失败：FAIL（常量）。
  - AjaxResult错误返回：error(msg) 或 error(code, msg)。
- 常见问题定位
  - 参数校验失败：检查请求体字段是否符合注解约束（如非空、长度限制等）。
  - 权限不足：确认当前用户是否具备对应权限注解（如system:*）。
  - 业务规则冲突：如角色/部门/字典键唯一性、菜单父子关系、部门停用与子部门状态等。

**章节来源**
- [R.java:16-26](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L16-L26)
- [AjaxResult.java:123-161](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/domain/AjaxResult.java#L123-L161)

## 结论
系统管理模块API设计规范、职责清晰，统一响应体与权限控制贯穿始终。用户、部门、角色、菜单、字典、配置与公告七大模块覆盖企业级后台管理的核心需求。建议在生产环境中结合分页、权限与审计机制，确保接口安全与性能稳定。

[本节为总结性内容，无需章节来源]

## 附录

### 统一响应格式说明
- R<T>（JSON）
  - code：返回码（SUCCESS/FAIL）
  - msg：返回信息
  - data：返回数据
  - encrypt：返回数据加密标记（接口启用加密时出现）
- AjaxResult（表格/列表）
  - code：状态码
  - msg：提示信息
  - data：数据对象

**章节来源**
- [R.java:12-120](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/R.java#L12-L120)
- [AjaxResult.java:12-163](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/web/domain/AjaxResult.java#L12-L163)

### 分页与筛选参数模板
- 分页参数（PageRequest）
  - pageNum：当前页码（必填）
  - pageSize：每页数量（必填）
- 用户列表筛选（UserListQeuryIn）
  - userName、nickName、phonenumber、organizationName、roleId、status、beginTime、endTime、createTime（Map）、roleIds（数组）
- 角色列表筛选（SysRoleQueryVO）
  - roleId、roleName、status、createTimeParams（Map）、pageNum、pageSize

**章节来源**
- [PageRequest.java:12-49](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/domain/PageRequest.java#L12-L49)
- [UserListQeuryIn.java:12-44](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/user/in/UserListQeuryIn.java#L12-L44)
- [SysRoleQueryVO.java:25-65](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/SysRoleQueryVO.java#L25-L65)