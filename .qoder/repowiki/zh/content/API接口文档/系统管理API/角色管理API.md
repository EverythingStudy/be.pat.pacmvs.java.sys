# 角色管理API

<cite>
**本文引用的文件**
- [SysRoleController.java](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/controller/SysRoleController.java)
- [ISysRoleService.java](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/ISysRoleService.java)
- [SysRoleServiceImpl.java](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/impl/SysRoleServiceImpl.java)
- [SysRole.java](file://staitech-api/staitech-api-system/src/main/java/zh-cn/staitech/system/api/domain/SysRole.java)
- [SysRoleQueryVO.java](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/domain/vo/SysRoleQueryVO.java)
- [SysRoleInsertVO.java](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/domain/vo/SysRoleInsertVO.java)
- [SysRoleUpdateVO.java](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/domain/vo/SysRoleUpdateVO.java)
- [RoleInfoOut.java](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/domain/vo/RoleInfoOut.java)
- [DelRoleReq.java](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/domain/user/in/DelRoleReq.java)
- [RoleChangeStatusReq.java](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/domain/user/in/RoleChangeStatusReq.java)
- [SysRoleConstant.java](file://staitech-common/staitech-common-core/src/main/java/zh-cn/staitech/common/core/constant/SysRoleConstant.java)
- [RoleLevel.java](file://staitech-common/staitech-common-core/src/main/java/zh-cn/staitech/common/core/enums/RoleLevel.java)
- [RoleStatus.java](file://staitech-common/staitech-common-core/src/main/java/zh-cn/staitech/common/core/enums/RoleStatus.java)
- [SysRoleMapper.java](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/mapper/SysRoleMapper.java)
- [SysRoleUtils.java](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/utils/SysRoleUtils.java)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能考量](#性能考量)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介
本文件为角色管理模块的详细API接口文档，覆盖角色全生命周期管理与权限分配能力，包括：
- 角色列表查询（分页/不分页）
- 角色详情获取
- 角色新增、修改
- 角色删除与批量删除
- 角色状态变更
- 角色与菜单权限的关联与分配
- 角色数据权限控制机制与角色继承/匹配规则
- 权限验证与批量授权/取消授权接口
- 角色级别、角色状态等业务字段说明

## 项目结构
角色管理模块位于系统模块中，采用典型的分层架构：
- 控制器层：对外暴露REST接口
- 服务层：封装业务逻辑与事务控制
- 持久层：MyBatis Mapper负责数据库访问
- 接口与领域模型：API接口与领域对象定义
- VO/DTO：请求与响应参数载体
- 常量与枚举：角色级别、状态等通用定义

```mermaid
graph TB
C["控制器<br/>SysRoleController"] --> S["服务接口<br/>ISysRoleService"]
S --> IMPL["服务实现<br/>SysRoleServiceImpl"]
IMPL --> M["映射器<br/>SysRoleMapper"]
IMPL --> MM["菜单映射器<br/>SysMenuMapper"]
IMPL --> URM["用户角色映射器<br/>SysUserRoleMapper"]
IMPL --> DM["角色部门映射器<br/>SysRoleDeptMapper"]
C --> VOQ["查询VO<br/>SysRoleQueryVO"]
C --> VOI["新增VO<br/>SysRoleInsertVO"]
C --> VOU["修改VO<br/>SysRoleUpdateVO"]
C --> VOR["状态变更请求<br/>RoleChangeStatusReq"]
C --> VOD["删除请求<br/>DelRoleReq"]
C --> ROI["详情输出VO<br/>RoleInfoOut"]
IMPL --> MODEL["领域模型<br/>SysRole"]
IMPL --> CONST["常量<br/>SysRoleConstant"]
IMPL --> ENUML["枚举<br/>RoleLevel/RoleStatus"]
```

图表来源
- [SysRoleController.java:50-330](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/controller/SysRoleController.java#L50-L330)
- [ISysRoleService.java:17-185](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/ISysRoleService.java#L17-L185)
- [SysRoleServiceImpl.java:48-575](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/impl/SysRoleServiceImpl.java#L48-L575)
- [SysRoleMapper.java:14-116](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/mapper/SysRoleMapper.java#L14-L116)
- [SysRole.java:31-212](file://staitech-api/staitech-api-system/src/main/java/zh-cn/staitech/system/api/domain/SysRole.java#L31-L212)
- [SysRoleQueryVO.java:25-65](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/domain/vo/SysRoleQueryVO.java#L25-L65)
- [SysRoleInsertVO.java:33-76](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/domain/vo/SysRoleInsertVO.java#L33-L76)
- [SysRoleUpdateVO.java:33-87](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/domain/vo/SysRoleUpdateVO.java#L33-L87)
- [RoleInfoOut.java:23-92](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/domain/vo/RoleInfoOut.java#L23-L92)
- [RoleChangeStatusReq.java:17-28](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/domain/user/in/RoleChangeStatusReq.java#L17-L28)
- [DelRoleReq.java:8-11](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/domain/user/in/DelRoleReq.java#L8-L11)
- [SysRoleConstant.java:7-43](file://staitech-common/staitech-common-core/src/main/java/zh-cn/staitech/common/core/constant/SysRoleConstant.java#L7-L43)
- [RoleLevel.java:13-50](file://staitech-common/staitech-common-core/src/main/java/zh-cn/staitech/common/core/enums/RoleLevel.java#L13-L50)
- [RoleStatus.java:13-52](file://staitech-common/staitech-common-core/src/main/java/zh-cn/staitech/common/core/enums/RoleStatus.java#L13-L52)

章节来源
- [SysRoleController.java:50-330](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/controller/SysRoleController.java#L50-L330)
- [SysRoleServiceImpl.java:48-575](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/impl/SysRoleServiceImpl.java#L48-L575)

## 核心组件
- 控制器：提供REST接口，负责参数接收、权限注解校验、调用服务层并返回统一响应包装
- 服务接口与实现：封装角色CRUD、状态变更、数据权限、菜单/用户授权等业务逻辑
- 领域模型：SysRole承载角色基础属性与国际化展示字段
- VO/DTO：SysRoleQueryVO、SysRoleInsertVO、SysRoleUpdateVO、RoleInfoOut用于接口入参与出参
- 常量与枚举：SysRoleConstant、RoleLevel、RoleStatus定义角色级别与状态映射
- Mapper：SysRoleMapper及相关映射器负责持久化

章节来源
- [ISysRoleService.java:17-185](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/ISysRoleService.java#L17-L185)
- [SysRoleServiceImpl.java:48-575](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/impl/SysRoleServiceImpl.java#L48-L575)
- [SysRole.java:31-212](file://staitech-api/staitech-api-system/src/main/java/zh-cn/staitech/system/api/domain/SysRole.java#L31-L212)
- [SysRoleQueryVO.java:25-65](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/domain/vo/SysRoleQueryVO.java#L25-L65)
- [SysRoleInsertVO.java:33-76](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/domain/vo/SysRoleInsertVO.java#L33-L76)
- [SysRoleUpdateVO.java:33-87](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/domain/vo/SysRoleUpdateVO.java#L33-L87)
- [RoleInfoOut.java:23-92](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/domain/vo/RoleInfoOut.java#L23-L92)
- [SysRoleConstant.java:7-43](file://staitech-common/staitech-common-core/src/main/java/zh-cn/staitech/common/core/constant/SysRoleConstant.java#L7-L43)
- [RoleLevel.java:13-50](file://staitech-common/staitech-common-core/src/main/java/zh-cn/staitech/common/core/enums/RoleLevel.java#L13-L50)
- [RoleStatus.java:13-52](file://staitech-common/staitech-common-core/src/main/java/zh-cn/staitech/common/core/enums/RoleStatus.java#L13-L52)

## 架构总览
角色管理遵循“控制器-服务-持久层”分层，结合权限注解与统一响应包装，确保接口安全与一致性。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Ctrl as "SysRoleController"
participant Svc as "ISysRoleService/SysRoleServiceImpl"
participant Mapper as "SysRoleMapper/关联Mapper"
Client->>Ctrl : "POST /role/add"
Ctrl->>Ctrl : "参数校验/权限检查"
Ctrl->>Svc : "insertRole(role)"
Svc->>Svc : "生成角色编号/设置创建人"
Svc->>Mapper : "insertRole(role)"
Svc->>Mapper : "insertRoleMenu(role)"
Svc-->>Ctrl : "影响行数"
Ctrl-->>Client : "R<Integer>"
```

图表来源
- [SysRoleController.java:93-115](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/controller/SysRoleController.java#L93-L115)
- [SysRoleServiceImpl.java:271-297](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/impl/SysRoleServiceImpl.java#L271-L297)
- [SysRoleMapper.java:94-94](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/mapper/SysRoleMapper.java#L94-L94)

## 详细组件分析

### 角色列表查询
- 接口
  - GET /role/roleList（不分页，返回全部）
  - POST /role/list（分页，基于SysRoleQueryVO）
- 权限要求：system:role:query
- 分页参数：pageNum、pageSize
- 过滤条件：roleName、status、createTimeParams
- 输出：PageMaster<SysRole> 或 List<SysRole>

章节来源
- [SysRoleController.java:61-85](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/controller/SysRoleController.java#L61-L85)
- [SysRoleQueryVO.java:25-65](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/domain/vo/SysRoleQueryVO.java#L25-L65)
- [SysRoleServiceImpl.java:74-88](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/impl/SysRoleServiceImpl.java#L74-L88)

### 角色详情获取
- 接口：GET /role/{roleId}
- 权限要求：system:role:query
- 数据范围校验：checkRoleDataScope
- 输出：RoleInfoOut（含角色基本信息、菜单ID列表、模块ID）

章节来源
- [SysRoleController.java:207-215](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/controller/SysRoleController.java#L207-L215)
- [SysRoleServiceImpl.java:548-573](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/impl/SysRoleServiceImpl.java#L548-L573)
- [RoleInfoOut.java:23-92](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/domain/vo/RoleInfoOut.java#L23-L92)

### 角色新增
- 接口：POST /role/add
- 权限要求：system:role:add
- 参数：SysRoleInsertVO（角色名称、权限标识、角色级别、功能权限menuIds、备注等）
- 校验：角色名称/英文名长度与格式、权限标识唯一性
- 流程：生成角色编号、设置创建人/更新人、插入角色、批量写入角色-菜单关联

章节来源
- [SysRoleController.java:93-115](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/controller/SysRoleController.java#L93-L115)
- [SysRoleInsertVO.java:33-76](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/domain/vo/SysRoleInsertVO.java#L33-L76)
- [SysRoleServiceImpl.java:271-297](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/impl/SysRoleServiceImpl.java#L271-L297)

### 角色修改
- 接口：PUT /role/edit
- 权限要求：system:role:edit
- 参数：SysRoleUpdateVO（roleId必填，其余可选）
- 校验：名称/权限标识唯一性、角色存在性
- 流程：更新角色、删除旧菜单关联、重新写入新菜单关联

章节来源
- [SysRoleController.java:123-143](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/controller/SysRoleController.java#L123-L143)
- [SysRoleUpdateVO.java:33-87](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/domain/vo/SysRoleUpdateVO.java#L33-L87)
- [SysRoleServiceImpl.java:305-314](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/impl/SysRoleServiceImpl.java#L305-L314)

### 角色删除
- 接口：POST /role/del
- 权限要求：system:role:remove
- 参数：DelRoleReq（roleId）
- 校验：角色状态非启用、无用户绑定
- 流程：删除角色-菜单关联后删除角色

章节来源
- [SysRoleController.java:167-174](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/controller/SysRoleController.java#L167-L174)
- [DelRoleReq.java:8-11](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/domain/user/in/DelRoleReq.java#L8-L11)
- [SysRoleServiceImpl.java:463-479](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/impl/SysRoleServiceImpl.java#L463-L479)

### 角色批量删除
- 接口：批量删除（由服务层方法deleteRoleByIds实现）
- 校验：逐个校验角色是否允许操作、数据范围、是否被用户绑定
- 流程：批量清理角色-菜单/部门关联后删除角色

章节来源
- [ISysRoleService.java:150-156](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/ISysRoleService.java#L150-L156)
- [SysRoleServiceImpl.java:487-503](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/impl/SysRoleServiceImpl.java#L487-L503)

### 角色状态修改
- 接口：PUT /role/changeStatus
- 权限要求：system:role:status
- 参数：RoleChangeStatusReq（roleId、status）
- 校验：角色存在性、若启用则禁止删除（避免破坏数据一致性）
- 流程：切换状态并记录审计

章节来源
- [SysRoleController.java:149-160](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/controller/SysRoleController.java#L149-L160)
- [RoleChangeStatusReq.java:17-28](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/domain/user/in/RoleChangeStatusReq.java#L17-L28)
- [SysRoleServiceImpl.java:322-338](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/impl/SysRoleServiceImpl.java#L322-L338)

### 角色数据权限控制
- 接口：PUT /role/dataScope
- 权限要求：system:role:edit
- 参数：SysRole（包含deptIds）
- 校验：checkRoleAllowed、checkRoleDataScope
- 流程：更新角色、删除旧部门关联、批量写入新部门关联（数据权限）

章节来源
- [SysRoleController.java:240-249](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/controller/SysRoleController.java#L240-L249)
- [SysRoleServiceImpl.java:346-355](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/impl/SysRoleServiceImpl.java#L346-L355)

### 角色与菜单权限关联
- 新增/修改角色时，通过menuIds批量写入角色-菜单关联
- 特殊逻辑：
  - 当角色key为特定值时，自动注入额外菜单ID
  - 当menuIds包含特定节点时，递归展开其子节点并去重
- 详情接口会返回该角色已授权的菜单ID列表与模块ID

章节来源
- [SysRoleServiceImpl.java:357-433](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/impl/SysRoleServiceImpl.java#L357-L433)
- [SysRoleServiceImpl.java:548-573](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/impl/SysRoleServiceImpl.java#L548-L573)
- [SysRoleInsertVO.java:60-63](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/domain/vo/SysRoleInsertVO.java#L60-L63)
- [SysRoleUpdateVO.java:68-72](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/domain/vo/SysRoleUpdateVO.java#L68-L72)

### 用户授权/取消授权
- 已分配用户列表：GET /role/authUser/allocatedList
- 未分配用户列表：GET /role/authUser/unallocatedList
- 取消单个授权：PUT /role/authUser/cancel
- 批量取消授权：PUT /role/authUser/cancelAll
- 批量选择授权：PUT /role/authUser/selectAll
- 权限要求：system:role:edit（部分接口）
- 数据范围校验：selectAll前校验角色数据范围

章节来源
- [SysRoleController.java:257-329](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/controller/SysRoleController.java#L257-L329)
- [SysRoleServiceImpl.java:511-546](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/impl/SysRoleServiceImpl.java#L511-L546)

### 角色选择框列表
- 接口：GET /role/optionselect
- 用途：前端下拉选择角色
- 说明：当前实现未过滤超级管理员

章节来源
- [SysRoleController.java:181-186](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/controller/SysRoleController.java#L181-L186)
- [SysRoleServiceImpl.java:144-155](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/impl/SysRoleServiceImpl.java#L144-L155)

### 角色导出
- 接口：POST /role/export
- 用途：导出角色列表至Excel
- 说明：使用ExcelUtil进行导出

章节来源
- [SysRoleController.java:223-232](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/controller/SysRoleController.java#L223-L232)

## 依赖关系分析

```mermaid
classDiagram
class SysRoleController {
+list()
+list(query)
+add(insertVO)
+edit(updateVO)
+changeStatus(changeReq)
+remove(delReq)
+getInfo(roleId)
+dataScope(role)
+allocatedList(user)
+unallocatedList(user)
+cancelAuthUser(userRole)
+cancelAuthUserAll(roleId,userIds)
+selectAll(roleId,userIds)
}
class ISysRoleService {
<<interface>>
+selectRoleList(query)
+selectRolesByUserId(userId)
+selectRolePermissionByUserId(userId)
+selectRoleAll()
+optionselect()
+selectRoleListByUserId(userId)
+selectRoleById(roleId)
+checkRoleNameUnique(role)
+checkRoleKeyUnique(role)
+checkRoleAllowed(role)
+checkRoleDataScope(roleId)
+countUserRoleByRoleId(roleId)
+insertRole(role)
+updateRole(role)
+updateRoleStatus(roleId)
+authDataScope(role)
+deleteRoleById(roleId)
+deleteRoleByIds(roleIds)
+deleteAuthUser(userRole)
+deleteAuthUsers(roleId,userIds)
+insertAuthUsers(roleId,userIds)
+getInfoById(roleId)
}
class SysRoleServiceImpl {
+selectRoleList()
+selectRolesByUserId()
+selectRolePermissionByUserId()
+selectRoleAll()
+optionselect()
+selectRoleListByUserId()
+selectRoleById()
+checkRoleNameUnique()
+checkRoleKeyUnique()
+checkRoleAllowed()
+checkRoleDataScope()
+countUserRoleByRoleId()
+insertRole()
+updateRole()
+updateRoleStatus()
+authDataScope()
+deleteRoleById()
+deleteRoleByIds()
+deleteAuthUser()
+deleteAuthUsers()
+insertAuthUsers()
+getInfoById()
}
class SysRole {
+roleId
+roleName
+roleKey
+roleLevel
+status
+remark
+roleSort
+deptIds
+menuIds
}
SysRoleController --> ISysRoleService : "依赖"
SysRoleServiceImpl ..|> ISysRoleService : "实现"
SysRoleController --> SysRole : "使用"
```

图表来源
- [SysRoleController.java:50-330](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/controller/SysRoleController.java#L50-L330)
- [ISysRoleService.java:17-185](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/ISysRoleService.java#L17-L185)
- [SysRoleServiceImpl.java:48-575](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/impl/SysRoleServiceImpl.java#L48-L575)
- [SysRole.java:31-212](file://staitech-api/staitech-api-system/src/main/java/zh-cn/staitech/system/api/domain/SysRole.java#L31-L212)

章节来源
- [SysRoleController.java:50-330](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/controller/SysRoleController.java#L50-L330)
- [ISysRoleService.java:17-185](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/ISysRoleService.java#L17-L185)
- [SysRoleServiceImpl.java:48-575](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/impl/SysRoleServiceImpl.java#L48-L575)
- [SysRole.java:31-212](file://staitech-api/staitech-api-system/src/main/java/zh-cn/staitech/system/api/domain/SysRole.java#L31-L212)

## 性能考量
- 分页查询：列表接口支持分页，建议前端传入合理的pageNum与pageSize，避免一次性加载过多数据
- 批量操作：批量授权/取消授权采用批量SQL执行，减少网络往返
- 菜单展开：当包含特定父节点时会递归展开子节点，注意menuIds规模，避免过大导致性能问题
- 缓存与国际化：角色级别/状态名称在服务层按语言环境转换，避免重复计算

## 故障排查指南
- 参数校验失败
  - 角色名称/英文名长度或格式不符
  - 权限标识为空或超长
  - 角色名称/权限标识重复
- 权限不足
  - 缺少对应权限注解（如system:role:add/edit/status/remove等）
- 数据范围限制
  - 非管理员尝试访问无数据范围的角色详情
- 状态与绑定约束
  - 启用状态的角色被用户绑定时无法删除
  - 启用状态的角色不可直接删除（需先取消用户绑定或停用）
- 菜单/数据权限异常
  - 特定角色key会自动注入额外菜单ID，确认预期行为
  - 数据权限更新后需确认deptIds正确性

章节来源
- [SysRoleController.java:93-174](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/controller/SysRoleController.java#L93-L174)
- [SysRoleServiceImpl.java:185-223](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/impl/SysRoleServiceImpl.java#L185-L223)
- [SysRoleServiceImpl.java:242-252](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/impl/SysRoleServiceImpl.java#L242-L252)
- [SysRoleServiceImpl.java:322-338](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/impl/SysRoleServiceImpl.java#L322-L338)
- [SysRoleServiceImpl.java:463-479](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/service/impl/SysRoleServiceImpl.java#L463-L479)

## 结论
角色管理模块提供了完善的角色全生命周期管理与权限分配能力，结合数据范围校验、批量操作与审计日志，满足多租户与多组织场景下的权限控制需求。通过清晰的接口划分与严格的参数校验，保障了系统的安全性与稳定性。

## 附录

### 角色业务字段说明
- 角色ID：唯一标识
- 角色名称/英文名：中英文展示
- 权限标识：角色权限键，唯一
- 角色级别：系统级别/专题级别（枚举映射）
- 角色状态：启用/禁用（枚举映射）
- 角色编号：系统生成的排序编号
- 备注：角色描述
- 功能权限：菜单ID数组
- 数据范围：与数据权限相关（隐藏字段）
- 部门组：数据权限涉及的部门ID数组（隐藏字段）

章节来源
- [SysRole.java:34-212](file://staitech-api/staitech-api-system/src/main/java/zh-cn/staitech/system/api/domain/SysRole.java#L34-L212)
- [RoleLevel.java:13-50](file://staitech-common/staitech-common-core/src/main/java/zh-cn/staitech/common/core/enums/RoleLevel.java#L13-L50)
- [RoleStatus.java:13-52](file://staitech-common/staitech-common-core/src/main/java/zh-cn/staitech/common/core/enums/RoleStatus.java#L13-L52)
- [SysRoleConstant.java:17-42](file://staitech-common/staitech-common-core/src/main/java/zh-cn/staitech/common/core/constant/SysRoleConstant.java#L17-L42)

### 角色继承与匹配
- 角色匹配工具：通过SecurityUtils获取当前用户角色，判断是否为特定角色（如质量管理员、数字阅片管理员等）
- 用途：在业务逻辑中进行细粒度权限判断

章节来源
- [SysRoleUtils.java:8-53](file://staitech-modules/staitech-system/src/main/java/zh-cn/staitech/system/utils/SysRoleUtils.java#L8-L53)