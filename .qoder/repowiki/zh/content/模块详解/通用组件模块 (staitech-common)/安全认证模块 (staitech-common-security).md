# 安全认证模块 (staitech-common-security)

<cite>
**本文引用的文件**
- [RequiresPermissions.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresPermissions.java)
- [RequiresRoles.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresRoles.java)
- [RequiresLogin.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresLogin.java)
- [RequiresSpecialPermissions.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresSpecialPermissions.java)
- [Logical.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/Logical.java)
- [PreAuthorizeAspect.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java)
- [AuthUtil.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthUtil.java)
- [AuthLogic.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthLogic.java)
- [SecurityUtils.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java)
- [WebMvcConfig.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/config/WebMvcConfig.java)
- [HeaderInterceptor.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/interceptor/HeaderInterceptor.java)
- [FeignRequestInterceptor.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/feign/FeignRequestInterceptor.java)
- [TokenService.java](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java)
- [SecurityConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java)
- [TokenConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/TokenConstants.java)
- [spring.factories](file://staitech-common/staitech-common-security/src/main/resources/META-INF/spring.factories)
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
本文件系统性地文档化安全认证模块（staitech-common-security），覆盖权限注解体系（@RequiresPermissions、@RequiresRoles、@RequiresLogin、@RequiresSpecialPermissions）、PreAuthorizeAspect切面工作原理、SecurityUtils工具类能力、WebMvcConfig拦截器与跨域配置、FeignRequestInterceptor微服务间权限传递机制，并提供最佳实践与常见问题解决方案。

## 项目结构
安全认证模块采用“注解 + 切面 + 工具类 + 拦截器 + Feign拦截器 + Token服务”的分层设计，结合Spring Boot自动装配与AOP实现声明式权限控制。

```mermaid
graph TB
subgraph "安全注解"
RP["@RequiresPermissions"]
RR["@RequiresRoles"]
RL["@RequiresLogin"]
RSP["@RequiresSpecialPermissions"]
LG["Logical 枚举"]
end
subgraph "切面与鉴权"
PAS["PreAuthorizeAspect"]
AU["AuthUtil"]
AL["AuthLogic"]
end
subgraph "工具与配置"
SU["SecurityUtils"]
WMC["WebMvcConfig"]
HI["HeaderInterceptor"]
FRI["FeignRequestInterceptor"]
TS["TokenService"]
end
subgraph "常量"
SC["SecurityConstants"]
TC["TokenConstants"]
end
RP --> AL
RR --> AL
RL --> AL
RSP --> AL
PAS --> AU
AU --> AL
HI --> SU
FRI --> SU
WMC --> HI
AL --> TS
SU --> SC
SU --> TC
```

图示来源
- [PreAuthorizeAspect.java:1-149](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L1-L149)
- [AuthUtil.java:1-158](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthUtil.java#L1-L158)
- [AuthLogic.java:1-392](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthLogic.java#L1-L392)
- [SecurityUtils.java:1-163](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java#L1-L163)
- [WebMvcConfig.java:1-34](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/config/WebMvcConfig.java#L1-L34)
- [HeaderInterceptor.java:1-86](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/interceptor/HeaderInterceptor.java#L1-L86)
- [FeignRequestInterceptor.java:1-49](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/feign/FeignRequestInterceptor.java#L1-L49)
- [TokenService.java:1-190](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L1-L190)
- [SecurityConstants.java:1-45](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java#L1-L45)
- [TokenConstants.java:1-26](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/TokenConstants.java#L1-L26)

章节来源
- [spring.factories:1-7](file://staitech-common/staitech-common-security/src/main/resources/META-INF/spring.factories#L1-L7)

## 核心组件
- 权限注解体系：用于在方法或类型上声明登录、角色、权限及特殊权限要求，支持AND/OR逻辑组合。
- PreAuthorizeAspect：基于AOP的环绕通知，扫描目标方法上的权限注解并委托AuthUtil/AuthLogic完成鉴权。
- AuthUtil/AuthLogic：对外暴露静态方法，内部委派具体逻辑；负责登录态校验、角色/权限匹配、专题权限解析与过期校验。
- SecurityUtils：提供当前用户信息获取、角色列表、组织机构ID、Token解析、密码加密/匹配等工具方法。
- WebMvcConfig/HeaderInterceptor：注册拦截器，预处理请求头中的用户标识与Token，填充线程上下文并维护MDC日志追踪。
- FeignRequestInterceptor：在微服务间调用时透传用户标识与授权头，保障下游服务可识别调用方身份。
- TokenService：基于Redis与JWT的Token管理，提供创建、读取、刷新、删除与有效期校验。

章节来源
- [RequiresPermissions.java:1-26](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresPermissions.java#L1-L26)
- [RequiresRoles.java:1-26](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresRoles.java#L1-L26)
- [RequiresLogin.java:1-19](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresLogin.java#L1-L19)
- [RequiresSpecialPermissions.java:1-26](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresSpecialPermissions.java#L1-L26)
- [Logical.java:1-21](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/Logical.java#L1-L21)
- [PreAuthorizeAspect.java:1-149](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L1-L149)
- [AuthUtil.java:1-158](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthUtil.java#L1-L158)
- [AuthLogic.java:1-392](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthLogic.java#L1-L392)
- [SecurityUtils.java:1-163](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java#L1-L163)
- [WebMvcConfig.java:1-34](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/config/WebMvcConfig.java#L1-L34)
- [HeaderInterceptor.java:1-86](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/interceptor/HeaderInterceptor.java#L1-L86)
- [FeignRequestInterceptor.java:1-49](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/feign/FeignRequestInterceptor.java#L1-L49)
- [TokenService.java:1-190](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L1-L190)

## 架构总览
下图展示从请求进入应用到方法执行的完整鉴权链路，包括拦截器、切面与鉴权逻辑的协作关系。

```mermaid
sequenceDiagram
participant C as "客户端"
participant G as "网关/路由"
participant S as "业务控制器"
participant INT as "HeaderInterceptor"
participant AOP as "PreAuthorizeAspect"
participant AU as "AuthUtil"
participant AL as "AuthLogic"
participant TS as "TokenService"
C->>G : "HTTP请求(含Authorization等头)"
G->>S : "转发请求"
S->>INT : "preHandle(读取头并校验Token)"
INT->>TS : "getLoginUser(token)"
TS-->>INT : "LoginUser"
INT->>AL : "verifyLoginUserExpire(loginUser)"
INT-->>S : "设置SecurityContextHolder/MDC"
S->>AOP : "执行被@Requires*注解的方法"
AOP->>AU : "checkLogin/checkRole/checkPermi/checkSpecialPermi"
AU->>AL : "委派具体校验逻辑"
AL->>TS : "必要时读取/刷新用户缓存"
AL-->>AU : "校验结果(通过/抛异常)"
AU-->>AOP : "返回"
AOP-->>S : "继续执行业务逻辑"
S-->>C : "响应结果"
```

图示来源
- [HeaderInterceptor.java:44-73](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/interceptor/HeaderInterceptor.java#L44-L73)
- [PreAuthorizeAspect.java:58-82](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L58-L82)
- [AuthUtil.java:23-52](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthUtil.java#L23-L52)
- [AuthLogic.java:38-57](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthLogic.java#L38-L57)
- [TokenService.java:88-110](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L88-L110)

## 详细组件分析

### 权限注解体系
- @RequiresLogin：仅登录态有效方可访问，常用于通用接口保护。
- @RequiresRoles：支持角色集合的AND/OR校验，适用于角色级访问控制。
- @RequiresPermissions：支持权限集合的AND/OR校验，适用于细粒度资源权限控制。
- @RequiresSpecialPermissions：针对“专题”场景的权限校验，结合业务主键（如specialId）动态计算权限集。
- Logical枚举：AND表示“全部满足”，OR表示“任一满足”。

使用建议
- 在Controller层对公共接口使用@RequiresLogin；对受控资源使用@RequiresPermissions；对管理功能使用@RequiresRoles。
- 对多租户/专题场景优先使用@RequiresSpecialPermissions，并确保方法参数中存在specialId字段以便切面反射提取。

章节来源
- [RequiresLogin.java:1-19](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresLogin.java#L1-L19)
- [RequiresRoles.java:1-26](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresRoles.java#L1-L26)
- [RequiresPermissions.java:1-26](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresPermissions.java#L1-L26)
- [RequiresSpecialPermissions.java:1-26](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/RequiresSpecialPermissions.java#L1-L26)
- [Logical.java:1-21](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/annotation/Logical.java#L1-L21)

### PreAuthorizeAspect权限切面
- 切点表达式：拦截带有@RequiresLogin、@RequiresPermissions、@RequiresSpecialPermissions、@RequiresRoles的方法。
- 环绕逻辑：遍历方法参数，反射查找specialId字段；随后读取方法注解并调用AuthUtil对应校验方法；最终执行原方法。
- 特殊权限支持：当存在@RequiresSpecialPermissions时，切面从参数对象中反射获取specialId并传入AuthUtil.checkSpecialPermi。

```mermaid
flowchart TD
Start(["进入环绕通知"]) --> Args["遍历方法参数"]
Args --> FindField{"是否存在specialId字段?"}
FindField --> |是| GetId["反射获取specialId"]
FindField --> |否| NoId["specialId=null"]
GetId --> ReadAnn["读取方法注解"]
NoId --> ReadAnn
ReadAnn --> CheckLogin{"@RequiresLogin?"}
CheckLogin --> |是| CallLogin["AuthUtil.checkLogin()"]
CheckLogin --> |否| Next1["跳过"]
CallLogin --> Next1
Next1 --> CheckRoles{"@RequiresRoles?"}
CheckRoles --> |是| CallRole["AuthUtil.checkRole()"]
CheckRoles --> |否| Next2["跳过"]
CallRole --> Next2
Next2 --> CheckPerms{"@RequiresPermissions?"}
CheckPerms --> |是| CallPermi["AuthUtil.checkPermi()"]
CheckPerms --> |否| Next3["跳过"]
CallPermi --> Next3
Next3 --> CheckSpec{"@RequiresSpecialPermissions?"}
CheckSpec --> |是| CallSpec["AuthUtil.checkSpecialPermi(specialId)"]
CheckSpec --> |否| Proceed["执行原方法"]
CallSpec --> Proceed
Proceed --> End(["返回"])
```

图示来源
- [PreAuthorizeAspect.java:58-82](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L58-L82)
- [PreAuthorizeAspect.java:123-147](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L123-L147)

章节来源
- [PreAuthorizeAspect.java:1-149](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L1-L149)

### AuthUtil与AuthLogic鉴权逻辑
- AuthUtil：对外静态入口，委派AuthLogic完成登录、角色、权限与专题权限校验；并提供hasRole/hasPermi、checkRole/checkPermi等便捷方法。
- AuthLogic：
  - 登录态校验：从请求头解析Token，读取SecurityContextHolder中的LoginUser，必要时抛出未登录异常。
  - 角色校验：支持AND/OR，匹配规则包含通配符与管理员角色。
  - 权限校验：支持AND/OR，支持“*:*:*”通配符与Ant风格匹配。
  - 专题权限：按specialId聚合SpecialRole的权限集合，管理员直接放行。
  - 过期校验：当距离过期时间小于阈值时自动刷新Token缓存。

```mermaid
classDiagram
class AuthUtil {
+checkLogin()
+checkRole(RequiresRoles)
+checkPermi(RequiresPermissions)
+checkSpecialPermi(RequiresSpecialPermissions, Long)
+hasRole(String) boolean
+hasPermi(String) boolean
+checkRole(String)
+checkPermi(String)
+logout()
+logoutByToken(String)
+getLoginUser(String) LoginUser
+verifyLoginUserExpire(LoginUser)
}
class AuthLogic {
+checkLogin()
+checkRole(RequiresRoles)
+checkPermi(RequiresPermissions)
+checkSpecialPermi(RequiresSpecialPermissions, Long)
+checkRoleAnd(String...)
+checkRoleOr(String...)
+checkPermiAnd(String...)
+checkPermiOr(String...)
+checkSpecialPermiAnd(Long, String...)
+checkSpecialPermiOr(Long, String...)
+getRoleList() Set~String~
+getPermiList() Set~String~
+getSpecialPermiList(Long) Set~String~
+hasRole(String) boolean
+hasPermi(String) boolean
+logout()
+logoutByToken(String)
+getLoginUser(String) LoginUser
+verifyLoginUserExpire(LoginUser)
}
AuthUtil --> AuthLogic : "委派"
```

图示来源
- [AuthUtil.java:14-158](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthUtil.java#L14-L158)
- [AuthLogic.java:22-392](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthLogic.java#L22-L392)

章节来源
- [AuthUtil.java:1-158](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthUtil.java#L1-L158)
- [AuthLogic.java:1-392](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthLogic.java#L1-L392)

### SecurityUtils安全工具类
- 用户信息：获取用户ID、用户名、用户Key、组织机构ID、当前登录用户对象。
- 角色与权限：获取角色列表、判断是否为组织管理员、判断是否为超级管理员。
- Token处理：从请求头解析Token、裁剪前缀、替换前缀。
- 密码处理：BCrypt加密与匹配。
- 适用场景：在业务代码中快速获取当前用户上下文、进行基础权限判断与密码校验。

章节来源
- [SecurityUtils.java:1-163](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/utils/SecurityUtils.java#L1-L163)

### WebMvcConfig与HeaderInterceptor拦截器
- WebMvcConfig：注册HeaderInterceptor，对所有路径生效，排除登录、登出、刷新等公开接口，设置较低优先级避免干扰其他拦截器。
- HeaderInterceptor：
  - 预处理：从请求头读取用户ID、用户名、用户Key，填充SecurityContextHolder。
  - 认证：通过SecurityUtils获取Token并调用AuthUtil.getLoginUser解析用户；若存在则校验有效期并写入SecurityContextHolder。
  - 日志：设置MDC追踪ID、用户ID、组织ID、IP。
  - 清理：请求完成后移除SecurityContextHolder与MDC。

```mermaid
sequenceDiagram
participant C as "客户端"
participant W as "WebMvcConfig"
participant I as "HeaderInterceptor"
participant AU as "AuthUtil"
participant TS as "TokenService"
C->>W : "请求进入"
W->>I : "preHandle"
I->>I : "读取Header(user_id, username, user_key)"
I->>AU : "getLoginUser(token)"
AU->>TS : "getLoginUser(token)"
TS-->>AU : "LoginUser"
I->>AU : "verifyLoginUserExpire(loginUser)"
I-->>C : "继续后续处理"
C-->>I : "afterCompletion"
I->>I : "清理SecurityContextHolder/MDC"
```

图示来源
- [WebMvcConfig.java:17-24](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/config/WebMvcConfig.java#L17-L24)
- [HeaderInterceptor.java:44-73](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/interceptor/HeaderInterceptor.java#L44-L73)

章节来源
- [WebMvcConfig.java:1-34](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/config/WebMvcConfig.java#L1-L34)
- [HeaderInterceptor.java:1-86](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/interceptor/HeaderInterceptor.java#L1-L86)

### FeignRequestInterceptor微服务间权限传递
- 作用：在Feign远程调用时，从当前请求的HttpServlet请求中读取用户标识与授权头，透传至下游服务。
- 关键头：user_id、username、authorization。
- 客户端IP：通过X-Forwarded-For传递真实客户端IP，便于下游审计与风控。

```mermaid
sequenceDiagram
participant APP as "本服务Controller"
participant F as "Feign客户端"
participant S as "下游服务"
participant INT as "FeignRequestInterceptor"
APP->>F : "发起远程调用"
F->>INT : "apply(RequestTemplate)"
INT->>INT : "从当前请求头读取user_id/username/authorization"
INT-->>F : "设置RequestTemplate头部"
F->>S : "带权限头的HTTP请求"
S-->>F : "响应"
F-->>APP : "返回结果"
```

图示来源
- [FeignRequestInterceptor.java:21-48](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/feign/FeignRequestInterceptor.java#L21-L48)

章节来源
- [FeignRequestInterceptor.java:1-49](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/feign/FeignRequestInterceptor.java#L1-L49)

### TokenService令牌服务
- 创建令牌：生成随机token，写入LoginUser并缓存至Redis，同时签发JWT。
- 读取令牌：从请求头解析token，解析user_key并从Redis读取LoginUser。
- 刷新策略：当距离过期时间小于阈值时自动刷新缓存，延长有效期。
- 注销：根据token删除Redis中的用户缓存。

章节来源
- [TokenService.java:1-190](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L1-L190)

## 依赖分析
- 组件耦合
  - PreAuthorizeAspect依赖AuthUtil；AuthUtil委派AuthLogic；AuthLogic依赖TokenService与SecurityUtils。
  - HeaderInterceptor依赖AuthUtil与SecurityUtils；FeignRequestInterceptor依赖SecurityUtils。
  - WebMvcConfig依赖HeaderInterceptor。
- 外部依赖
  - Redis用于Token缓存；JWT用于令牌签发与解析；AOP与Spring MVC用于拦截与切面织入。
- 自动装配
  - spring.factories自动注册WebMvcConfig、TokenService、PreAuthorizeAspect、InnerAuthAspect与全局异常处理器。

```mermaid
graph TB
PAS["PreAuthorizeAspect"] --> AU["AuthUtil"]
AU --> AL["AuthLogic"]
AL --> TS["TokenService"]
HI["HeaderInterceptor"] --> AU
HI --> SU["SecurityUtils"]
FRI["FeignRequestInterceptor"] --> SU
WMC["WebMvcConfig"] --> HI
SC["SecurityConstants"] --> SU
TC["TokenConstants"] --> SU
```

图示来源
- [spring.factories:1-7](file://staitech-common/staitech-common-security/src/main/resources/META-INF/spring.factories#L1-L7)
- [PreAuthorizeAspect.java:7-11](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L7-L11)
- [AuthUtil.java:3-7](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthUtil.java#L3-L7)
- [AuthLogic.java:3-12](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthLogic.java#L3-L12)
- [HeaderInterceptor.java:3-7](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/interceptor/HeaderInterceptor.java#L3-L7)
- [FeignRequestInterceptor.java:3-11](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/feign/FeignRequestInterceptor.java#L3-L11)
- [WebMvcConfig.java:3-5](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/config/WebMvcConfig.java#L3-L5)
- [SecurityConstants.java:8-44](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java#L8-L44)
- [TokenConstants.java:8-25](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/TokenConstants.java#L8-L25)

## 性能考虑
- Token缓存：Redis缓存LoginUser，减少数据库查询；合理设置过期时间与刷新阈值，避免频繁IO。
- AOP开销：仅对标注权限注解的方法生效，避免对无权限控制的接口造成额外负担。
- 拦截器顺序：将HeaderInterceptor置于较低优先级，确保不会阻塞其他必要拦截器。
- Feign透传：仅透传必要头信息，避免冗余字段增加网络开销。

## 故障排查指南
- 未登录/无效Token
  - 现象：抛出未登录异常。
  - 排查：确认请求头是否包含正确的Authorization；确认Token未过期；检查Redis中是否存在对应缓存。
  - 相关位置
    - [AuthLogic.java:47-57](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthLogic.java#L47-L57)
    - [TokenService.java:99-110](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L99-L110)
- 角色/权限不足
  - 现象：抛出角色或权限异常。
  - 排查：核对用户角色/权限集合；确认注解逻辑（AND/OR）与权限字符串格式；检查通配符与Ant匹配规则。
  - 相关位置
    - [AuthLogic.java:103-127](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthLogic.java#L103-L127)
    - [AuthLogic.java:134-158](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthLogic.java#L134-L158)
- 专题权限不生效
  - 现象：@RequiresSpecialPermissions校验失败。
  - 排查：确认方法参数中存在specialId字段且可被反射读取；确认LoginUser.specialRoleList包含对应specialId的权限。
  - 相关位置
    - [PreAuthorizeAspect.java:90-118](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/aspect/PreAuthorizeAspect.java#L90-L118)
    - [AuthLogic.java:272-286](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/auth/AuthLogic.java#L272-L286)
- 微服务间鉴权丢失
  - 现象：下游服务无法识别调用方身份。
  - 排查：确认FeignRequestInterceptor是否生效；上游是否正确传递user_id/username/authorization头；下游是否正确读取。
  - 相关位置
    - [FeignRequestInterceptor.java:21-48](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/feign/FeignRequestInterceptor.java#L21-L48)
- Token过期刷新异常
  - 现象：频繁提示过期或刷新失败。
  - 排查：检查Redis连接与键空间；确认过期阈值与刷新时间配置；核对系统时间一致性。
  - 相关位置
    - [TokenService.java:139-145](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/service/TokenService.java#L139-L145)

## 结论
本模块通过注解驱动的声明式权限控制、AOP切面与拦截器的协同、以及Feign头透传机制，构建了完整的前后端与微服务间安全认证体系。配合TokenService的Redis缓存与JWT签发，实现了高可用、可扩展的安全访问控制方案。

## 附录

### 常用配置与常量
- 请求头字段
  - Authorization：令牌头
  - user_id：用户ID
  - username：用户名
  - user_key：用户标识
- 令牌常量
  - Authorization头名与Bearer前缀
- 排除路径
  - 登录、登出、刷新等公开接口无需拦截

章节来源
- [SecurityConstants.java:13-44](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/SecurityConstants.java#L13-L44)
- [TokenConstants.java:13-18](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/TokenConstants.java#L13-L18)
- [WebMvcConfig.java:14-23](file://staitech-common/staitech-common-security/src/main/java/cn/staitech/common/security/config/WebMvcConfig.java#L14-L23)