# API文档工具

<cite>
**本文引用的文件**
- [EnableCustomSwagger2.java](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/annotation/EnableCustomSwagger2.java)
- [SwaggerProperties.java](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerProperties.java)
- [SwaggerAutoConfiguration.java](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java)
- [SwaggerWebConfiguration.java](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerWebConfiguration.java)
- [SwaggerProvider.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/SwaggerProvider.java)
- [SwaggerHandler.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/SwaggerHandler.java)
- [SysUserController.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java)
- [TokenController.java](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java)
- [HttpStatus.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/HttpStatus.java)
- [pom.xml（根工程）](file://pom.xml)
- [pom.xml（staitech-api-system）](file://staitech-api/staitech-api-system/pom.xml)
- [bootstrap.yml（网关）](file://staitech-gateway/src/main/resources/bootstrap.yml)
- [bootstrap.yml（认证）](file://staitech-auth/src/main/resources/bootstrap.yml)
- [docker-compose.yml](file://docker/docker-compose.yml)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构总览](#架构总览)
5. [组件详解](#组件详解)
6. [依赖关系分析](#依赖关系分析)
7. [性能与可用性考量](#性能与可用性考量)
8. [故障排查指南](#故障排查指南)
9. [结论](#结论)
10. [附录](#附录)

## 简介
本指南面向使用本仓库API文档工具的开发者与运维人员，系统讲解如何基于Springfox Swagger在微服务架构下完成以下目标：
- 使用@EnableCustomSwagger2注解启用Swagger文档生成
- 通过SwaggerProperties集中配置文档元信息、扫描包、路径过滤、全局鉴权等
- 在网关层聚合多服务OpenAPI/Swagger 2.0文档，实现统一入口展示
- 正确使用常见Swagger注解（如@Api、@ApiOperation、@ApiParam等）提升文档质量
- 设计自动化生成与CI/CD集成方案
- 建立文档版本管理、发布与维护流程
- 提供文档测试、验证与质量保障方法

## 项目结构
该工程采用多模块Maven组织方式，API文档能力集中在“common-swagger”模块，网关模块负责聚合，业务模块按需引入并编写控制器。

```mermaid
graph TB
subgraph "公共模块"
SWAGGER["staitech-common-swagger<br/>注解与自动配置"]
end
subgraph "网关模块"
GATEWAY["staitech-gateway<br/>路由与Swagger资源聚合"]
end
subgraph "业务模块"
AUTH["staitech-auth<br/>认证服务"]
SYS["staitech-system<br/>系统服务"]
APISYS["staitech-api-system<br/>接口模块"]
end
ROOT["根工程pom<br/>依赖与版本管理"]
ROOT --> SWAGGER
ROOT --> GATEWAY
ROOT --> AUTH
ROOT --> SYS
ROOT --> APISYS
SWAGGER -.-> AUTH
SWAGGER -.-> SYS
SWAGGER -.-> APISYS
GATEWAY --> SWAGGER
```

图表来源
- [pom.xml（根工程）:269-276](file://pom.xml#L269-L276)
- [pom.xml（staitech-api-system）:1-49](file://staitech-api/staitech-api-system/pom.xml#L1-L49)

章节来源
- [pom.xml（根工程）:269-276](file://pom.xml#L269-L276)
- [pom.xml（staitech-api-system）:1-49](file://staitech-api/staitech-api-system/pom.xml#L1-L49)

## 核心组件
- 注解@EnableCustomSwagger2：通过@Import引入Swagger自动配置，实现按需启用
- SwaggerProperties：集中配置文档开关、扫描包、基础路径、排除路径、元信息、联系人、全局鉴权等
- SwaggerAutoConfiguration：基于属性装配Docket，设置安全方案与上下文，生成Swagger 2.0文档
- SwaggerWebConfiguration：映射Swagger UI静态资源路径
- SwaggerProvider：在网关侧聚合各服务/v2/api-docs
- SwaggerHandler：对外暴露聚合资源与UI配置的REST接口
- 业务控制器中的Swagger注解：用于标注API分组、接口说明、参数说明等

章节来源
- [EnableCustomSwagger2.java:12-20](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/annotation/EnableCustomSwagger2.java#L12-L20)
- [SwaggerProperties.java:8-105](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerProperties.java#L8-L105)
- [SwaggerAutoConfiguration.java:27-76](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java#L27-L76)
- [SwaggerWebConfiguration.java:12-21](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerWebConfiguration.java#L12-L21)
- [SwaggerProvider.java:20-58](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/SwaggerProvider.java#L20-L58)
- [SwaggerHandler.java:17-56](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/SwaggerHandler.java#L17-L56)

## 架构总览
下图展示了从应用启动到网关聚合展示的完整链路：

```mermaid
sequenceDiagram
participant App as "业务应用"
participant Conf as "Swagger自动配置"
participant Prop as "Swagger属性"
participant Docket as "Docket文档"
participant GW as "网关"
participant Prov as "SwaggerProvider"
participant H as "SwaggerHandler"
App->>Conf : 启动时加载@EnableCustomSwagger2
Conf->>Prop : 绑定swagger.*属性
Conf->>Docket : 构建Docket(扫描包/路径/鉴权)
Docket-->>App : 暴露/v2/api-docs
GW->>Prov : 聚合路由中的服务
Prov-->>GW : 返回各服务/v2/api-docs位置
GW->>H : 提供聚合资源与UI配置
H-->>GW : 返回聚合Swagger资源
GW-->>Client : 统一Swagger UI展示
```

图表来源
- [EnableCustomSwagger2.java:12-20](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/annotation/EnableCustomSwagger2.java#L12-L20)
- [SwaggerAutoConfiguration.java:47-76](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java#L47-L76)
- [SwaggerProvider.java:41-58](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/SwaggerProvider.java#L41-L58)
- [SwaggerHandler.java:34-55](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/SwaggerHandler.java#L34-L55)

## 组件详解

### 注解@EnableCustomSwagger2
- 作用：通过@Import引入Swagger自动配置类，使应用具备生成Swagger 2.0文档的能力
- 使用建议：在主启动类或配置类上添加该注解以启用

章节来源
- [EnableCustomSwagger2.java:12-20](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/annotation/EnableCustomSwagger2.java#L12-L20)

### SwaggerProperties配置项
- 文档开关与元信息：enabled、title、description、version、license、licenseUrl、termsOfServiceUrl、host、contact
- 扫描与过滤：basePackage、basePath（支持多个Ant风格）、excludePath（默认排除/error与/actuator/**）
- 全局鉴权：authorization（name、authRegex、authorizationScopeList、tokenUrlList）

章节来源
- [SwaggerProperties.java:8-105](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerProperties.java#L8-L105)
- [SwaggerAutoConfiguration.java:35-66](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java#L35-L66)

### Swagger自动配置与Web映射
- 自动装配Docket，设置host、apiInfo、扫描包、路径选择与排除、安全方案与上下文
- 映射Swagger UI静态资源至/springfox-swagger-ui

章节来源
- [SwaggerAutoConfiguration.java:47-128](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java#L47-L128)
- [SwaggerWebConfiguration.java:12-21](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerWebConfiguration.java#L12-L21)

### 网关聚合与统一展示
- SwaggerProvider：遍历网关路由，筛选Path谓词且非认证服务，拼接各服务/v2/api-docs位置
- SwaggerHandler：提供聚合资源与UI/安全配置的REST接口，供Swagger UI消费

```mermaid
flowchart TD
Start(["进入SwaggerProvider.get"]) --> Routes["读取已激活路由"]
Routes --> Filter["筛选Path谓词且非认证服务"]
Filter --> Build["构造SwaggerResource(name,location,version)"]
Build --> Return["返回资源列表"]
```

图表来源
- [SwaggerProvider.java:41-67](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/SwaggerProvider.java#L41-L67)

章节来源
- [SwaggerProvider.java:20-76](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/SwaggerProvider.java#L20-L76)
- [SwaggerHandler.java:17-56](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/SwaggerHandler.java#L17-L56)

### 文档注解使用方法
- @Api：为控制器分组命名与标注标签
- @ApiOperation：为接口方法提供摘要、说明与响应类型
- @ApiParam：为单个参数提供说明（常配合@RequestParam/@PathVariable/@RequestBody）
- 示例参考：
  - 控制器注解：[SysUserController.java:58-107](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L58-L107)
  - 登录接口注解：[TokenController.java:43-99](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L43-L99)
  - 状态码注解：[HttpStatus.java:10-56](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/HttpStatus.java#L10-L56)

章节来源
- [SysUserController.java:32-107](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L32-L107)
- [TokenController.java:24-99](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L24-L99)
- [HttpStatus.java:10-56](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/HttpStatus.java#L10-L56)

### 文档生成自动化与CI/CD集成
- Maven依赖：根POM中已声明Swagger相关依赖坐标，确保各模块可正常编译生成Swagger文档
- 运行环境：通过docker-compose一键拉起Nacos、MySQL、Redis、Nginx、网关、认证与系统服务
- 建议的CI/CD流程：
  - 构建阶段：执行maven构建，生成各服务的/v2/api-docs
  - 聚合阶段：网关启动后，SwaggerProvider自动发现并聚合各服务文档
  - 发布阶段：将Swagger UI与聚合资源暴露给前端或外部调用方
  - 验证阶段：在流水线中增加Swagger UI可达性与关键接口连通性校验

章节来源
- [pom.xml（根工程）:116-127](file://pom.xml#L116-L127)
- [docker-compose.yml:68-141](file://docker/docker-compose.yml#L68-L141)

## 依赖关系分析
- 根POM统一管理Spring Cloud、Spring Boot、Swagger等版本
- 各业务模块按需引入staitech-common-swagger，即可获得@EnableCustomSwagger2与自动配置能力
- 网关模块依赖Swagger Provider与Handler，实现聚合与UI展示

```mermaid
graph LR
ROOT["根POM"] --> CLOUD["Spring Cloud依赖"]
ROOT --> BOOT["Spring Boot依赖"]
ROOT --> SWCORE["Swagger核心依赖"]
SYS["业务模块"] -- 引入 --> SWAGGER["staitech-common-swagger"]
AUTH["认证模块"] -- 引入 --> SWAGGER
GATEWAY["网关模块"] -- 引入 --> SWAGGER
```

图表来源
- [pom.xml（根工程）:49-93](file://pom.xml#L49-L93)
- [pom.xml（根工程）:116-127](file://pom.xml#L116-L127)

章节来源
- [pom.xml（根工程）:49-93](file://pom.xml#L49-L93)
- [pom.xml（根工程）:116-127](file://pom.xml#L116-L127)

## 性能与可用性考量
- 路由聚合：仅聚合Path谓词的服务，避免重复与无效资源
- 默认排除：自动排除/error与/actuator/**，减少无关文档干扰
- 安全上下文：默认全局鉴权策略适用于大多数场景，可根据需要细化
- UI资源：通过Web配置映射静态资源，降低额外依赖

章节来源
- [SwaggerAutoConfiguration.java:35-66](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java#L35-L66)
- [SwaggerWebConfiguration.java:12-21](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerWebConfiguration.java#L12-L21)
- [SwaggerProvider.java:41-58](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/SwaggerProvider.java#L41-L58)

## 故障排查指南
- 文档未显示
  - 检查是否添加@EnableCustomSwagger2注解
  - 确认swagger.enabled为true，且basePackage正确
  - 确认basePath与excludePath配置未误排除目标接口
- UI无法访问
  - 检查Swagger UI资源映射路径是否生效
- 聚合为空
  - 检查网关路由是否存在Path谓词且非认证服务
  - 确认各服务/v2/api-docs可访问
- 鉴权问题
  - 确认Authorization头传递方式与安全上下文配置一致

章节来源
- [EnableCustomSwagger2.java:12-20](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/annotation/EnableCustomSwagger2.java#L12-L20)
- [SwaggerAutoConfiguration.java:47-128](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java#L47-L128)
- [SwaggerWebConfiguration.java:12-21](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerWebConfiguration.java#L12-L21)
- [SwaggerProvider.java:41-67](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/SwaggerProvider.java#L41-L67)
- [SwaggerHandler.java:34-55](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/SwaggerHandler.java#L34-L55)

## 结论
本API文档工具通过注解驱动与自动配置，结合网关聚合能力，实现了微服务场景下的统一文档入口。配合完善的注解体系与可扩展的属性配置，能够满足日常开发、测试与运维对文档生成、展示与维护的需求。建议在团队内推广统一的注解规范与配置模板，持续优化文档质量与自动化流程。

## 附录

### Swagger注解最佳实践清单
- 控制器级别：使用@Api明确分组与标签
- 方法级别：使用@ApiOperation提供简明描述与响应类型
- 参数级别：使用@ApiParam对关键参数进行说明
- 状态码：使用@ApiModel注解的状态码常量提升一致性

章节来源
- [SysUserController.java:32-107](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/controller/SysUserController.java#L32-L107)
- [TokenController.java:24-99](file://staitech-auth/src/main/java/cn/staitech/auth/controller/TokenController.java#L24-L99)
- [HttpStatus.java:10-56](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/HttpStatus.java#L10-L56)

### 配置要点速查
- 开启文档：swagger.enabled=true
- 扫描包：swagger.base-package=你的控制器包
- 基础路径：swagger.base-path=/your-base/**
- 排除路径：swagger.exclude-path=/actuator/**
- 元信息：swagger.title/description/version/license等
- 全局鉴权：swagger.authorization.name与authorizationScopeList

章节来源
- [SwaggerProperties.java:8-105](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerProperties.java#L8-L105)
- [SwaggerAutoConfiguration.java:47-76](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java#L47-L76)