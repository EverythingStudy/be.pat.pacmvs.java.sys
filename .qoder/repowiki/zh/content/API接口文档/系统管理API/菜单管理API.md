# 菜单管理API

<cite>
**本文档引用的文件**
- [SysMenuController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java)
- [ISysMenuService.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysMenuService.java)
- [SysMenuServiceImpl.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java)
- [SysMenu.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysMenu.java)
- [SysMenuMapper.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/SysMenuMapper.java)
- [SysMenuMapper.xml](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysMenuMapper.xml)
- [RouterVo.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/RouterVo.java)
- [MetaVo.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/MetaVo.java)
- [MenuTreeByUserIdOut.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/MenuTreeByUserIdOut.java)
- [TreeSelect.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/TreeSelect.java)
- [UserConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/UserConstants.java)
- [Constants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/Constants.java)
- [SysRoleMenuMapper.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/SysRoleMenuMapper.java)
- [ISysRoleService.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysRoleService.java)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能考虑](#性能考虑)
8. [故障排除指南](#故障排除指南)
9. [结论](#结论)

## 简介
本文件为菜单管理模块的全面API接口文档，覆盖菜单列表查询、菜单树形结构获取、菜单详情获取、菜单新增、菜单修改、菜单删除等核心能力。重点阐述菜单树形结构的递归查询与构建流程、路由生成机制、菜单类型与字段语义、菜单与角色权限的关联关系、动态路由生成逻辑，以及菜单排序、显示隐藏、外链跳转等高级功能的使用方法。同时解释前端路由与权限控制的实现原理，帮助前后端协同开发与集成。

## 项目结构
菜单管理模块位于系统模块中，采用典型的分层架构：
- 控制器层：提供REST接口，负责接收请求、鉴权与响应封装
- 服务层：定义业务接口与实现，处理菜单树构建、路由生成、权限校验等
- 数据访问层：MyBatis映射器与XML SQL，负责数据库读写
- 领域模型与VO：SysMenu、RouterVo、MetaVo、TreeSelect等，承载数据与传输结构
- 常量与工具：UserConstants、Constants等，统一语义与规则

```mermaid
graph TB
Controller["SysMenuController<br/>REST控制器"] --> Service["ISysMenuService<br/>菜单业务接口"]
Service --> Impl["SysMenuServiceImpl<br/>菜单业务实现"]
Impl --> Mapper["SysMenuMapper<br/>MyBatis映射器"]
Mapper --> XML["SysMenuMapper.xml<br/>SQL映射"]
Impl --> RoleMenuMapper["SysRoleMenuMapper<br/>角色-菜单关联"]
Impl --> Domain["SysMenu<br/>菜单实体"]
Impl --> VO1["RouterVo<br/>路由视图"]
Impl --> VO2["MetaVo<br/>路由元信息"]
Impl --> VO3["TreeSelect<br/>树选择视图"]
```

**图表来源**
- [SysMenuController.java:37-243](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L37-L243)
- [ISysMenuService.java:16-158](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysMenuService.java#L16-L158)
- [SysMenuServiceImpl.java:36-536](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L36-L536)
- [SysMenuMapper.java:14-134](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/SysMenuMapper.java#L14-L134)
- [SysMenuMapper.xml:5-394](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysMenuMapper.xml#L5-L394)
- [SysMenu.java:30-439](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysMenu.java#L30-L439)
- [RouterVo.java:14-226](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/RouterVo.java#L14-L226)
- [MetaVo.java:11-212](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/MetaVo.java#L11-L212)
- [TreeSelect.java:23-57](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/TreeSelect.java#L23-L57)

**章节来源**
- [SysMenuController.java:37-243](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L37-L243)
- [SysMenuServiceImpl.java:36-536](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L36-L536)

## 核心组件
- SysMenuController：提供菜单管理REST接口，包括列表、树形、详情、新增、修改、删除、路由信息等
- ISysMenuService：定义菜单业务接口，涵盖查询、构建树、构建路由、权限查询、校验等
- SysMenuServiceImpl：实现业务逻辑，包括菜单树递归构建、路由生成、外链与内链处理、权限解析
- SysMenuMapper/SysMenuMapper.xml：数据访问层，提供菜单查询、插入、更新、删除、权限查询等SQL
- SysMenu：菜单实体，包含菜单ID、名称、父ID、排序、路由地址、组件、参数、类型、可见性、状态、权限字符串、图标、功能模块标识等字段
- RouterVo/MetaVo：路由视图对象，承载前端路由所需结构与元信息
- TreeSelect：树选择视图，用于下拉树结构
- UserConstants/Constants：常量定义，统一菜单类型、外链、缓存、权限等语义

**章节来源**
- [SysMenuController.java:37-243](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L37-L243)
- [ISysMenuService.java:16-158](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysMenuService.java#L16-L158)
- [SysMenuServiceImpl.java:36-536](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L36-L536)
- [SysMenu.java:30-439](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysMenu.java#L30-L439)
- [RouterVo.java:14-226](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/RouterVo.java#L14-L226)
- [MetaVo.java:11-212](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/MetaVo.java#L11-L212)
- [TreeSelect.java:23-57](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/TreeSelect.java#L23-L57)
- [UserConstants.java:8-130](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/UserConstants.java#L8-L130)
- [Constants.java:8-152](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/Constants.java#L8-L152)

## 架构总览
菜单管理的典型调用链路如下：

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Controller as "SysMenuController"
participant Service as "ISysMenuService/SysMenuServiceImpl"
participant Mapper as "SysMenuMapper"
participant XML as "SysMenuMapper.xml"
participant RoleMenu as "SysRoleMenuMapper"
Client->>Controller : GET /menu/list
Controller->>Service : selectMenuList(menu, userId)
Service->>Mapper : selectMenuList(...)
Mapper->>XML : 执行SQL
XML-->>Mapper : 菜单列表
Mapper-->>Service : 菜单列表
Service-->>Controller : 菜单列表
Controller-->>Client : AjaxResult
Client->>Controller : GET /menu/getRouters
Controller->>Service : getRouters(userId)
Service->>Mapper : selectMenuTreeByUser(userId)
Mapper->>XML : 执行SQL
XML-->>Mapper : 菜单树
Mapper-->>Service : 菜单树
Service->>Service : buildMenus(菜单树)
Service-->>Controller : 路由列表(RouterVo)
Controller-->>Client : R<List<RouterVo>>
```

**图表来源**
- [SysMenuController.java:48-189](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L48-L189)
- [SysMenuServiceImpl.java:54-536](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L54-L536)
- [SysMenuMapper.java:14-134](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/SysMenuMapper.java#L14-L134)
- [SysMenuMapper.xml:59-394](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysMenuMapper.xml#L59-L394)

## 详细组件分析

### 接口总览与字段说明
- 接口路径前缀：/menu
- 主要接口：
  - GET /menu/list：获取菜单列表（支持按名称、可见性、状态过滤）
  - GET /menu/treeselect：获取菜单下拉树列表
  - GET /menu/roleMenuTreeSelect/{roleId}：获取角色菜单树（含已勾选项）
  - GET /menu/roleMenuTreeselects/{roleId}：加载对应角色菜单列表树
  - GET /menu/{menuId}：根据菜单ID获取详情
  - POST /menu：新增菜单
  - PUT /menu：修改菜单
  - DELETE /menu/{menuId}：删除菜单
  - GET /menu/getRouters：获取路由信息（构建前端路由）
  - GET /menu/getRoutersCustom：获取路由信息（角色编辑场景定制）
  - GET /menu/getList：获取菜单列表（按用户）
  - GET /menu/getListExt：获取菜单列表-功能模块（扩展）

- 关键字段说明（SysMenu）：
  - 菜单ID：menuId
  - 菜单名称：menuName
  - 英文名称：menuNameEn
  - 父菜单ID：parentId
  - 显示顺序：orderNum
  - 路由地址：path
  - 组件路径：component
  - 路由参数：query
  - 是否外链：isFrame（0是外链，1否）
  - 是否缓存：isCache（0缓存，1不缓存）
  - 菜单类型：menuType（M目录，C菜单，F按钮）
  - 显示状态：visible（0显示，1隐藏）
  - 菜单状态：status（0显示，1隐藏）
  - 权限标识：perms
  - 菜单图标：icon
  - 功能模块标识：isFunctionalModules（0是功能模块，1不是）
  - 页面布局控制：fullWidth、noFit、noHeader
  - 子菜单：children（运行时构建）

- 路由视图（RouterVo）：
  - 路由名称：name
  - 路由地址：path
  - 是否隐藏：hidden
  - 重定向：redirect
  - 组件：component
  - 路由参数：query
  - 嵌套显示：alwaysShow
  - 元信息：meta（title、icon、noCache、link、menuId、parentId、perms、fullWidth、noFit、noHeader）
  - 子路由：children
  - 菜单ID：menuId
  - 父ID：parentId
  - 权限标识：perms
  - 菜单名称：menuName
  - 菜单类型：menuType
  - 功能模块标识：isFunctionalModules

- 路由元信息（MetaVo）：
  - 标题：title
  - 图标：icon
  - 不缓存：noCache
  - 外链：link
  - 菜单ID：menuId
  - 父ID：parentId
  - 权限标识：perms
  - 页面布局控制：fullWidth、noFit、noHeader

- 树选择视图（TreeSelect）：
  - 节点ID：menuId
  - 节点名称：menuName
  - 子节点：children

**章节来源**
- [SysMenuController.java:48-243](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L48-L243)
- [SysMenu.java:30-439](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysMenu.java#L30-L439)
- [RouterVo.java:14-226](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/RouterVo.java#L14-L226)
- [MetaVo.java:11-212](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/MetaVo.java#L11-L212)
- [TreeSelect.java:23-57](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/TreeSelect.java#L23-L57)

### 菜单树形结构递归查询与构建
- 递归构建流程：
  - 从数据库查询所有菜单或按用户过滤后的菜单
  - 通过getChildPerms与recursionFn递归构建父子关系
  - buildMenuTree基于父ID集合判断顶级节点，再递归展开
  - buildMenuTreeSelect将树转换为下拉树结构（TreeSelect）

```mermaid
flowchart TD
Start(["开始"]) --> Fetch["查询菜单列表<br/>selectMenuTreeAll 或 selectMenuTreeByUserId"]
Fetch --> Filter["过滤状态与类型<br/>status=0, menu_type in (M,C,F)"]
Filter --> BuildTop["构建顶级节点集合<br/>父ID不在列表中"]
BuildTop --> Recur["递归函数 recursionFn<br/>查找子节点并挂载"]
Recur --> Done(["完成"])
```

**图表来源**
- [SysMenuServiceImpl.java:447-497](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L447-L497)
- [SysMenuMapper.xml:75-162](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysMenuMapper.xml#L75-L162)

**章节来源**
- [SysMenuServiceImpl.java:447-497](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L447-L497)
- [SysMenuMapper.xml:75-162](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysMenuMapper.xml#L75-L162)

### 路由生成机制与动态路由
- 路由生成步骤：
  - 获取用户可访问的菜单树（管理员与普通用户分别走不同SQL）
  - 通过buildMenus将SysMenu转换为RouterVo
  - 根据菜单类型、外链、内链、父ID等规则生成路由路径、组件、重定向、嵌套结构
  - MetaVo承载标题、图标、缓存策略、权限标识与页面布局控制

- 关键规则：
  - 外链判断：isFrame=0且path为http(s)开头
  - 内链替换：移除http://或https://前缀
  - 一级目录与菜单的区别：父ID为0且类型为目录时的路径处理
  - 组件选择：根据是否外链、是否内链、是否父视图决定组件

```mermaid
flowchart TD
S(["开始"]) --> GetMenus["获取菜单树<br/>selectMenuTreeByUser 或 selectMenuTrees"]
GetMenus --> BuildRouters["buildMenus 转换为 RouterVo"]
BuildRouters --> TypeCheck{"菜单类型与外链判断"}
TypeCheck --> |外链| FrameRoute["外链路由处理<br/>设置组件与路径"]
TypeCheck --> |内链| InnerRoute["内链路由处理<br/>替换前缀"]
TypeCheck --> |目录/菜单| NormalRoute["常规路由处理<br/>路径与组件"]
NormalRoute --> ChildrenCheck{"是否存在子节点"}
ChildrenCheck --> |有| Nest["设置 alwaysShow/redirect/children"]
ChildrenCheck --> |无| Single["单路由"]
FrameRoute --> Output(["输出路由列表"])
InnerRoute --> Output
Nest --> Output
Single --> Output
```

**图表来源**
- [SysMenuServiceImpl.java:155-227](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L155-L227)
- [SysMenuMapper.xml:332-392](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysMenuMapper.xml#L332-L392)

**章节来源**
- [SysMenuServiceImpl.java:155-227](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L155-L227)
- [SysMenuMapper.xml:332-392](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysMenuMapper.xml#L332-L392)

### 菜单与角色权限的关联关系
- 角色-菜单关联：
  - 通过SysRoleMenuMapper检查菜单是否被角色使用
  - 通过SysMenuMapper.selectMenuListByRoleId查询角色已关联的菜单ID列表
  - 通过ISysRoleService获取角色信息与权限集合

- 权限字符串解析：
  - ISysMenuService.selectMenuPermsByUserId按用户查询权限字符串集合
  - SysMenuServiceImpl将逗号分隔的权限字符串拆分为Set<String>

```mermaid
classDiagram
class SysMenuServiceImpl {
+selectMenuPermsByUserId(userId) Set~String~
+selectMenuListByRoleId(roleId) Long[]
}
class SysMenuMapper {
+selectMenuPermsByUserId(userId) String[]
+selectMenuListByRoleId(roleId) Long[]
}
class SysRoleMenuMapper {
+checkMenuExistRole(menuId) int
}
class ISysRoleService {
+selectRoleById(roleId) SysRole
}
SysMenuServiceImpl --> SysMenuMapper : "查询权限/菜单"
SysMenuServiceImpl --> SysRoleMenuMapper : "检查菜单使用"
SysMenuServiceImpl --> ISysRoleService : "角色信息"
```

**图表来源**
- [SysMenuServiceImpl.java:84-147](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L84-L147)
- [SysMenuMapper.java:14-134](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/SysMenuMapper.java#L14-L134)
- [SysRoleMenuMapper.java:12-45](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/SysRoleMenuMapper.java#L12-L45)
- [ISysRoleService.java:17-185](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysRoleService.java#L17-L185)

**章节来源**
- [SysMenuServiceImpl.java:84-147](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L84-L147)
- [SysMenuMapper.java:14-134](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/SysMenuMapper.java#L14-L134)
- [SysRoleMenuMapper.java:12-45](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/SysRoleMenuMapper.java#L12-L45)
- [ISysRoleService.java:17-185](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysRoleService.java#L17-L185)

### API接口详解

#### 获取菜单列表
- 路径：GET /menu/list
- 功能：按条件查询菜单列表（名称模糊匹配、可见性、状态）
- 返回：AjaxResult，包含SysMenu列表
- 关键实现：selectMenuList(menu, userId)，SQL在SysMenuMapper.xml中

**章节来源**
- [SysMenuController.java:48-54](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L48-L54)
- [SysMenuMapper.xml:59-73](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysMenuMapper.xml#L59-L73)

#### 获取菜单树形结构（下拉树）
- 路径：GET /menu/treeselect
- 功能：获取菜单下拉树列表
- 返回：AjaxResult，包含TreeSelect列表
- 关键实现：buildMenuTreeSelect，先构建树再转换为TreeSelect

**章节来源**
- [SysMenuController.java:72-78](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L72-L78)
- [SysMenuServiceImpl.java:262-266](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L262-L266)

#### 获取角色菜单树（含已勾选项）
- 路径：GET /menu/roleMenuTreeSelect/{roleId}
- 功能：获取指定角色的菜单树，并标注已勾选项
- 返回：R<RoleMenuTreeSelectOut>，包含menus与checkedKeys
- 关键实现：selectMenuListByRoleId + buildMenuTreeSelect

**章节来源**
- [SysMenuController.java:106-121](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L106-L121)
- [SysMenuServiceImpl.java:143-147](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L143-L147)

#### 加载对应角色菜单列表树
- 路径：GET /menu/roleMenuTreeselects/{roleId}
- 功能：加载指定角色的菜单列表树
- 返回：AjaxResult，包含menus字段
- 关键实现：selectMenuListByRoleId + selectMenuById循环组装

**章节来源**
- [SysMenuController.java:86-98](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L86-L98)
- [SysMenuServiceImpl.java:143-147](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L143-L147)

#### 获取菜单详情
- 路径：GET /menu/{menuId}
- 功能：根据菜单ID获取详情
- 返回：AjaxResult，包含SysMenu
- 关键实现：selectMenuById

**章节来源**
- [SysMenuController.java:58-64](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L58-L64)
- [SysMenuMapper.xml:202-205](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysMenuMapper.xml#L202-L205)

#### 新增菜单
- 路径：POST /menu
- 功能：新增菜单，校验名称唯一性、外链URL合法性、图标默认值
- 返回：AjaxResult
- 关键实现：checkMenuNameUnique + insertMenu

**章节来源**
- [SysMenuController.java:123-138](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L123-L138)
- [SysMenuServiceImpl.java:342-350](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L342-L350)
- [SysMenuMapper.xml:248-297](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysMenuMapper.xml#L248-L297)

#### 修改菜单
- 路径：PUT /menu
- 功能：修改菜单，校验名称唯一性、外链URL合法性、自引用校验、图标默认值
- 返回：AjaxResult
- 关键实现：checkMenuNameUnique + updateMenu

**章节来源**
- [SysMenuController.java:140-161](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L140-L161)
- [SysMenuServiceImpl.java:342-350](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L342-L350)
- [SysMenuMapper.xml:218-246](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysMenuMapper.xml#L218-L246)

#### 删除菜单
- 路径：DELETE /menu/{menuId}
- 功能：删除菜单，若存在子节点则拒绝删除
- 返回：AjaxResult
- 关键实现：hasChildByMenuId + deleteMenuById

**章节来源**
- [SysMenuController.java:163-176](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L163-L176)
- [SysMenuServiceImpl.java:285-289](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L285-L289)
- [SysMenuMapper.xml:299-303](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysMenuMapper.xml#L299-L303)

#### 获取路由信息（动态路由）
- 路径：GET /menu/getRouters
- 功能：获取当前用户可访问的路由树
- 返回：R<List<RouterVo>>
- 关键实现：getRouters + buildMenus

**章节来源**
- [SysMenuController.java:183-189](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L183-L189)
- [SysMenuServiceImpl.java:524-536](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L524-L536)

#### 获取路由信息（角色编辑定制）
- 路径：GET /menu/getRoutersCustom
- 功能：获取路由信息（角色编辑场景），进行节点过滤
- 返回：R<List<SysMenu>>
- 关键实现：selectMenuTreeByUserId + filterRouters

**章节来源**
- [SysMenuController.java:191-215](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L191-L215)
- [SysMenuServiceImpl.java:513-522](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L513-L522)

#### 获取菜单列表（按用户）
- 路径：GET /menu/getList
- 功能：获取当前用户可访问的菜单树
- 返回：R<List<SysMenu>>
- 关键实现：selectMenuTreeByUserId + getChildPerms

**章节来源**
- [SysMenuController.java:222-228](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L222-L228)
- [SysMenuServiceImpl.java:102-112](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L102-L112)

#### 获取菜单列表-功能模块（扩展）
- 路径：GET /menu/getListExt
- 功能：获取菜单树与功能模块列表
- 返回：R<MenuTreeByUserIdOut>
- 关键实现：selectMenuTreeByUserIdExt

**章节来源**
- [SysMenuController.java:236-242](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L236-L242)
- [SysMenuServiceImpl.java:121-135](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L121-L135)

### 高级功能与字段使用
- 菜单排序：orderNum字段控制同级排序
- 显示隐藏：visible控制侧边栏显示，status控制菜单启用/停用
- 外链跳转：isFrame=0且path为http(s)时作为外链；内链通过innerLinkReplaceEach移除协议前缀
- 功能模块标识：isFunctionalModules=0表示功能模块，可用于前端模块化展示
- 页面布局控制：fullWidth、noFit、noHeader用于控制页面布局与头部显示
- 权限标识：perms用于前端路由守卫与按钮级权限控制

**章节来源**
- [SysMenu.java:52-106](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/SysMenu.java#L52-L106)
- [SysMenuServiceImpl.java:358-428](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L358-L428)
- [MetaVo.java:90-130](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/domain/vo/MetaVo.java#L90-L130)

## 依赖关系分析

```mermaid
graph LR
Controller["SysMenuController"] --> Service["ISysMenuService"]
Service --> Impl["SysMenuServiceImpl"]
Impl --> Mapper["SysMenuMapper"]
Mapper --> XML["SysMenuMapper.xml"]
Impl --> RoleMenuMapper["SysRoleMenuMapper"]
Impl --> UserConst["UserConstants"]
Impl --> Const["Constants"]
```

**图表来源**
- [SysMenuController.java:37-243](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L37-L243)
- [ISysMenuService.java:16-158](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/ISysMenuService.java#L16-L158)
- [SysMenuServiceImpl.java:36-536](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L36-L536)
- [SysMenuMapper.java:14-134](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/mapper/SysMenuMapper.java#L14-L134)
- [SysMenuMapper.xml:5-394](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysMenuMapper.xml#L5-L394)
- [UserConstants.java:8-130](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/UserConstants.java#L8-L130)
- [Constants.java:8-152](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/Constants.java#L8-L152)

**章节来源**
- [SysMenuServiceImpl.java:36-536](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L36-L536)

## 性能考虑
- SQL层面：
  - 使用DISTINCT避免重复数据
  - 通过status与menu_type过滤减少无效节点
  - 左连接查询保证用户-角色-菜单关联的完整性
- 代码层面：
  - 递归构建时先建立父ID集合，快速定位顶级节点
  - 权限字符串按逗号拆分后放入HashSet，提升去重与查找效率
- 建议：
  - 对高频查询的菜单树进行缓存（如Redis）
  - 合理设置分页参数，避免一次性加载过多节点
  - 外链与内链判断尽量在SQL层完成，减少Java层字符串处理

[本节为通用建议，无需特定文件引用]

## 故障排除指南
- 新增/修改菜单报“名称已存在”：
  - 检查checkMenuNameUnique逻辑，确保同一父节点下名称唯一
  - 确认英文名称menuNameEn也需唯一
- 新增菜单报“外链URL非法”：
  - isFrame=0时，path必须为http(s)开头
- 删除菜单失败：
  - 若存在子节点，hasChildByMenuId返回true，需先删除子节点
- 路由不显示：
  - 检查visible/status字段是否为显示状态
  - 确认用户角色权限是否包含对应perms
- 路由组件异常：
  - isFrame与parentId、menuType组合决定组件选择
  - 内链需移除协议前缀，否则无法正确渲染

**章节来源**
- [SysMenuController.java:123-176](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysMenuController.java#L123-L176)
- [SysMenuServiceImpl.java:342-350](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/service/impl/SysMenuServiceImpl.java#L342-L350)
- [SysMenuMapper.xml:207-211](file://staitech-modules/staitech-system/src/main/resources/mapper/system/SysMenuMapper.xml#L207-L211)

## 结论
菜单管理模块通过清晰的分层设计与完善的业务实现，提供了完整的菜单生命周期管理与动态路由生成能力。其递归构建与路由生成机制既满足了复杂树形结构的展示需求，又兼顾了前端路由的灵活性与权限控制的严谨性。结合角色权限与功能模块标识，能够有效支撑多租户、多角色的菜单与页面布局管理场景。