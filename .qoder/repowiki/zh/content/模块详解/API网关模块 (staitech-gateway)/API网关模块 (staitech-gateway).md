# API网关模块（staitech-gateway）文档

<cite>
**本文档引用的文件**
- [StaiTechGatewayApplication.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/StaiTechGatewayApplication.java)
- [GatewayConfig.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/GatewayConfig.java)
- [AuthFilter.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/AuthFilter.java)
- [ValidateCodeFilter.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ValidateCodeFilter.java)
- [XssFilter.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/XssFilter.java)
- [BlackListUrlFilter.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/BlackListUrlFilter.java)
- [IgnoreWhiteProperties.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/properties/IgnoreWhiteProperties.java)
- [CaptchaProperties.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/properties/CaptchaProperties.java)
- [XssProperties.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/properties/XssProperties.java)
- [ValidateCodeService.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/service/ValidateCodeService.java)
- [ValidateCodeServiceImpl.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/service/impl/ValidateCodeServiceImpl.java)
- [SentinelFallbackHandler.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/SentinelFallbackHandler.java)
- [RouterFunctionConfiguration.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/RouterFunctionConfiguration.java)
- [ImageLoadBalancer.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/loadbalancer/ImageLoadBalancer.java)
- [ImageReactiveLoadBalancerClientFilter.java](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ImageReactiveLoadBalancerClientFilter.java)
- [bootstrap.yml](file://staitech-gateway/src/main/resources/bootstrap.yml)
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
本文件为API网关模块（staitech-gateway）的全面技术文档，涵盖路由配置机制、过滤器链设计、负载均衡策略与安全防护措施。重点解析以下过滤器的工作原理与实现细节：身份验证过滤器（AuthFilter）、验证码过滤器（ValidateCodeFilter）、跨站脚本防护（XssFilter）、黑名单URL过滤器（BlackListUrlFilter）。同时提供网关配置、路由规则、限流策略与熔断降级的实现要点，并给出完整配置示例、性能优化建议与故障排查方法。

## 项目结构
网关模块采用Spring Cloud Gateway + Spring WebFlux实现，核心目录组织如下：
- config：网关配置与属性配置类（如忽略白名单、验证码、XSS等）
- filter：全局与局部过滤器（鉴权、验证码、XSS、黑名单、自定义负载均衡）
- handler：路由处理器（验证码生成、限流回退、Swagger等）
- service：业务服务接口与实现（验证码生成与校验）
- loadbalancer：自定义负载均衡策略
- resources：应用配置（bootstrap.yml）

```mermaid
graph TB
subgraph "网关应用"
A[StaiTechGatewayApplication 启动类]
B[GatewayConfig 限流异常处理配置]
C[RouterFunctionConfiguration 路由配置]
end
subgraph "过滤器层"
F1[AuthFilter 身份验证]
F2[ValidateCodeFilter 验证码]
F3[XssFilter XSS防护]
F4[BlackListUrlFilter 黑名单]
F5[ImageReactiveLoadBalancerClientFilter 自定义LB]
end
subgraph "服务层"
S1[ValidateCodeService 验证码接口]
S2[ValidateCodeServiceImpl 验证码实现]
end
subgraph "负载均衡"
L1[ImageLoadBalancer 自定义策略]
end
subgraph "配置"
P1[IgnoreWhiteProperties 白名单]
P2[CaptchaProperties 验证码配置]
P3[XssProperties XSS配置]
end
A --> B
A --> C
C --> S1
S1 --> S2
A --> F1
A --> F2
A --> F3
A --> F4
A --> F5
F5 --> L1
F1 --> P1
F2 --> P2
F3 --> P3
```

**图表来源**
- [StaiTechGatewayApplication.java:1-30](file://staitech-gateway/src/main/java/cn/staitech/gateway/StaiTechGatewayApplication.java#L1-L30)
- [GatewayConfig.java:1-23](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/GatewayConfig.java#L1-L23)
- [RouterFunctionConfiguration.java:1-32](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/RouterFunctionConfiguration.java#L1-L32)
- [AuthFilter.java:1-159](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/AuthFilter.java#L1-L159)
- [ValidateCodeFilter.java:1-80](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ValidateCodeFilter.java#L1-L80)
- [XssFilter.java:1-124](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/XssFilter.java#L1-L124)
- [BlackListUrlFilter.java:1-66](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/BlackListUrlFilter.java#L1-L66)
- [ImageReactiveLoadBalancerClientFilter.java:1-100](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ImageReactiveLoadBalancerClientFilter.java#L1-L100)
- [ValidateCodeService.java:1-24](file://staitech-gateway/src/main/java/cn/staitech/gateway/service/ValidateCodeService.java#L1-L24)
- [ValidateCodeServiceImpl.java:1-119](file://staitech-gateway/src/main/java/cn/staitech/gateway/service/impl/ValidateCodeServiceImpl.java#L1-L119)
- [ImageLoadBalancer.java:1-111](file://staitech-gateway/src/main/java/cn/staitech/gateway/loadbalancer/ImageLoadBalancer.java#L1-L111)
- [IgnoreWhiteProperties.java:1-34](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/properties/IgnoreWhiteProperties.java#L1-L34)
- [CaptchaProperties.java:1-47](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/properties/CaptchaProperties.java#L1-L47)
- [XssProperties.java:1-49](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/properties/XssProperties.java#L1-L49)

**章节来源**
- [StaiTechGatewayApplication.java:1-30](file://staitech-gateway/src/main/java/cn/staitech/gateway/StaiTechGatewayApplication.java#L1-L30)
- [bootstrap.yml:1-88](file://staitech-gateway/src/main/resources/bootstrap.yml#L1-L88)

## 核心组件
- 启动类与配置
  - 启动类启用服务发现与国际化消息源初始化
  - 网关限流异常处理通过配置类注册为最高优先级
- 过滤器链
  - 全局过滤器按顺序执行，包括鉴权、XSS防护、黑名单检查、验证码校验、自定义负载均衡
- 路由与处理器
  - 基于RouterFunctions定义验证码路由
  - 验证码生成与校验通过服务接口与实现完成
- 负载均衡
  - 自定义ImageLoadBalancer根据路径与主机名进行智能分流，支持一致性哈希与随机策略
- 安全配置
  - 白名单、验证码开关、XSS开关与排除路径通过属性类注入

**章节来源**
- [GatewayConfig.java:1-23](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/GatewayConfig.java#L1-L23)
- [RouterFunctionConfiguration.java:1-32](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/RouterFunctionConfiguration.java#L1-L32)
- [ImageReactiveLoadBalancerClientFilter.java:1-100](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ImageReactiveLoadBalancerClientFilter.java#L1-L100)
- [ImageLoadBalancer.java:1-111](file://staitech-gateway/src/main/java/cn/staitech/gateway/loadbalancer/ImageLoadBalancer.java#L1-L111)

## 架构总览
网关在请求进入时依次经过多个过滤器，完成鉴权、安全防护、路由选择与负载均衡，最终转发至后端服务。Sentinel负责限流与熔断，异常统一由限流回退处理器处理。

```mermaid
sequenceDiagram
participant Client as "客户端"
participant GW as "Spring Cloud Gateway"
participant Auth as "AuthFilter"
participant XSS as "XssFilter"
participant BL as "BlackListUrlFilter"
participant VC as "ValidateCodeFilter"
participant LB as "ImageReactiveLoadBalancerClientFilter"
participant SVC as "目标服务"
Client->>GW : 发起HTTP请求
GW->>Auth : 全局过滤器-鉴权
Auth-->>GW : 放行或拒绝
GW->>XSS : 全局过滤器-XSS防护
XSS-->>GW : 放行或拒绝
GW->>BL : 局部过滤器-黑名单检查
BL-->>GW : 放行或拒绝
GW->>VC : 局部过滤器-验证码校验
VC-->>GW : 放行或拒绝
GW->>LB : 自定义负载均衡
LB-->>GW : 选择服务实例
GW->>SVC : 转发请求
SVC-->>GW : 返回响应
GW-->>Client : 返回响应
```

**图表来源**
- [AuthFilter.java:43-104](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/AuthFilter.java#L43-L104)
- [XssFilter.java:38-64](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/XssFilter.java#L38-L64)
- [BlackListUrlFilter.java:19-32](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/BlackListUrlFilter.java#L19-L32)
- [ValidateCodeFilter.java:41-65](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ValidateCodeFilter.java#L41-L65)
- [ImageReactiveLoadBalancerClientFilter.java:48-96](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ImageReactiveLoadBalancerClientFilter.java#L48-L96)

## 详细组件分析

### 身份验证过滤器（AuthFilter）
- 功能概述
  - 对非白名单路径进行JWT鉴权，校验令牌有效性与登录状态，将用户信息注入请求头
- 关键流程
  - 路径匹配白名单放行
  - 提取并裁剪令牌前缀
  - 解析JWT并校验Redis中的登录状态
  - 将用户ID、用户名、用户键等信息编码后写入请求头
- 异常处理
  - 统一通过WebFlux响应工具输出未授权错误

```mermaid
flowchart TD
Start(["进入AuthFilter"]) --> GetPath["获取请求路径"]
GetPath --> CheckWhite{"是否命中白名单?"}
CheckWhite --> |是| Pass1["直接放行"]
CheckWhite --> |否| GetToken["提取令牌"]
GetToken --> HasToken{"令牌是否存在?"}
HasToken --> |否| Unauthorized1["返回未授权"]
HasToken --> |是| TrimPrefix["裁剪前缀"]
TrimPrefix --> PrefixOK{"前缀是否有效?"}
PrefixOK --> |否| Unauthorized2["返回未授权"]
PrefixOK --> |是| ParseJWT["解析JWT"]
ParseJWT --> JWTValid{"JWT是否有效?"}
JWTValid --> |否| Unauthorized3["返回未授权"]
JWTValid --> |是| CheckRedis["校验Redis登录状态"]
CheckRedis --> RedisOK{"是否在线?"}
RedisOK --> |否| Unauthorized4["返回未授权"]
RedisOK --> |是| InjectHeaders["注入用户信息到请求头"]
InjectHeaders --> Continue["继续过滤链"]
Pass1 --> End(["结束"])
Continue --> End
Unauthorized1 --> End
Unauthorized2 --> End
Unauthorized3 --> End
Unauthorized4 --> End
```

**图表来源**
- [AuthFilter.java:43-104](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/AuthFilter.java#L43-L104)

**章节来源**
- [AuthFilter.java:1-159](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/AuthFilter.java#L1-L159)
- [IgnoreWhiteProperties.java:1-34](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/properties/IgnoreWhiteProperties.java#L1-L34)

### 验证码过滤器（ValidateCodeFilter）
- 功能概述
  - 在登录/注册接口开启验证码校验，读取请求体并调用服务校验
- 关键流程
  - 判断路径是否为登录/注册且验证码开关开启
  - 从请求体解析JSON，调用服务校验验证码
  - 校验失败时直接返回错误响应

```mermaid
flowchart TD
Start(["进入ValidateCodeFilter"]) --> PathCheck["判断路径是否为登录/注册"]
PathCheck --> Enabled{"验证码开关是否开启?"}
Enabled --> |否| Pass["直接放行"]
Enabled --> |是| ReadBody["读取请求体JSON"]
ReadBody --> CallSvc["调用ValidateCodeService.checkCaptcha"]
CallSvc --> SvcOK{"校验是否通过?"}
SvcOK --> |否| ErrorResponse["返回错误响应"]
SvcOK --> |是| Continue["继续过滤链"]
Pass --> End(["结束"])
Continue --> End
ErrorResponse --> End
```

**图表来源**
- [ValidateCodeFilter.java:41-65](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ValidateCodeFilter.java#L41-L65)
- [ValidateCodeService.java:1-24](file://staitech-gateway/src/main/java/cn/staitech/gateway/service/ValidateCodeService.java#L1-L24)
- [ValidateCodeServiceImpl.java:98-117](file://staitech-gateway/src/main/java/cn/staitech/gateway/service/impl/ValidateCodeServiceImpl.java#L98-L117)

**章节来源**
- [ValidateCodeFilter.java:1-80](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ValidateCodeFilter.java#L1-L80)
- [CaptchaProperties.java:1-47](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/properties/CaptchaProperties.java#L1-L47)
- [ValidateCodeServiceImpl.java:1-119](file://staitech-gateway/src/main/java/cn/staitech/gateway/service/impl/ValidateCodeServiceImpl.java#L1-L119)

### 跨站脚本防护（XssFilter）
- 功能概述
  - 对非GET/DELETE且Content-Type为JSON的请求进行XSS清洗，支持排除路径
- 关键流程
  - 忽略GET/DELETE与非JSON请求
  - 匹配排除URL放行
  - 使用装饰器重写请求体，对JSON字符串进行XSS清理
  - 更新头部以适配新的请求体长度

```mermaid
flowchart TD
Start(["进入XssFilter"]) --> MethodCheck["是否为GET/DELETE?"]
MethodCheck --> |是| Pass["直接放行"]
MethodCheck --> |否| IsJson{"是否JSON请求?"}
IsJson --> |否| Pass
IsJson --> |是| ExcludeCheck["是否命中排除URL?"]
ExcludeCheck --> |是| Pass
ExcludeCheck --> |否| Decorate["装饰请求体并XSS清洗"]
Decorate --> Continue["继续过滤链"]
Pass --> End(["结束"])
Continue --> End
```

**图表来源**
- [XssFilter.java:38-105](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/XssFilter.java#L38-L105)

**章节来源**
- [XssFilter.java:1-124](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/XssFilter.java#L1-L124)
- [XssProperties.java:1-49](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/properties/XssProperties.java#L1-L49)

### 黑名单URL过滤器（BlackListUrlFilter）
- 功能概述
  - 通过正则表达式匹配黑名单URL，阻止非法访问
- 关键流程
  - 将配置的通配符转换为正则
  - 检查当前请求路径是否匹配任意黑名单模式
  - 匹配则直接拒绝请求

```mermaid
flowchart TD
Start(["进入BlackListUrlFilter"]) --> GetURL["获取请求路径"]
GetURL --> Match{"是否匹配黑名单正则?"}
Match --> |是| Deny["返回禁止访问"]
Match --> |否| Allow["继续过滤链"]
Deny --> End(["结束"])
Allow --> End
```

**图表来源**
- [BlackListUrlFilter.java:19-63](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/BlackListUrlFilter.java#L19-L63)

**章节来源**
- [BlackListUrlFilter.java:1-66](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/BlackListUrlFilter.java#L1-L66)

### 路由配置与验证码路由
- 路由定义
  - 通过RouterFunctions定义GET /code路由，交由ValidateCodeHandler处理
- 处理器职责
  - 与ValidateCodeService配合，生成验证码图片与UUID

```mermaid
sequenceDiagram
participant Client as "客户端"
participant Router as "RouterFunction"
participant Handler as "ValidateCodeHandler"
participant Service as "ValidateCodeService"
Client->>Router : GET /code
Router->>Handler : 路由到处理器
Handler->>Service : 生成验证码
Service-->>Handler : 返回{uuid, img}
Handler-->>Client : 返回验证码数据
```

**图表来源**
- [RouterFunctionConfiguration.java:24-30](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/RouterFunctionConfiguration.java#L24-L30)
- [ValidateCodeService.java:1-24](file://staitech-gateway/src/main/java/cn/staitech/gateway/service/ValidateCodeService.java#L1-L24)

**章节来源**
- [RouterFunctionConfiguration.java:1-32](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/RouterFunctionConfiguration.java#L1-L32)
- [ValidateCodeService.java:1-24](file://staitech-gateway/src/main/java/cn/staitech/gateway/service/ValidateCodeService.java#L1-L24)

### 负载均衡策略与实现
- 策略概述
  - 针对不同服务与路径进行差异化负载均衡：智能标注与智能评审分离、大图上传一致性哈希
- 关键逻辑
  - 服务实例为空时抛出异常
  - 单实例直接返回
  - 多实例时根据路径关键字与主机名选择特定实例
  - 大图上传基于imageId进行一致性哈希选择
  - 默认随机选择

```mermaid
flowchart TD
Start(["进入ImageLoadBalancer"]) --> GetIns["获取服务实例列表"]
GetIns --> NoIns{"实例数量为0?"}
NoIns --> |是| ThrowErr["抛出异常"]
NoIns --> |否| OneIns{"实例数量为1?"}
OneIns --> |是| ReturnOne["返回该实例"]
OneIns --> |否| Multi{"多实例场景"}
Multi --> PathCheck["根据路径关键字选择实例"]
PathCheck --> BigPic{"是否大图上传?"}
BigPic --> |是| ConsistentHash["基于imageId一致性哈希"]
BigPic --> |否| RandomSel["随机选择"]
ConsistentHash --> ReturnInst["返回选定实例"]
RandomSel --> ReturnInst
ReturnOne --> End(["结束"])
ReturnInst --> End
ThrowErr --> End
```

**图表来源**
- [ImageLoadBalancer.java:47-109](file://staitech-gateway/src/main/java/cn/staitech/gateway/loadbalancer/ImageLoadBalancer.java#L47-L109)

**章节来源**
- [ImageLoadBalancer.java:1-111](file://staitech-gateway/src/main/java/cn/staitech/gateway/loadbalancer/ImageLoadBalancer.java#L1-L111)
- [ImageReactiveLoadBalancerClientFilter.java:1-100](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ImageReactiveLoadBalancerClientFilter.java#L1-L100)

### 限流策略与熔断降级
- 限流异常处理
  - 注册SentinelFallbackHandler为最高优先级，拦截BlockException并统一返回提示
- 规则来源
  - 通过Nacos数据源从sentinel-staitech-gateway数据ID加载流量控制规则

```mermaid
sequenceDiagram
participant Client as "客户端"
participant GW as "Spring Cloud Gateway"
participant Sentinel as "Sentinel"
participant Handler as "SentinelFallbackHandler"
Client->>GW : 请求
GW->>Sentinel : 流量控制检查
Sentinel-->>GW : 触发BlockException
GW->>Handler : 调用限流回退处理器
Handler-->>Client : 返回统一错误响应
```

**图表来源**
- [GatewayConfig.java:17-22](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/GatewayConfig.java#L17-L22)
- [SentinelFallbackHandler.java:23-40](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/SentinelFallbackHandler.java#L23-L40)
- [bootstrap.yml:73-88](file://staitech-gateway/src/main/resources/bootstrap.yml#L73-L88)

**章节来源**
- [GatewayConfig.java:1-23](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/GatewayConfig.java#L1-L23)
- [SentinelFallbackHandler.java:1-42](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/SentinelFallbackHandler.java#L1-L42)
- [bootstrap.yml:73-88](file://staitech-gateway/src/main/resources/bootstrap.yml#L73-L88)

## 依赖关系分析
- 组件耦合
  - 过滤器之间低耦合，通过Spring Cloud Gateway的过滤器链串联
  - 负载均衡器与过滤器解耦，通过选择器注入
- 外部依赖
  - Nacos用于服务注册与配置中心
  - Redis用于存储登录令牌与验证码
  - Sentinel用于限流与熔断
- 循环依赖
  - 通过构造器注入避免循环依赖问题

```mermaid
graph TB
Auth[AuthFilter] --> White[IgnoreWhiteProperties]
Auth --> Redis[RedisService]
VC[ValidateCodeFilter] --> VCSvc[ValidateCodeService]
VCSvc --> VCImp[ValidateCodeServiceImpl]
XSS[XssFilter] --> XSSProp[XssProperties]
LB[ImageReactiveLoadBalancerClientFilter] --> ILB[ImageLoadBalancer]
ILB --> Disc[DiscoveryClient]
GWConf[GatewayConfig] --> Sentinel[SentineFallbackHandler]
```

**图表来源**
- [AuthFilter.java:36-40](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/AuthFilter.java#L36-L40)
- [ValidateCodeFilter.java:31-35](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ValidateCodeFilter.java#L31-L35)
- [ValidateCodeServiceImpl.java:36-40](file://staitech-gateway/src/main/java/cn/staitech/gateway/service/impl/ValidateCodeServiceImpl.java#L36-L40)
- [XssFilter.java:34-36](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/XssFilter.java#L34-L36)
- [ImageReactiveLoadBalancerClientFilter.java:35-41](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ImageReactiveLoadBalancerClientFilter.java#L35-L41)
- [ImageLoadBalancer.java:34-37](file://staitech-gateway/src/main/java/cn/staitech/gateway/loadbalancer/ImageLoadBalancer.java#L34-L37)
- [GatewayConfig.java:17-22](file://staitech-gateway/src/main/java/cn/staitech/gateway/config/GatewayConfig.java#L17-L22)

**章节来源**
- [bootstrap.yml:48-88](file://staitech-gateway/src/main/resources/bootstrap.yml#L48-L88)

## 性能考虑
- 连接池与超时
  - HTTP客户端连接池类型为固定（FIXED），最大连接数较大，适合高并发场景
  - 连接超时、响应超时与最大空闲时间可按业务调整
- 负载均衡
  - 一致性哈希用于大图上传，降低热点与抖动
  - 智能标注与智能评审分离，提升资源利用率
- 过滤器顺序
  - 鉴权与XSS等前置过滤器应尽量早拦截无效请求，减少下游压力
- 缓存与异步
  - 验证码与登录状态使用Redis，注意过期时间与内存管理
  - WebFlux异步模型下，避免阻塞操作，充分利用非阻塞I/O

[本节为通用性能建议，无需具体文件分析]

## 故障排查指南
- 鉴权失败
  - 检查白名单配置是否正确
  - 确认令牌前缀与解析逻辑
  - 校验Redis中登录状态是否过期
- 验证码错误
  - 确认验证码开关与类型配置
  - 检查UUID与验证码是否匹配
- XSS防护导致请求异常
  - 检查排除URL配置
  - 确认Content-Type是否为JSON
- 负载均衡异常
  - 检查服务实例数量与主机名配置
  - 关注一致性哈希参数与路径关键字
- 限流与熔断
  - 查看Sentinel控制台与规则配置
  - 确认Nacos数据源是否正确加载规则

**章节来源**
- [AuthFilter.java:119-122](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/AuthFilter.java#L119-L122)
- [ValidateCodeFilter.java:59-62](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ValidateCodeFilter.java#L59-L62)
- [XssFilter.java:118-122](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/XssFilter.java#L118-L122)
- [ImageLoadBalancer.java:50-58](file://staitech-gateway/src/main/java/cn/staitech/gateway/loadbalancer/ImageLoadBalancer.java#L50-L58)
- [SentinelFallbackHandler.java:23-40](file://staitech-gateway/src/main/java/cn/staitech/gateway/handler/SentinelFallbackHandler.java#L23-L40)

## 结论
本网关模块通过完善的过滤器链与自定义负载均衡策略，在保证安全性的同时实现了灵活的路由与高可用的服务治理。结合Sentinel限流与Nacos配置中心，能够满足复杂业务场景下的性能与稳定性需求。建议在生产环境中持续监控过滤器链耗时、负载均衡命中率与限流指标，并根据业务变化动态调整白名单、验证码与XSS策略。

[本节为总结性内容，无需具体文件分析]

## 附录

### 网关配置示例（YAML片段）
- 基础配置
  - 端口、连接超时、Netty参数
- Nacos集成
  - 服务注册与配置中心地址、命名空间、分组
  - 共享配置与规则持久化
- Sentinel集成
  - 控制台地址与规则数据源

**章节来源**
- [bootstrap.yml:1-88](file://staitech-gateway/src/main/resources/bootstrap.yml#L1-L88)

### 过滤器链顺序参考
- AuthFilter：-200
- XssFilter：-100
- BlackListUrlFilter：默认顺序（局部过滤器）
- ValidateCodeFilter：默认顺序（局部过滤器）
- ImageReactiveLoadBalancerClientFilter：10150

**章节来源**
- [AuthFilter.java:155-159](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/AuthFilter.java#L155-L159)
- [XssFilter.java:118-122](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/XssFilter.java#L118-L122)
- [ImageReactiveLoadBalancerClientFilter.java:43-46](file://staitech-gateway/src/main/java/cn/staitech/gateway/filter/ImageReactiveLoadBalancerClientFilter.java#L43-L46)