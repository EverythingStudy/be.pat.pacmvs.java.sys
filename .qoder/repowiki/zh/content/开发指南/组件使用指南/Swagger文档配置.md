# Swagger文档配置

<cite>
**本文档引用的文件**
- [EnableCustomSwagger2.java](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/annotation/EnableCustomSwagger2.java)
- [SwaggerAutoConfiguration.java](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java)
- [SwaggerProperties.java](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerProperties.java)
- [SwaggerWebConfiguration.java](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerWebConfiguration.java)
- [SwaggerBeanPostProcessor.java](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerBeanPostProcessor.java)
- [spring.factories](file://staitech-common/staitech-common-swagger/src/main/resources/META-INF/spring.factories)
- [StaiTechAuthApplication.java](file://staitech-auth/src/main/java/cn/staitech/auth/StaiTechAuthApplication.java)
- [StaiTechSystemApplication.java](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/StaiTechSystemApplication.java)
- [SwaggerHandler.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/SwaggerHandler.java)
- [bootstrap.yml（认证模块）](file://staitech-auth/src/main/resources/bootstrap.yml)
- [bootstrap.yml（系统模块）](file://staitech-modules/staitech-system/src/main/resources/bootstrap.yml)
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
本指南面向开发者，系统讲解基于注解与自动配置的Swagger文档生成方案，涵盖以下关键主题：
- 如何通过@EnableCustomSwagger2注解启用Swagger
- SwaggerAutoConfiguration自动配置类的工作机制与Docket实例创建规则
- SwaggerProperties配置属性的完整清单与设置要点
- SwaggerWebConfiguration的资源映射与UI访问方式
- 在不同模块中独立配置API文档、版本管理与在线测试

## 项目结构
Swagger相关能力位于公共模块staitech-common-swagger中，通过spring.factories实现自动装配，供各业务模块按需启用。

```mermaid
graph TB
subgraph "公共模块"
A["staitech-common-swagger<br/>自动配置与注解"]
B["EnableCustomSwagger2<br/>启用注解"]
C["SwaggerAutoConfiguration<br/>自动配置"]
D["SwaggerProperties<br/>配置属性"]
E["SwaggerWebConfiguration<br/>资源映射"]
F["SwaggerBeanPostProcessor<br/>后处理器"]
end
subgraph "业务模块"
G["认证模块应用入口"]
H["系统模块应用入口"]
I["网关模块Swagger处理器"]
end
A --> B
A --> C
A --> D
A --> E
A --> F
G --> B
H --> B
I --> E
```

图表来源
- [spring.factories:1-4](file://staitech-common/staitech-common-swagger/src/main/resources/META-INF/spring.factories#L1-L4)
- [EnableCustomSwagger2.java:1-21](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/annotation/EnableCustomSwagger2.java#L1-L21)
- [SwaggerAutoConfiguration.java:1-130](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java#L1-L130)
- [SwaggerProperties.java:1-345](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerProperties.java#L1-L345)
- [SwaggerWebConfiguration.java:1-22](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerWebConfiguration.java#L1-L22)
- [SwaggerBeanPostProcessor.java](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerBeanPostProcessor.java)

章节来源
- [spring.factories:1-4](file://staitech-common/staitech-common-swagger/src/main/resources/META-INF/spring.factories#L1-L4)

## 核心组件
- 启用注解@EnableCustomSwagger2：通过@Import引入自动配置类，实现对Swagger的快速启用。
- 自动配置类SwaggerAutoConfiguration：负责创建Docket实例、设置API信息、安全方案与默认排除路径。
- 配置属性SwaggerProperties：集中管理标题、描述、版本、许可证、联系人等元数据及基础路径、排除路径等扫描规则。
- 资源映射SwaggerWebConfiguration：将Swagger UI静态资源映射到特定路径，便于访问。
- 后处理器SwaggerBeanPostProcessor：用于扩展或增强Swagger相关Bean的行为（具体行为由其实现决定）。

章节来源
- [EnableCustomSwagger2.java:12-20](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/annotation/EnableCustomSwagger2.java#L12-L20)
- [SwaggerAutoConfiguration.java:27-129](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java#L27-L129)
- [SwaggerProperties.java:8-205](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerProperties.java#L8-L205)
- [SwaggerWebConfiguration.java:12-22](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerWebConfiguration.java#L12-L22)
- [SwaggerBeanPostProcessor.java](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerBeanPostProcessor.java)

## 架构总览
下图展示了从应用入口到Swagger UI的完整调用链路与配置装配过程。

```mermaid
sequenceDiagram
participant App as "业务应用入口"
participant Anno as "@EnableCustomSwagger2"
participant Auto as "SwaggerAutoConfiguration"
participant Prop as "SwaggerProperties"
participant Dkt as "Docket"
participant Web as "SwaggerWebConfiguration"
participant UI as "Swagger UI"
App->>Anno : "启用注解"
Anno->>Auto : "@Import引入自动配置"
Auto->>Prop : "读取配置属性"
Auto->>Dkt : "创建Docket实例"
Auto-->>App : "注册Docket Bean"
App->>Web : "加载资源映射"
Web-->>UI : "暴露UI静态资源路径"
UI-->>App : "用户访问Swagger UI"
```

图表来源
- [EnableCustomSwagger2.java:16-16](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/annotation/EnableCustomSwagger2.java#L16-L16)
- [SwaggerAutoConfiguration.java:40-76](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java#L40-L76)
- [SwaggerWebConfiguration.java:15-21](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerWebConfiguration.java#L15-L21)

## 详细组件分析

### 启用注解@EnableCustomSwagger2
- 作用：通过@Import引入SwaggerAutoConfiguration，使应用具备Swagger能力。
- 使用位置：在业务模块的Spring Boot入口类上添加该注解即可生效。
- 示例入口类参考：
  - [StaiTechAuthApplication.java:16-16](file://staitech-auth/src/main/java/cn/staitech/auth/StaiTechAuthApplication.java#L16-L16)
  - [StaiTechSystemApplication.java:24-24](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/StaiTechSystemApplication.java#L24-L24)

章节来源
- [EnableCustomSwagger2.java:12-20](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/annotation/EnableCustomSwagger2.java#L12-L20)
- [StaiTechAuthApplication.java:16-16](file://staitech-auth/src/main/java/cn/staitech/auth/StaiTechAuthApplication.java#L16-L16)
- [StaiTechSystemApplication.java:24-24](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/StaiTechSystemApplication.java#L24-L24)

### 自动配置类SwaggerAutoConfiguration
- 条件装配：当配置项swagger.enabled为true（或未配置）时生效。
- Docket创建规则：
  - 基础路径：若未设置，则默认匹配“/**”。
  - 扫描包：通过basePackage限定控制器所在包。
  - 排除路径：默认排除/error与/actuator/**；可在excludePath追加更多规则。
  - API信息：从SwaggerProperties读取标题、描述、版本、许可证、服务条款、联系人与主机信息。
  - 安全方案：默认通过Authorization请求头进行全局鉴权。
  - 路径映射：统一pathMapping为"/"。
- 关键Bean：
  - swaggerProperties：默认Bean，可通过外部配置覆盖。
  - Docket：核心文档生成器。

```mermaid
flowchart TD
Start(["进入Docket配置"]) --> CheckBase["检查基础路径是否为空"]
CheckBase --> |是| SetDefault["设置默认基础路径'/**'"]
CheckBase --> |否| UseConfig["使用配置的基础路径"]
SetDefault --> BuildSelector["构建ApiSelectorBuilder"]
UseConfig --> BuildSelector
BuildSelector --> SetBasePackage["设置basePackage"]
SetBasePackage --> MergePaths["合并basePath与excludePath"]
MergePaths --> BuildDocket["构建Docket并设置API信息"]
BuildDocket --> AddSecurity["添加安全方案与上下文"]
AddSecurity --> PathMapping["设置pathMapping为'/'"]
PathMapping --> End(["返回Docket"])
```

图表来源
- [SwaggerAutoConfiguration.java:47-76](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java#L47-L76)
- [SwaggerAutoConfiguration.java:117-128](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java#L117-L128)

章节来源
- [SwaggerAutoConfiguration.java:27-129](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java#L27-L129)

### 配置属性SwaggerProperties
- 开启开关：enabled（布尔），默认未配置时自动启用。
- 包扫描与路径：
  - basePackage：控制器所在的基础包。
  - basePath：解析的URL规则集合，默认为空。
  - excludePath：在basePath基础上需要排除的URL规则集合，默认包含/error与/actuator/**。
- 文档元信息：
  - title、description、version、license、licenseUrl、termsOfServiceUrl、host。
  - contact：name、url、email。
  - authorization：name、authRegex、authorizationScopeList、tokenUrlList。
- 使用建议：
  - 在不同模块中分别设置basePackage与basePath，确保文档分组清晰。
  - 通过excludePath屏蔽非REST接口或内部管理接口。

章节来源
- [SwaggerProperties.java:10-205](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerProperties.java#L10-L205)
- [SwaggerProperties.java:207-344](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerProperties.java#L207-L344)

### 资源映射SwaggerWebConfiguration
- 功能：将Swagger UI静态资源映射到“/swagger-ui/**”路径，便于浏览器直接访问。
- 适用场景：本地开发与内网环境快速预览API文档。

章节来源
- [SwaggerWebConfiguration.java:12-22](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerWebConfiguration.java#L12-L22)

### 网关集成与多模块文档聚合
- 网关处理器：SwaggerHandler提供安全配置、UI配置与资源列表的REST接口，支持多模块文档聚合。
- 使用方式：在网关中暴露该处理器，前端通过该接口获取各模块的Swagger资源列表，实现统一入口。

章节来源
- [SwaggerHandler.java:17-56](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/SwaggerHandler.java#L17-L56)

## 依赖关系分析
- 自动装配依赖：spring.factories声明了三个核心组件的自动装配顺序与条件。
- 注解依赖：@EnableCustomSwagger2通过@Import引入自动配置类。
- 组件耦合：SwaggerAutoConfiguration依赖SwaggerProperties提供的配置；SwaggerWebConfiguration提供静态资源映射；SwaggerHandler在网关侧提供聚合能力。

```mermaid
graph TB
SF["spring.factories"] --> SAC["SwaggerAutoConfiguration"]
SF --> SWC["SwaggerWebConfiguration"]
SF --> SBP["SwaggerBeanPostProcessor"]
ECS["@EnableCustomSwagger2"] --> SAC
SAC --> SP["SwaggerProperties"]
SWC --> UI["Swagger UI 资源"]
GW["SwaggerHandler网关"] --> SRP["SwaggerResourcesProvider"]
```

图表来源
- [spring.factories:1-4](file://staitech-common/staitech-common-swagger/src/main/resources/META-INF/spring.factories#L1-L4)
- [EnableCustomSwagger2.java:16-16](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/annotation/EnableCustomSwagger2.java#L16-L16)
- [SwaggerAutoConfiguration.java:42-44](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java#L42-L44)
- [SwaggerWebConfiguration.java:15-21](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerWebConfiguration.java#L15-L21)
- [SwaggerHandler.java:27-33](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/SwaggerHandler.java#L27-L33)

章节来源
- [spring.factories:1-4](file://staitech-common/staitech-common-swagger/src/main/resources/META-INF/spring.factories#L1-L4)

## 性能考虑
- 包扫描范围：合理设置basePackage与basePath，避免扫描过多无关包导致启动与文档生成耗时增加。
- 排除规则：充分利用excludePath排除监控、错误页等非业务接口，减少文档冗余。
- 安全方案：默认Authorization头方案开销极低，适合大多数场景；如需更复杂鉴权，建议在网关层统一处理。
- UI访问：生产环境建议通过网关统一暴露Swagger资源，避免直接对外暴露静态资源路径。

## 故障排查指南
- 无法访问Swagger UI
  - 检查是否正确添加@EnableCustomSwagger2注解。
  - 确认SwaggerWebConfiguration已生效，访问“/swagger-ui/**”路径。
- 文档为空或扫描不到接口
  - 检查basePackage与basePath配置是否正确。
  - 确认excludePath未误排除目标接口。
- 多模块文档聚合
  - 在网关中确认SwaggerHandler已注册，并能正确返回各模块的Swagger资源列表。
- 生产环境安全
  - 建议关闭swagger.enabled或通过网关统一鉴权与访问控制。

章节来源
- [SwaggerWebConfiguration.java:15-21](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerWebConfiguration.java#L15-L21)
- [SwaggerAutoConfiguration.java:30-30](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java#L30-L30)
- [SwaggerHandler.java:50-56](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/SwaggerHandler.java#L50-L56)

## 结论
通过@EnableCustomSwagger2注解与SwaggerAutoConfiguration自动配置，结合SwaggerProperties的灵活配置，开发者可以快速在任意模块中生成独立且规范的API文档。配合SwaggerWebConfiguration与网关侧SwaggerHandler，可实现多模块文档聚合与统一入口，满足不同环境下的文档维护、版本管理与在线测试需求。

## 附录

### 在不同模块中独立配置API文档的实践步骤
- 步骤一：在业务模块入口类添加@EnableCustomSwagger2注解
  - 参考入口类：
    - [StaiTechAuthApplication.java:16-16](file://staitech-auth/src/main/java/cn/staitech/auth/StaiTechAuthApplication.java#L16-L16)
    - [StaiTechSystemApplication.java:24-24](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/StaiTechSystemApplication.java#L24-L24)
- 步骤二：在模块配置文件中设置SwaggerProperties
  - 设置basePackage与basePath，确保仅扫描目标接口。
  - 通过excludePath排除非REST接口或内部管理接口。
  - 填写title、description、version、contact等元信息。
- 步骤三：访问Swagger UI
  - 本地访问“/swagger-ui/**”路径，或通过网关统一入口查看聚合文档。

章节来源
- [EnableCustomSwagger2.java:16-16](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/annotation/EnableCustomSwagger2.java#L16-L16)
- [SwaggerAutoConfiguration.java:47-76](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerAutoConfiguration.java#L47-L76)
- [SwaggerWebConfiguration.java:15-21](file://staitech-common/staitech-common-swagger/src/main/java/cn/staitech/common/swagger/config/SwaggerWebConfiguration.java#L15-L21)
- [StaiTechAuthApplication.java:16-16](file://staitech-auth/src/main/java/cn/staitech/auth/StaiTechAuthApplication.java#L16-L16)
- [StaiTechSystemApplication.java:24-24](file://staitech-modules/staitech-system/src/main/java/cn/staitech/system/StaiTechSystemApplication.java#L24-L24)