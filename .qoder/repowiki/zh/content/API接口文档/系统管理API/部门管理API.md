# 部门管理API

<cite>
**本文档引用的文件**
- [SysDeptController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java)
- [ISysDeptService.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysDeptService.java)
- [SysDeptServiceImpl.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDeptServiceImpl.java)
- [SysDeptMapper.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/SysDeptMapper.java)
- [SysDeptMapper.xml](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysDeptMapper.xml)
- [SysDept.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysDept.java)
- [TreeSelect.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/TreeSelect.java)
- [UserConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/UserConstants.java)
- [messages_zh.properties](file://staitech-modules/staitech-system/src/main/resources/i18n/messages_zh.properties)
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
本文件为部门管理模块的完整API接口文档，覆盖部门列表查询、部门树形结构获取、部门详情获取、部门新增、部门修改、部门删除等核心功能。重点说明部门树形结构的递归查询与层级关系处理机制，明确请求参数、业务校验规则（如部门名称唯一性、父级部门状态、禁止自指等），并提供数据权限控制与组织架构管理的最佳实践建议。

## 项目结构
部门管理模块采用经典的分层架构：
- 控制器层：负责HTTP接口暴露与权限校验
- 服务层：封装业务逻辑，处理树形构建、数据权限、父子关系维护
- 数据访问层：MyBatis映射SQL，执行数据库操作
- 领域模型：SysDept描述部门实体及其树形结构
- 前端树结构：TreeSelect用于前端下拉树渲染

```mermaid
graph TB
C["控制器<br/>SysDeptController"] --> S["服务接口<br/>ISysDeptService"]
S --> IMPL["服务实现<br/>SysDeptServiceImpl"]
IMPL --> M["数据访问接口<br/>SysDeptMapper"]
M --> XML["数据访问映射<br/>SysDeptMapper.xml"]
IMPL --> MODEL["领域模型<br/>SysDept"]
IMPL --> VO["前端树结构<br/>TreeSelect"]
```

图表来源
- [SysDeptController.java:1-145](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java#L1-145)
- [ISysDeptService.java:1-117](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysDeptService.java#L1-117)
- [SysDeptServiceImpl.java:1-297](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDeptServiceImpl.java#L1-297)
- [SysDeptMapper.java:1-119](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/SysDeptMapper.java#L1-119)
- [SysDeptMapper.xml:1-157](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysDeptMapper.xml#L1-157)
- [SysDept.java:1-218](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysDept.java#L1-218)
- [TreeSelect.java:1-57](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/TreeSelect.java#L1-57)

章节来源
- [SysDeptController.java:1-145](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java#L1-145)
- [SysDeptServiceImpl.java:1-297](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDeptServiceImpl.java#L1-297)
- [SysDeptMapper.xml:1-157](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysDeptMapper.xml#L1-157)

## 核心组件
- 控制器：提供REST接口，进行权限校验与参数接收，调用服务层完成业务处理
- 服务接口与实现：负责树形构建、数据权限校验、父子关系维护、唯一性校验、状态联动等
- 数据访问接口与映射：封装SQL查询与更新，支持祖先路径（ancestors）的层级查询与批量更新
- 领域模型：SysDept包含部门基本信息、祖先路径、子部门集合等
- 前端树结构：TreeSelect用于将树形结构转换为前端可识别的下拉树

章节来源
- [ISysDeptService.java:1-117](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysDeptService.java#L1-117)
- [SysDeptServiceImpl.java:1-297](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDeptServiceImpl.java#L1-297)
- [SysDeptMapper.java:1-119](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/SysDeptMapper.java#L1-119)
- [SysDeptMapper.xml:1-157](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysDeptMapper.xml#L1-157)
- [SysDept.java:1-218](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysDept.java#L1-218)
- [TreeSelect.java:1-57](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/TreeSelect.java#L1-57)

## 架构总览
部门管理API遵循“控制器-服务-数据访问-数据库”的分层设计，树形结构通过祖先路径（ancestors）存储与查询，支持多级嵌套与快速查找；服务层在新增、修改时维护祖先路径与子部门的祖先替换，并在启用时联动启用上级部门。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Ctrl as "SysDeptController"
participant Svc as "ISysDeptService"
participant Impl as "SysDeptServiceImpl"
participant Mapper as "SysDeptMapper"
participant DB as "数据库"
Client->>Ctrl : GET /dept/list
Ctrl->>Svc : selectDeptList(dept)
Svc->>Impl : selectDeptList(dept)
Impl->>Mapper : selectDeptList(dept)
Mapper->>DB : 查询部门列表
DB-->>Mapper : 返回结果
Mapper-->>Impl : 部门列表
Impl-->>Svc : 部门列表
Svc-->>Ctrl : 部门列表
Ctrl-->>Client : 200 OK + 数据
Client->>Ctrl : POST /dept (新增)
Ctrl->>Svc : checkDeptNameUnique(dept)
Svc->>Impl : checkDeptNameUnique(dept)
Impl->>Mapper : checkDeptNameUnique(dept)
Mapper->>DB : 唯一性校验
DB-->>Mapper : 校验结果
Mapper-->>Impl : 校验结果
Impl-->>Svc : 校验结果
Svc-->>Ctrl : 校验结果
Ctrl->>Svc : insertDept(dept)
Svc->>Impl : insertDept(dept)
Impl->>Mapper : insertDept(dept)
Mapper->>DB : 插入部门
DB-->>Mapper : 影响行数
Mapper-->>Impl : 影响行数
Impl-->>Svc : 影响行数
Svc-->>Ctrl : 影响行数
Ctrl-->>Client : 200 OK + 结果
```

图表来源
- [SysDeptController.java:35-106](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java#L35-106)
- [ISysDeptService.java:14-116](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysDeptService.java#L14-116)
- [SysDeptServiceImpl.java:45-195](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDeptServiceImpl.java#L45-195)
- [SysDeptMapper.xml:30-114](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysDeptMapper.xml#L30-114)

## 详细组件分析

### 接口清单与规范

- 获取部门列表
  - 方法：GET
  - 路径：/dept/list
  - 权限：system:dept:list
  - 请求参数：支持按部门名称、状态、父部门ID等条件过滤（由服务层传入查询对象）
  - 返回：AjaxResult，包含部门列表
  - 说明：服务层应用数据范围注解，自动过滤可见范围内的部门

- 排除指定节点的部门列表
  - 方法：GET
  - 路径：/dept/list/exclude/{deptId}
  - 权限：system:dept:list
  - 参数：deptId（路径变量）
  - 返回：AjaxResult，排除当前节点及其子孙后的部门列表
  - 说明：基于祖先字符串判断是否包含目标节点

- 获取部门详情
  - 方法：GET
  - 路径：/dept/{deptId}
  - 权限：system:dept:query
  - 参数：deptId（路径变量）
  - 返回：AjaxResult，包含部门详情
  - 说明：先进行数据权限校验，再查询详情

- 获取部门下拉树
  - 方法：GET
  - 路径：/dept/treeselect
  - 权限：无（通常用于前端选择）
  - 参数：同列表查询
  - 返回：AjaxResult，包含树形结构的下拉树
  - 说明：将树形结构转换为TreeSelect格式

- 加载角色对应的部门树（含已选项）
  - 方法：GET
  - 路径：/dept/roleDeptTreeselect/{roleId}
  - 权限：system:dept:list
  - 参数：roleId（路径变量）
  - 返回：AjaxResult，包含checkedKeys（已选部门ID列表）与depts（树形结构）
  - 说明：根据角色ID查询已关联的部门ID，并生成树形结构

- 新增部门
  - 方法：POST
  - 路径：/dept
  - 权限：system:dept:add
  - 请求体：SysDept（JSON）
  - 校验：部门名称唯一性、父部门状态必须为正常
  - 返回：AjaxResult，包含新增结果
  - 说明：新增时会拼接祖先路径（父级祖先+父级ID）

- 修改部门
  - 方法：PUT
  - 路径：/dept
  - 权限：system:dept:edit
  - 请求体：SysDept（JSON）
  - 校验：名称唯一性、禁止将部门设为自己的父级、若停用则需确保无正常子部门
  - 返回：AjaxResult，包含修改结果
  - 说明：修改父级时会重算祖先路径，并递归更新子部门祖先路径；启用时联动启用上级部门

- 删除部门
  - 方法：DELETE
  - 路径：/dept/{deptId}
  - 权限：system:dept:remove
  - 参数：deptId（路径变量）
  - 校验：无下级部门、无绑定用户、数据权限校验
  - 返回：AjaxResult，包含删除结果
  - 说明：采用逻辑删除（标记del_flag=2）

章节来源
- [SysDeptController.java:35-143](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java#L35-143)
- [SysDeptServiceImpl.java:186-259](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDeptServiceImpl.java#L186-259)
- [SysDeptMapper.xml:30-155](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysDeptMapper.xml#L30-155)

### 部门树形结构与层级关系处理

- 祖先路径（ancestors）设计
  - 每个部门保存其祖先ID序列，使用逗号分隔，便于快速判断层级关系与后代数量
  - 新增：父部门祖先串 + 父部门ID
  - 修改：当变更父级时，递归更新子部门的祖先路径（将旧祖先前缀替换为新祖先前缀）
  - 查询：使用find_in_set函数按祖先路径查询子孙

- 树形构建算法
  - 服务层先收集所有部门ID，找出根节点（父ID不在ID集合中的节点）
  - 对每个根节点递归构建子树，直到叶子节点
  - 若未找到根节点，默认返回原列表

```mermaid
flowchart TD
Start(["开始"]) --> Load["加载部门列表"]
Load --> Collect["收集所有部门ID"]
Collect --> Roots["筛选根节点父ID不在ID集合中"]
Roots --> Loop{"遍历根节点"}
Loop --> |有| Recur["递归构建子树<br/>设置children"]
Recur --> Loop
Loop --> |无| Return["返回树形列表"]
```

图表来源
- [SysDeptServiceImpl.java:57-75](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDeptServiceImpl.java#L57-75)
- [SysDeptServiceImpl.java:264-295](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDeptServiceImpl.java#L264-295)

- 子部门祖先路径更新流程
  - 计算新旧祖先前缀
  - 查询所有直接子部门
  - 将子部门祖先路径中的旧前缀替换为新前缀
  - 批量更新子部门祖先路径

```mermaid
sequenceDiagram
participant Svc as "SysDeptServiceImpl"
participant Mapper as "SysDeptMapper"
participant DB as "数据库"
Svc->>Mapper : selectChildrenDeptById(deptId)
Mapper->>DB : 查询直接子部门
DB-->>Mapper : 子部门列表
Mapper-->>Svc : 子部门列表
Svc->>Svc : 替换祖先前缀
Svc->>Mapper : updateDeptChildren(depts)
Mapper->>DB : 批量更新祖先路径
DB-->>Mapper : 更新成功
Mapper-->>Svc : 更新结果
```

图表来源
- [SysDeptServiceImpl.java:240-248](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDeptServiceImpl.java#L240-248)
- [SysDeptMapper.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/SysDeptMapper.java#L45)
- [SysDeptMapper.xml:133-144](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysDeptMapper.xml#L133-144)

### 数据模型与字段说明

- SysDept实体字段
  - deptId：部门ID（主键）
  - parentId：父部门ID
  - ancestors：祖先ID序列（逗号分隔）
  - deptName：部门名称（必填，长度限制）
  - orderNum：显示顺序（必填）
  - leader：负责人
  - phone：联系电话（长度限制）
  - email：邮箱（格式与长度限制）
  - status：部门状态（0正常，1停用）
  - delFlag：删除标志（0存在，2删除）
  - parentName：父部门名称
  - children：子部门集合（树形结构）

- TreeSelect前端树结构
  - menuId：节点ID
  - menuName：节点名称
  - children：子节点列表（TreeSelect）

章节来源
- [SysDept.java:20-218](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysDept.java#L20-218)
- [TreeSelect.java:20-57](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/TreeSelect.java#L20-57)

### 业务校验与规则

- 名称唯一性校验
  - 同一父部门下部门名称唯一
  - 新增/修改均进行唯一性检查

- 父级部门状态约束
  - 新增时父部门状态必须为正常，否则拒绝新增

- 禁止自指
  - 禁止将部门设置为自己的父级

- 停用规则
  - 停用部门时，需确保其下无“正常”状态的子部门

- 删除规则
  - 删除前需确保无下级部门、无绑定用户
  - 支持数据权限校验，非管理员仅能操作可见范围内的部门

- 启用联动
  - 启用部门时，自动启用其祖先路径上的所有上级部门

章节来源
- [SysDeptServiceImpl.java:186-259](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDeptServiceImpl.java#L186-259)
- [SysDeptController.java:114-143](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java#L114-143)
- [UserConstants.java:45-52](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/UserConstants.java#L45-52)
- [messages_zh.properties:7-13](file://staitech-modules/staitech-system/src/main/resources/i18n/messages_zh.properties#L7-13)

### 数据权限控制与最佳实践

- 数据范围过滤
  - 服务层使用数据范围注解，自动在SQL中注入数据范围条件，确保用户只能看到授权范围内的部门

- 数据权限校验
  - 控制器在查询/修改/删除前调用数据权限校验，若无权限则抛出异常

- 最佳实践
  - 严格区分“正常/停用”状态，避免跨状态的非法操作
  - 在批量变更父级或启用状态时，注意祖先路径的替换与上级部门联动启用
  - 使用下拉树接口时，结合角色已选项，提升前端交互体验

章节来源
- [ISysDeptService.java:46-49](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysDeptService.java#L46-49)
- [SysDeptServiceImpl.java:46-49](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDeptServiceImpl.java#L46-49)
- [SysDeptServiceImpl.java:168-178](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDeptServiceImpl.java#L168-178)

## 依赖关系分析

```mermaid
classDiagram
class SysDeptController {
+list(dept)
+excludeChild(deptId)
+getInfo(deptId)
+treeselect(dept)
+roleDeptTreeselect(roleId)
+add(dept)
+edit(dept)
+remove(deptId)
}
class ISysDeptService {
+selectDeptList(dept)
+buildDeptTree(depts)
+buildDeptTreeSelect(depts)
+selectDeptListByRoleId(roleId)
+selectDeptById(deptId)
+selectNormalChildrenDeptById(deptId)
+hasChildByDeptId(deptId)
+checkDeptExistUser(deptId)
+checkDeptNameUnique(dept)
+checkDeptDataScope(deptId)
+insertDept(dept)
+updateDept(dept)
+deleteDeptById(deptId)
}
class SysDeptServiceImpl {
+selectDeptList(dept)
+buildDeptTree(depts)
+buildDeptTreeSelect(depts)
+selectDeptListByRoleId(roleId)
+selectDeptById(deptId)
+selectNormalChildrenDeptById(deptId)
+hasChildByDeptId(deptId)
+checkDeptExistUser(deptId)
+checkDeptNameUnique(dept)
+checkDeptDataScope(deptId)
+insertDept(dept)
+updateDept(dept)
+deleteDeptById(deptId)
-recursionFn(list, t)
-getChildList(list, t)
-hasChild(list, t)
-updateDeptChildren(deptId, newAncestors, oldAncestors)
-updateParentDeptStatusNormal(dept)
}
class SysDeptMapper {
+selectDeptList(dept)
+selectDeptListByRoleId(roleId, deptCheckStrictly)
+selectDeptById(deptId)
+selectChildrenDeptById(deptId)
+selectNormalChildrenDeptById(deptId)
+hasChildByDeptId(deptId)
+checkDeptExistUser(deptId)
+checkDeptNameUnique(deptName, parentId)
+insertDept(dept)
+updateDept(dept)
+updateDeptStatusNormal(deptIds)
+updateDeptChildren(depts)
+deleteDeptById(deptId)
}
class SysDept {
+deptId
+parentId
+ancestors
+deptName
+orderNum
+leader
+phone
+email
+status
+delFlag
+parentName
+children
}
class TreeSelect {
+menuId
+menuName
+children
}
SysDeptController --> ISysDeptService : "依赖"
ISysDeptService <|.. SysDeptServiceImpl : "实现"
SysDeptServiceImpl --> SysDeptMapper : "调用"
SysDeptServiceImpl --> SysDept : "使用"
SysDeptServiceImpl --> TreeSelect : "转换"
SysDeptMapper --> SysDept : "映射"
```

图表来源
- [SysDeptController.java:1-145](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java#L1-145)
- [ISysDeptService.java:1-117](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysDeptService.java#L1-117)
- [SysDeptServiceImpl.java:1-297](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDeptServiceImpl.java#L1-297)
- [SysDeptMapper.java:1-119](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/SysDeptMapper.java#L1-119)
- [SysDept.java:1-218](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysDept.java#L1-218)
- [TreeSelect.java:1-57](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/TreeSelect.java#L1-57)

## 性能考虑
- 树形构建
  - 递归构建子树的时间复杂度为O(N)，其中N为部门总数；建议在数据量较大时配合分页与缓存
- 祖先路径更新
  - 批量更新子部门祖先路径使用MyBatis的foreach批量更新，减少多次往返
- SQL优化
  - 使用find_in_set进行祖先路径查询，建议在ancestors字段上建立合适的索引策略（如组合索引parent_id, ancestors）
- 数据范围过滤
  - 数据范围注解在SQL中注入条件，避免额外的Java侧过滤，减少内存占用

## 故障排查指南
- 新增失败：父部门状态非正常
  - 现象：新增部门时报错提示父部门不可用
  - 处理：确认父部门状态为正常后再新增
- 修改失败：名称重复或自指
  - 现象：修改部门时报名称重复或“上级部门不能是自己”
  - 处理：修改名称或父级ID，确保唯一性与非自指
- 停用失败：存在未停用的子部门
  - 现象：停用部门时报“包含未停用的子部门”
  - 处理：先停用或删除所有子部门
- 删除失败：存在下级部门或绑定用户
  - 现象：删除部门时报“存在下级部门/存在用户”
  - 处理：先清理下级部门与用户绑定关系
- 数据权限不足
  - 现象：查询/修改/删除时报“不允许操作该部门”
  - 处理：确认当前用户的数据范围权限或联系管理员

章节来源
- [SysDeptController.java:114-143](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java#L114-143)
- [SysDeptServiceImpl.java:186-259](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysDeptServiceImpl.java#L186-259)
- [messages_zh.properties:7-13](file://staitech-modules/staitech-system/src/main/resources/i18n/messages_zh.properties#L7-13)

## 结论
部门管理API通过清晰的分层设计与完善的业务校验，提供了稳定可靠的组织架构管理能力。树形结构采用祖先路径存储，既保证了查询效率，又便于维护层级关系。配合数据权限与状态联动机制，能够满足复杂组织场景下的权限控制与状态一致性需求。建议在生产环境中结合缓存与索引策略进一步优化性能，并持续完善前端交互与错误提示。

## 附录

### 接口一览表
- GET /dept/list：部门列表查询
- GET /dept/list/exclude/{deptId}：排除指定节点的部门列表
- GET /dept/{deptId}：部门详情
- GET /dept/treeselect：部门下拉树
- GET /dept/roleDeptTreeselect/{roleId}：角色部门树（含已选项）
- POST /dept：新增部门
- PUT /dept：修改部门
- DELETE /dept/{deptId}：删除部门

章节来源
- [SysDeptController.java:35-143](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysDeptController.java#L35-143)