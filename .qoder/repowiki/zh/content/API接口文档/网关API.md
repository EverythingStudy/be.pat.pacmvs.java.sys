# 网关API

<cite>
**本文引用的文件**
- [StaiTechGatewayApplication.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/StaiTechGatewayApplication.java)
- [bootstrap.yml](file://staitech-gateway/src/main/resources/bootstrap.yml)
- [GatewayConfig.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/GatewayConfig.java)
- [AuthFilter.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/AuthFilter.java)
- [XssFilter.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/XssFilter.java)
- [ValidateCodeFilter.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ValidateCodeFilter.java)
- [BlackListUrlFilter.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/BlackListUrlFilter.java)
- [SentinelFallbackHandler.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/SentinelFallbackHandler.java)
- [GatewayExceptionHandler.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/GatewayExceptionHandler.java)
- [ValidateCodeService.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/service/ValidateCodeService.java)
- [ValidateCodeServiceImpl.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/service/impl/ValidateCodeServiceImpl.java)
- [IgnoreWhiteProperties.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/properties/IgnoreWhiteProperties.java)
- [CaptchaProperties.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/properties/CaptchaProperties.java)
- [XssProperties.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/properties/XssProperties.java)
- [ImageLoadBalancer.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/loadbalancer/ImageLoadBalancer.java)
- [ImageReactiveLoadBalancerClientFilter.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ImageReactiveLoadBalancerClientFilter.java)
- [ImageGatewayReactiveLoadBalancerClientAutoConfiguration.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/ImageGatewayReactiveLoadBalancerClientAutoConfiguration.java)
- [RouterFunctionConfiguration.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/RouterFunctionConfiguration.java)
- [SwaggerProvider.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/SwaggerProvider.java)
- [SwaggerHandler.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/SwaggerHandler.java)
- [ValidateCodeHandler.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/ValidateCodeHandler.java)
- [SecurityConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java)
- [TokenConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/TokenConstants.java)
- [CacheConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/CacheConstants.java)
- [JwtUtils.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/JwtUtils.java)
- [ServletUtils.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/ServletUtils.java)
- [HTMLFilter.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/html/HTMLFilter.java)
- [EscapeUtil.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/html/EscapeUtil.java)
- [RedisService.java](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/service/RedisService.java)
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
本文件面向API网关模块，提供全面的API接口文档与运维指南。内容涵盖：
- 路由配置与请求过滤链
- 请求过滤器（认证、XSS防护、验证码、黑名单）
- 负载均衡策略与自定义负载均衡器
- 安全控制机制（基于JWT与Redis会话校验）
- 限流、熔断与降级（基于Sentinel）
- Swagger文档聚合与访问
- 性能优化、监控告警与故障排查

## 项目结构
网关模块采用Spring Cloud Gateway + Spring WebFlux实现，结合Nacos配置中心、Sentinel限流与降级、Redis会话存储等技术栈。

```mermaid
graph TB
subgraph "网关应用"
A["StaiTechGatewayApplication<br/>启动类"]
B["bootstrap.yml<br/>运行配置"]
C["RouterFunctionConfiguration<br/>路由配置"]
D["SwaggerProvider<br/>Swagger聚合"]
end
subgraph "过滤器链"
E["AuthFilter<br/>认证过滤器"]
F["XssFilter<br/>XSS防护过滤器"]
G["ValidateCodeFilter<br/>验证码过滤器"]
H["BlackListUrlFilter<br/>黑名单过滤器"]
I["ImageReactiveLoadBalancerClientFilter<br/>负载均衡过滤器"]
end
subgraph "限流与降级"
J["GatewayConfig<br/>限流配置"]
K["SentinelFallbackHandler<br/>降级处理器"]
end
subgraph "服务与工具"
L["ValidateCodeService<br/>验证码服务"]
M["RedisService<br/>会话存储"]
N["ImageLoadBalancer<br/>自定义负载均衡器"]
end
A --> B
A --> C
A --> D
C --> E
E --> F
F --> G
G --> H
H --> I
J --> K
E --> M
G --> L
I --> N
```

**图表来源**
- [StaiTechGatewayApplication.java:18-28](file://staitech-gateway/src/main/java/cn/staitech/gateway/StaiTechGatewayApplication.java#L18-L28)
- [bootstrap.yml:28-87](file://staitech-gateway/src/main/resources/bootstrap.yml#L28-L87)
- [RouterFunctionConfiguration.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/RouterFunctionConfiguration.java)
- [SwaggerProvider.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/SwaggerProvider.java)
- [AuthFilter.java:31-104](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/AuthFilter.java#L31-L104)
- [XssFilter.java:30-63](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/XssFilter.java#L30-L63)
- [ValidateCodeFilter.java:26-65](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ValidateCodeFilter.java#L26-L65)
- [BlackListUrlFilter.java:16-32](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/BlackListUrlFilter.java#L16-L32)
- [ImageReactiveLoadBalancerClientFilter.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ImageReactiveLoadBalancerClientFilter.java)
- [GatewayConfig.java:14-23](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/GatewayConfig.java#L14-L23)
- [SentinelFallbackHandler.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/SentinelFallbackHandler.java)
- [ValidateCodeService.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/service/ValidateCodeService.java)
- [RedisService.java](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/service/RedisService.java)
- [ImageLoadBalancer.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/loadbalancer/ImageLoadBalancer.java)

**章节来源**
- [StaiTechGatewayApplication.java:18-28](file://staitech-gateway/src/main/java/cn/staitech/gateway/StaiTechGatewayApplication.java#L18-L28)
- [bootstrap.yml:28-87](file://staitech-gateway/src/main/resources/bootstrap.yml#L28-L87)

## 核心组件
- 启动类与运行配置：负责应用启动、时区设置、消息国际化、Nacos注册与配置、Sentinel接入等。
- 过滤器链：按顺序执行认证、XSS防护、验证码校验、黑名单拦截与负载均衡。
- 限流与降级：通过GatewayConfig注册Sentinel降级处理器，结合Nacos持久化规则。
- 负载均衡：自定义ImageLoadBalancer与ImageReactiveLoadBalancerClientFilter，支持图片服务的特殊负载策略。
- Swagger聚合：通过SwaggerProvider与SwaggerHandler提供多模块API文档聚合访问。

**章节来源**
- [GatewayConfig.java:14-23](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/GatewayConfig.java#L14-L23)
- [ImageLoadBalancer.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/loadbalancer/ImageLoadBalancer.java)
- [ImageReactiveLoadBalancerClientFilter.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ImageReactiveLoadBalancerClientFilter.java)
- [SwaggerProvider.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/SwaggerProvider.java)
- [SwaggerHandler.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/SwaggerHandler.java)

## 架构总览
下图展示网关在请求生命周期中的关键交互：

```mermaid
sequenceDiagram
participant Client as "客户端"
participant GW as "Spring Cloud Gateway"
participant Auth as "AuthFilter"
participant XSS as "XssFilter"
participant VC as "ValidateCodeFilter"
participant BL as "BlackListUrlFilter"
participant LB as "ImageReactiveLoadBalancerClientFilter"
participant Svc as "后端服务"
participant REDIS as "Redis"
Client->>GW : "HTTP请求"
GW->>Auth : "全局过滤器链"
Auth->>REDIS : "校验登录态"
REDIS-->>Auth : "结果"
Auth-->>GW : "放行或拒绝"
GW->>XSS : "XSS防护"
XSS-->>GW : "放行或拒绝"
GW->>VC : "验证码校验"
VC-->>GW : "放行或拒绝"
GW->>BL : "黑名单检查"
BL-->>GW : "放行或拒绝"
GW->>LB : "负载均衡选择"
LB-->>Svc : "转发请求"
Svc-->>GW : "响应"
GW-->>Client : "返回响应"
```

**图表来源**
- [AuthFilter.java:43-104](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/AuthFilter.java#L43-L104)
- [XssFilter.java:38-63](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/XssFilter.java#L38-L63)
- [ValidateCodeFilter.java:41-65](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ValidateCodeFilter.java#L41-L65)
- [BlackListUrlFilter.java:19-32](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/BlackListUrlFilter.java#L19-L32)
- [ImageReactiveLoadBalancerClientFilter.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ImageReactiveLoadBalancerClientFilter.java)
- [RedisService.java](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/service/RedisService.java)

## 详细组件分析

### 认证过滤器（AuthFilter）
- 功能：从请求头提取并解析JWT，校验Redis中的登录态，向下游注入用户上下文信息。
- 关键点：
  - 白名单跳过：通过IgnoreWhiteProperties配置的正则匹配跳过认证。
  - 前缀裁剪：自动去除Token前缀，兼容前端统一前缀。
  - 会话校验：基于CacheConstants中的登录态键进行Redis存在性判断。
  - 头部注入：向请求头注入用户ID、用户名、用户KEY等，供后端服务使用。
- 执行顺序：-200，早于其他业务过滤器。

```mermaid
flowchart TD
Start(["进入AuthFilter"]) --> GetPath["获取请求路径"]
GetPath --> CheckWhite{"是否命中白名单?"}
CheckWhite -- 是 --> Pass1["放行至下一过滤器"]
CheckWhite -- 否 --> GetToken["从请求头获取Token"]
GetToken --> HasToken{"是否存在Token?"}
HasToken -- 否 --> Unauthorized1["返回未授权"]
HasToken -- 是 --> TrimPrefix["裁剪Token前缀"]
TrimPrefix --> ParseOK{"JWT解析是否成功?"}
ParseOK -- 否 --> Unauthorized2["返回未授权"]
ParseOK -- 是 --> CheckRedis["Redis校验登录态"]
CheckRedis --> RedisOK{"登录态是否有效?"}
RedisOK -- 否 --> Unauthorized3["返回未授权"]
RedisOK -- 是 --> InjectHeaders["注入用户上下文头部"]
InjectHeaders --> Pass2["放行至下一过滤器"]
```

**图表来源**
- [AuthFilter.java:43-104](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/AuthFilter.java#L43-L104)
- [IgnoreWhiteProperties.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/properties/IgnoreWhiteProperties.java)
- [CacheConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/CacheConstants.java)
- [RedisService.java](file://staitech-common/staitech-common-redis/src/main/java/cn/staitech/common/redis/service/RedisService.java)

**章节来源**
- [AuthFilter.java:31-159](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/AuthFilter.java#L31-L159)

### XSS防护过滤器（XssFilter）
- 功能：对非GET/DELETE且Content-Type为JSON的请求体进行XSS清理。
- 关键点：
  - 条件执行：仅在security.xss.enabled=true时生效。
  - 排除URL：通过XssProperties.excludeUrls配置正则排除特定路径。
  - 请求体改写：装饰ServerHttpRequest，替换请求体并重算传输编码。
- 执行顺序：-100，晚于认证但早于验证码。

```mermaid
flowchart TD
Start(["进入XssFilter"]) --> MethodCheck{"方法为GET/DELETE?"}
MethodCheck -- 是 --> Pass1["放行"]
MethodCheck -- 否 --> JsonCheck{"Content-Type为JSON?"}
JsonCheck -- 否 --> Pass2["放行"]
JsonCheck -- 是 --> ExcludeCheck{"是否命中排除URL?"}
ExcludeCheck -- 是 --> Pass3["放行"]
ExcludeCheck -- 否 --> Decorate["装饰请求体并清理XSS"]
Decorate --> Pass4["放行"]
```

**图表来源**
- [XssFilter.java:38-63](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/XssFilter.java#L38-L63)
- [XssProperties.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/properties/XssProperties.java)
- [HTMLFilter.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/html/HTMLFilter.java)
- [EscapeUtil.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/html/EscapeUtil.java)

**章节来源**
- [XssFilter.java:1-124](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/XssFilter.java#L1-L124)

### 验证码过滤器（ValidateCodeFilter）
- 功能：在登录/注册接口对请求体中的验证码进行校验。
- 关键点：
  - 触发条件：路径包含“/auth/login”或“/auth/register”，且CaptchaProperties.enabled=true。
  - 校验逻辑：从请求体读取code与uuid，调用ValidateCodeService.checkCaptcha进行校验。
  - 异常处理：校验失败直接返回错误响应。
- 执行顺序：默认由路由配置决定，通常在认证之后。

```mermaid
sequenceDiagram
participant GW as "Gateway"
participant VC as "ValidateCodeFilter"
participant SVC as "ValidateCodeService"
GW->>VC : "请求进入"
VC->>VC : "判断路径与开关"
VC->>VC : "读取请求体"
VC->>SVC : "checkCaptcha(code, uuid)"
SVC-->>VC : "校验结果"
alt 校验失败
VC-->>GW : "返回错误响应"
else 校验成功
VC-->>GW : "放行"
end
```

**图表来源**
- [ValidateCodeFilter.java:41-65](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ValidateCodeFilter.java#L41-L65)
- [ValidateCodeService.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/service/ValidateCodeService.java)
- [ValidateCodeServiceImpl.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/service/impl/ValidateCodeServiceImpl.java)
- [CaptchaProperties.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/properties/CaptchaProperties.java)

**章节来源**
- [ValidateCodeFilter.java:1-80](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ValidateCodeFilter.java#L1-L80)

### 黑名单URL过滤器（BlackListUrlFilter）
- 功能：基于正则表达式对请求路径进行黑名单匹配，阻止非法访问。
- 关键点：
  - 支持双星号通配符“**”转换为正则表达式。
  - 匹配任一规则即拦截。
- 执行顺序：由路由配置决定，建议在认证之后、负载均衡之前。

```mermaid
flowchart TD
Start(["进入BlackListUrlFilter"]) --> GetPath["获取请求路径"]
GetPath --> Match{"是否匹配黑名单正则?"}
Match -- 是 --> Block["返回禁止访问"]
Match -- 否 --> Pass["放行"]
```

**图表来源**
- [BlackListUrlFilter.java:19-32](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/BlackListUrlFilter.java#L19-L32)

**章节来源**
- [BlackListUrlFilter.java:1-66](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/BlackListUrlFilter.java#L1-L66)

### 负载均衡策略与自定义负载均衡器
- 默认策略：基于Spring Cloud Gateway的Ribbon/Reactive LoadBalancer。
- 自定义策略：
  - ImageLoadBalancer：针对图片服务的自定义负载均衡算法。
  - ImageReactiveLoadBalancerClientFilter：在请求前选择合适实例。
  - ImageGatewayReactiveLoadBalancerClientAutoConfiguration：自动装配相关组件。
- 适用场景：图片服务高并发、需要差异化实例选择策略。

```mermaid
classDiagram
class ImageLoadBalancer {
+chooseInstance(serviceId)
}
class ImageReactiveLoadBalancerClientFilter {
+filter(exchange, chain)
}
class ImageGatewayReactiveLoadBalancerClientAutoConfiguration {
+loadBalancerClient()
}
ImageReactiveLoadBalancerClientFilter --> ImageLoadBalancer : "选择实例"
ImageGatewayReactiveLoadBalancerClientAutoConfiguration --> ImageLoadBalancer : "装配"
```

**图表来源**
- [ImageLoadBalancer.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/loadbalancer/ImageLoadBalancer.java)
- [ImageReactiveLoadBalancerClientFilter.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ImageReactiveLoadBalancerClientFilter.java)
- [ImageGatewayReactiveLoadBalancerClientAutoConfiguration.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/ImageGatewayReactiveLoadBalancerClientAutoConfiguration.java)

**章节来源**
- [ImageLoadBalancer.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/loadbalancer/ImageLoadBalancer.java)
- [ImageReactiveLoadBalancerClientFilter.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ImageReactiveLoadBalancerClientFilter.java)
- [ImageGatewayReactiveLoadBalancerClientAutoConfiguration.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/ImageGatewayReactiveLoadBalancerClientAutoConfiguration.java)

### 限流、熔断与降级
- 限流与熔断：通过GatewayConfig注册SentinelFallbackHandler作为全局降级处理器。
- 规则持久化：Sentinel规则通过Nacos数据源ds1从指定dataId加载，规则类型为flow。
- 执行顺序：降级处理器具有最高优先级，确保在路由与过滤器之后生效。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant GW as "Gateway"
participant Sentinel as "Sentinel"
participant Handler as "SentinelFallbackHandler"
Client->>GW : "请求"
GW->>Sentinel : "触发限流/熔断检查"
Sentinel-->>GW : "触发降级"
GW->>Handler : "调用降级处理器"
Handler-->>Client : "返回降级响应"
```

**图表来源**
- [GatewayConfig.java:17-22](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/GatewayConfig.java#L17-L22)
- [SentinelFallbackHandler.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/SentinelFallbackHandler.java)
- [bootstrap.yml:73-87](file://staitech-gateway/src/main/resources/bootstrap.yml#L73-L87)

**章节来源**
- [GatewayConfig.java:14-23](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/GatewayConfig.java#L14-L23)
- [bootstrap.yml:73-87](file://staitech-gateway/src/main/resources/bootstrap.yml#L73-L87)

### Swagger文档聚合与访问
- 聚合配置：通过SwaggerProvider与RouterFunctionConfiguration注册Swagger路由。
- 访问方式：SwaggerHandler提供聚合文档访问入口。
- 验证码文档：ValidateCodeHandler提供验证码相关接口文档。

```mermaid
graph LR
A["SwaggerProvider"] --> B["RouterFunctionConfiguration"]
B --> C["SwaggerHandler"]
A --> D["ValidateCodeHandler"]
```

**图表来源**
- [SwaggerProvider.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/SwaggerProvider.java)
- [RouterFunctionConfiguration.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/RouterFunctionConfiguration.java)
- [SwaggerHandler.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/SwaggerHandler.java)
- [ValidateCodeHandler.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/ValidateCodeHandler.java)

**章节来源**
- [SwaggerProvider.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/SwaggerProvider.java)
- [RouterFunctionConfiguration.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/RouterFunctionConfiguration.java)
- [SwaggerHandler.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/SwaggerHandler.java)
- [ValidateCodeHandler.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/ValidateCodeHandler.java)

## 依赖分析
- 组件耦合：
  - AuthFilter依赖RedisService与IgnoreWhiteProperties，耦合度适中。
  - ValidateCodeFilter依赖ValidateCodeService与CaptchaProperties，职责清晰。
  - XSS过滤器依赖XssProperties与EscapeUtil，关注点分离。
  - 负载均衡器与过滤器解耦，便于扩展不同服务类型的负载策略。
- 外部依赖：
  - Nacos用于配置中心与Sentinel规则持久化。
  - Redis用于会话状态存储。
  - Sentinel用于限流与熔断。

```mermaid
graph TB
Auth["AuthFilter"] --> R["RedisService"]
Auth --> W["IgnoreWhiteProperties"]
VC["ValidateCodeFilter"] --> VS["ValidateCodeService"]
VC --> CP["CaptchaProperties"]
XSS["XssFilter"] --> XP["XssProperties"]
XSS --> EU["EscapeUtil"]
LB["ImageReactiveLoadBalancerClientFilter"] --> ILB["ImageLoadBalancer"]
```

**图表来源**
- [AuthFilter.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/AuthFilter.java)
- [ValidateCodeFilter.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ValidateCodeFilter.java)
- [XssFilter.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/XssFilter.java)
- [ImageReactiveLoadBalancerClientFilter.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ImageReactiveLoadBalancerClientFilter.java)
- [ImageLoadBalancer.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/loadbalancer/ImageLoadBalancer.java)

**章节来源**
- [AuthFilter.java:31-159](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/AuthFilter.java#L31-L159)
- [ValidateCodeFilter.java:26-80](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ValidateCodeFilter.java#L26-L80)
- [XssFilter.java:30-124](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/XssFilter.java#L30-L124)
- [ImageReactiveLoadBalancerClientFilter.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ImageReactiveLoadBalancerClientFilter.java)
- [ImageLoadBalancer.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/loadbalancer/ImageLoadBalancer.java)

## 性能考虑
- 线程池与连接池
  - HTTP客户端连接超时、响应超时、最大连接数、获取超时等参数在bootstrap.yml中集中配置，建议根据QPS与RT调优。
  - Netty连接超时与Tomcat连接超时需与上游保持一致，避免资源浪费。
- 过滤器顺序
  - 将代价较低的过滤器（如XSS）置于较前位置，减少后续处理成本。
  - 将认证与黑名单检查放在负载均衡之前，尽早拒绝无效请求。
- 缓存与会话
  - Redis键命名遵循CacheConstants规范，注意键空间与过期策略，避免内存膨胀。
- 负载均衡
  - 图片服务使用自定义负载均衡器，建议结合实例健康状态与延迟指标动态调整权重。
- 日志与监控
  - 在关键节点增加结构化日志，配合Sentinel仪表盘与Nacos控制台进行实时观测。

[本节为通用性能建议，无需具体文件引用]

## 故障排查指南
- 认证失败
  - 检查Token是否存在、前缀是否正确、JWT是否可解析、Redis登录态是否过期。
  - 关注AuthFilter中的错误输出与UNAUTHORIZED响应。
- XSS防护导致请求异常
  - 确认请求方法与Content-Type是否满足XSS过滤器条件；必要时调整excludeUrls。
- 验证码校验失败
  - 核对请求体字段code与uuid是否正确传递；检查ValidateCodeService实现与CaptchaProperties开关。
- 黑名单拦截
  - 检查BlackListUrlFilter的正则配置，确认“**”通配符转换是否符合预期。
- 限流/熔断
  - 查看Sentinel控制台与Nacos规则配置；确认规则dataId与group是否正确。
- Swagger文档无法访问
  - 检查SwaggerProvider与RouterFunctionConfiguration是否正确注册；确认SwaggerHandler路由可达。

**章节来源**
- [AuthFilter.java:119-122](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/AuthFilter.java#L119-L122)
- [XssFilter.java:38-63](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/XssFilter.java#L38-L63)
- [ValidateCodeFilter.java:53-62](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ValidateCodeFilter.java#L53-L62)
- [BlackListUrlFilter.java:24-28](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/BlackListUrlFilter.java#L24-L28)
- [bootstrap.yml:73-87](file://staitech-gateway/src/main/resources/bootstrap.yml#L73-L87)

## 结论
本网关模块以Spring Cloud Gateway为核心，结合Nacos、Sentinel与Redis，构建了具备认证、XSS防护、验证码校验、黑名单拦截、自定义负载均衡与限流熔断的完整API网关体系。通过合理的过滤器顺序与配置管理，能够稳定支撑高并发场景下的API治理需求。建议在生产环境中持续优化连接池参数、完善监控告警，并定期审查Sentinel规则与黑名单策略。

[本节为总结性内容，无需具体文件引用]

## 附录
- 关键常量与工具
  - 安全常量：用户标识、请求头键、令牌前缀等。
  - 工具类：JWT解析、Servlet响应写出、HTML转义与过滤。
- 配置要点
  - bootstrap.yml中关于HTTP客户端、Nacos、Sentinel的关键参数。
  - 各过滤器的开关与排除列表配置项。

**章节来源**
- [SecurityConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java)
- [TokenConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/TokenConstants.java)
- [JwtUtils.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/JwtUtils.java)
- [ServletUtils.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/ServletUtils.java)
- [HTMLFilter.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/html/HTMLFilter.java)
- [bootstrap.yml:28-87](file://staitech-gateway/src/main/resources/bootstrap.yml#L28-L87)