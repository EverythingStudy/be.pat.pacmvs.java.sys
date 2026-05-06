# 容器和Docker问题排查指南

<cite>
**本文档引用的文件**
- [docker-compose.yml](file://docker/docker-compose.yml)
- [deploy.sh](file://docker/deploy.sh)
- [copy.sh](file://docker/copy.sh)
- [application.properties](file://docker/nacos/conf/application.properties)
- [nacos.dockerfile](file://docker/nacos/dockerfile)
- [mysql.dockerfile](file://docker/mysql/dockerfile)
- [nginx.dockerfile](file://docker/nginx/dockerfile)
- [redis.dockerfile](file://docker/redis/dockerfile)
- [gateway.dockerfile](file://docker/staitech/gateway/dockerfile)
- [auth.dockerfile](file://docker/staitech/auth/dockerfile)
- [system.dockerfile](file://docker/staitech/modules/system/dockerfile)
- [file.dockerfile](file://docker/staitech/modules/file/dockerfile)
- [job.dockerfile](file://docker/staitech/modules/job/dockerfile)
</cite>

## 目录
1. [简介](#简介)
2. [项目结构](#项目结构)
3. [核心组件](#核心组件)
4. [架构概览](#架构概览)
5. [详细组件分析](#详细组件分析)
6. [依赖关系分析](#依赖关系分析)
7. [性能与资源监控](#性能与资源监控)
8. [故障排查指南](#故障排查指南)
9. [最佳实践与恢复流程](#最佳实践与恢复流程)
10. [结论](#结论)

## 简介
本指南面向DevOps团队，聚焦于容器运行与部署中的常见问题，结合仓库内的Docker Compose编排文件与构建脚本，提供从语法检查、依赖验证、启动失败诊断、日志调试、网络配置、资源限制到重建与数据持久化的完整排查路径。文档同时给出可操作的命令与图示，帮助快速定位并解决问题。

## 项目结构
该仓库采用按功能模块组织的Docker目录结构，包含数据库、缓存、注册中心、网关、认证与各业务模块的镜像构建与编排定义。关键文件如下：
- 编排文件：docker/docker-compose.yml
- 部署脚本：docker/deploy.sh
- 构建复制脚本：docker/copy.sh
- 各组件Dockerfile与配置：docker/{nacos,mysql,nginx,redis}/dockerfile 及相应配置文件
- 应用服务Dockerfile：docker/staitech/{gateway,auth,modules/*}/dockerfile

```mermaid
graph TB
subgraph "编排层"
DC["docker-compose.yml"]
end
subgraph "基础设施"
MYSQL["MySQL 5.7<br/>端口:3306"]
REDIS["Redis<br/>端口:6379"]
NACOS["Nacos 注册中心<br/>端口:8848/9848/9849"]
end
subgraph "应用层"
NGINX["Nginx<br/>端口:80"]
GATEWAY["Gateway<br/>端口:8080"]
AUTH["Auth<br/>端口:9200"]
SYS["System Module<br/>端口:9201"]
GEN["Gen Module<br/>端口:9202"]
JOB["Job Module<br/>端口:9203"]
FILE["File Module<br/>端口:9300"]
end
DC --> MYSQL
DC --> REDIS
DC --> NACOS
DC --> NGINX
DC --> GATEWAY
DC --> AUTH
DC --> SYS
DC --> GEN
DC --> JOB
DC --> FILE
```

图表来源
- [docker-compose.yml:1-141](file://docker/docker-compose.yml#L1-L141)

章节来源
- [docker-compose.yml:1-141](file://docker/docker-compose.yml#L1-L141)
- [deploy.sh:1-68](file://docker/deploy.sh#L1-L68)

## 核心组件
- 数据库层：MySQL 5.7，持久化配置、日志与数据卷挂载，初始化SQL通过Dockerfile ADD导入。
- 缓存层：Redis，配置文件挂载与数据卷挂载。
- 注册中心：Nacos，独立服务，依赖MySQL，暴露管理端点与访问日志。
- 网关与前端：Nginx作为反向代理，转发至Gateway；Gateway负责路由与鉴权。
- 业务服务：Auth、System、File、Job等微服务，均以JRE镜像为基础，打包JAR后运行。

章节来源
- [mysql.dockerfile:1-8](file://docker/mysql/dockerfile#L1-L8)
- [redis.dockerfile:1-14](file://docker/redis/dockerfile#L1-L14)
- [nacos.dockerfile:1-8](file://docker/nacos/dockerfile#L1-L8)
- [nginx.dockerfile:1-16](file://docker/nginx/dockerfile#L1-L16)
- [gateway.dockerfile:1-16](file://docker/staitech/gateway/dockerfile#L1-L16)
- [auth.dockerfile:1-16](file://docker/staitech/auth/dockerfile#L1-L16)
- [system.dockerfile:1-18](file://docker/staitech/modules/system/dockerfile#L1-L18)
- [file.dockerfile:1-16](file://docker/staitech/modules/file/dockerfile#L1-L16)
- [job.dockerfile:1-16](file://docker/staitech/modules/job/dockerfile#L1-L16)

## 架构概览
下图展示容器间的依赖关系与端口映射，有助于理解启动顺序与网络交互。

```mermaid
graph TB
MYSQL["MySQL<br/>3306"] --> NACOS["Nacos<br/>8848/9848/9849"]
REDIS["Redis<br/>6379"] --> GATEWAY["Gateway<br/>8080"]
REDIS --> AUTH["Auth<br/>9200"]
REDIS --> SYS["System<br/>9201"]
MYSQL --> AUTH
MYSQL --> SYS
MYSQL --> GEN["Gen<br/>9202"]
MYSQL --> JOB["Job<br/>9203"]
GATEWAY --> NGINX["Nginx<br/>80"]
AUTH --> NGINX
SYS --> NGINX
FILE["File<br/>9300"] --> NGINX
```

图表来源
- [docker-compose.yml:1-141](file://docker/docker-compose.yml#L1-L141)

章节来源
- [docker-compose.yml:1-141](file://docker/docker-compose.yml#L1-L141)

## 详细组件分析

### Docker Compose 语法检查与依赖验证
- 语法检查：使用 docker compose config 进行YAML语法与服务定义校验。
- 依赖验证：通过 depends_on 与 links 的组合判断启动顺序与网络连通性。
- 端口冲突：确认宿主端口映射唯一且防火墙放行。
- 卷挂载：核对本地路径存在性与权限，避免容器内路径覆盖或空挂载。

章节来源
- [docker-compose.yml:1-141](file://docker/docker-compose.yml#L1-L141)
- [deploy.sh:9-25](file://docker/deploy.sh#L9-L25)

### 容器启动失败常见原因与诊断
- 镜像拉取失败：检查网络与镜像源，优先使用本地构建（build字段）。
- 端口冲突：宿主端口被占用时需释放或修改映射。
- 资源不足：容器内存/CPU配额不足导致OOMKiller或启动超时。
- 依赖未就绪：Nacos未连接MySQL、Gateway无法发现服务实例。
- 配置错误：Nacos数据库连接串、用户名密码与实际不一致。

章节来源
- [application.properties:1-33](file://docker/nacos/conf/application.properties#L1-L33)
- [docker-compose.yml:1-141](file://docker/docker-compose.yml#L1-L141)

### 日志查看与调试技巧
- 查看容器日志：docker compose logs -f 服务名，配合时间戳过滤与关键字搜索。
- 日志级别配置：在应用配置中调整日志级别（如logback、log4j），或通过环境变量控制。
- 输出重定向：将标准输出重定向到文件，或使用日志收集系统（如Filebeat/Fluentd）集中采集。
- 访问日志：Nacos开启accesslog，便于审计与问题追踪。

章节来源
- [application.properties:16-17](file://docker/nacos/conf/application.properties#L16-L17)
- [nacos.dockerfile:1-8](file://docker/nacos/dockerfile#L1-L8)

### 容器网络配置问题
- 容器间通信：确保使用服务名而非localhost进行内部访问；links已过时，建议使用自定义网络与服务名。
- 主机网络访问：确认防火墙开放端口，脚本中已包含firewalld放行规则。
- DNS解析：若服务名解析异常，检查自定义网络与DNS设置。

章节来源
- [deploy.sh:9-25](file://docker/deploy.sh#L9-L25)
- [docker-compose.yml:64-67](file://docker/docker-compose.yml#L64-L67)

### 资源限制与性能监控
- CPU配额与内存限制：通过docker-compose的deploy.resources配置或docker run --memory/--cpus设置。
- 磁盘空间检查：定期清理镜像、容器、卷与日志，避免inode耗尽。
- 性能指标：结合Prometheus/Grafana采集容器CPU/内存/IO与应用指标。

章节来源
- [docker-compose.yml:1-141](file://docker/docker-compose.yml#L1-L141)

### 容器重建与数据持久化策略
- 数据持久化：MySQL与Redis的数据卷、Nacos日志卷、Nginx静态资源与日志卷均通过volumes挂载。
- 容器重建：先停止再删除旧容器，重新构建镜像并启动，确保数据卷不丢失。
- 配置热更新：Nacos配置文件挂载，修改后无需重启容器即可生效。

章节来源
- [docker-compose.yml:10-11](file://docker/docker-compose.yml#L10-L11)
- [docker-compose.yml:26-29](file://docker/docker-compose.yml#L26-L29)
- [docker-compose.yml:48-50](file://docker/docker-compose.yml#L48-L50)
- [docker-compose.yml:59-63](file://docker/docker-compose.yml#L59-L63)
- [nacos.dockerfile:6-7](file://docker/nacos/dockerfile#L6-L7)

## 依赖关系分析
下图展示服务间的启动依赖与链接关系，用于指导启动顺序与故障定位。

```mermaid
graph LR
MYSQL["MySQL"] --> NACOS["Nacos"]
REDIS["Redis"] --> GATEWAY["Gateway"]
REDIS --> AUTH["Auth"]
REDIS --> SYS["System"]
MYSQL --> AUTH
MYSQL --> SYS
MYSQL --> GEN["Gen"]
MYSQL --> JOB["Job"]
GATEWAY --> NGINX["Nginx"]
AUTH --> NGINX
SYS --> NGINX
FILE["File"] --> NGINX
```

图表来源
- [docker-compose.yml:17-18](file://docker/docker-compose.yml#L17-L18)
- [docker-compose.yml:75-78](file://docker/docker-compose.yml#L75-L78)
- [docker-compose.yml:86-89](file://docker/docker-compose.yml#L86-L89)
- [docker-compose.yml:97-102](file://docker/docker-compose.yml#L97-L102)
- [docker-compose.yml:110-113](file://docker/docker-compose.yml#L110-L113)
- [docker-compose.yml:64-67](file://docker/docker-compose.yml#L64-L67)

章节来源
- [docker-compose.yml:1-141](file://docker/docker-compose.yml#L1-L141)

## 性能与资源监控
- MySQL性能：通过命令行参数调优缓冲池大小与字符集，结合慢查询日志定位瓶颈。
- Redis性能：使用配置文件挂载，启用持久化与内存淘汰策略，监控命中率与延迟。
- 应用性能：在JVM启动参数中加入GC日志与性能分析参数，结合APM工具观测接口耗时。
- 监控体系：Prometheus抓取容器指标，Grafana可视化，告警规则覆盖CPU/内存/磁盘/网络。

章节来源
- [docker-compose.yml:30-37](file://docker/docker-compose.yml#L30-L37)
- [redis.dockerfile:1-14](file://docker/redis/dockerfile#L1-L14)

## 故障排查指南

### 启动顺序与依赖问题
- 现象：Nacos启动失败或报数据库连接异常。
- 排查步骤：
  1) 检查MySQL是否正常运行并完成初始化。
  2) 核对Nacos配置文件中的数据库URL、用户名与密码。
  3) 确认Nacos依赖MySQL的depends_on已生效。
- 相关配置参考：
  - [application.properties:1-6](file://docker/nacos/conf/application.properties#L1-L6)
  - [docker-compose.yml:17-18](file://docker/docker-compose.yml#L17-L18)

章节来源
- [application.properties:1-6](file://docker/nacos/conf/application.properties#L1-L6)
- [docker-compose.yml:17-18](file://docker/docker-compose.yml#L17-L18)

### 端口冲突与网络访问受限
- 现象：容器启动但端口不可访问。
- 排查步骤：
  1) 使用脚本放行端口或手动配置防火墙。
  2) 检查宿主端口是否被占用。
  3) 使用curl或浏览器测试端口连通性。
- 相关配置参考：
  - [deploy.sh:9-25](file://docker/deploy.sh#L9-L25)
  - [docker-compose.yml:13-16](file://docker/docker-compose.yml#L13-L16)
  - [docker-compose.yml:24-25](file://docker/docker-compose.yml#L24-L25)
  - [docker-compose.yml:46-47](file://docker/docker-compose.yml#L46-L47)
  - [docker-compose.yml:57-58](file://docker/docker-compose.yml#L57-L58)
  - [docker-compose.yml:73-74](file://docker/docker-compose.yml#L73-L74)
  - [docker-compose.yml:84-85](file://docker/docker-compose.yml#L84-L85)
  - [docker-compose.yml:95-96](file://docker/docker-compose.yml#L95-L96)
  - [docker-compose.yml:108-109](file://docker/docker-compose.yml#L108-L109)
  - [docker-compose.yml:118-119](file://docker/docker-compose.yml#L118-L119)
  - [docker-compose.yml:130-131](file://docker/docker-compose.yml#L130-L131)

章节来源
- [deploy.sh:9-25](file://docker/deploy.sh#L9-L25)
- [docker-compose.yml:13-16](file://docker/docker-compose.yml#L13-L16)
- [docker-compose.yml:24-25](file://docker/docker-compose.yml#L24-L25)
- [docker-compose.yml:46-47](file://docker/docker-compose.yml#L46-L47)
- [docker-compose.yml:57-58](file://docker/docker-compose.yml#L57-L58)
- [docker-compose.yml:73-74](file://docker/docker-compose.yml#L73-L74)
- [docker-compose.yml:84-85](file://docker/docker-compose.yml#L84-L85)
- [docker-compose.yml:95-96](file://docker/docker-compose.yml#L95-L96)
- [docker-compose.yml:108-109](file://docker/docker-compose.yml#L108-L109)
- [docker-compose.yml:118-119](file://docker/docker-compose.yml#L118-L119)
- [docker-compose.yml:130-131](file://docker/docker-compose.yml#L130-L131)

### 日志与调试
- 查看日志：docker compose logs -f 服务名，过滤ERROR与异常堆栈。
- 访问日志：Nacos开启accesslog，便于定位请求来源与响应状态。
- 调试技巧：临时提高日志级别，或在容器内使用netstat/ss查看端口监听状态。

章节来源
- [application.properties:16-17](file://docker/nacos/conf/application.properties#L16-L17)

### 数据持久化与重建
- 数据卷检查：确认MySQL与Redis数据卷路径存在且有写权限。
- 重建流程：停止服务 -> 删除容器 -> 清理无用镜像 -> 重新构建并启动。
- 配置热更新：修改Nacos配置文件后无需重启容器。

章节来源
- [docker-compose.yml:26-29](file://docker/docker-compose.yml#L26-L29)
- [docker-compose.yml:48-50](file://docker/docker-compose.yml#L48-L50)
- [docker-compose.yml:10-12](file://docker/docker-compose.yml#L10-L12)
- [nacos.dockerfile:6-7](file://docker/nacos/dockerfile#L6-L7)

## 最佳实践与恢复流程

### 部署最佳实践
- 分层构建：基础镜像统一版本，减少镜像体积与构建时间。
- 环境隔离：开发/测试/生产使用不同compose文件或环境变量。
- 健康检查：为关键服务添加健康检查，自动重启失败容器。
- 配置管理：敏感信息使用密钥管理服务，非敏感配置通过卷挂载。

### 故障恢复流程
```mermaid
flowchart TD
Start(["开始"]) --> Detect["检测故障类型"]
Detect --> Net{"网络/端口问题?"}
Net --> |是| FixPort["放行端口/修复映射"]
Net --> |否| Dep{"依赖未就绪?"}
Dep --> |是| StartDep["按顺序启动依赖服务"]
Dep --> |否| Config{"配置错误?"}
Config --> |是| FixConfig["修正配置并重启"]
Config --> |否| Resource{"资源不足?"}
Resource --> |是| Scale["扩容/调整配额"]
Resource --> |否| Logs["查看日志并定位"]
FixPort --> Verify["验证连通性"]
StartDep --> Verify
FixConfig --> Verify
Scale --> Verify
Logs --> Verify
Verify --> End(["结束"])
```

[此图为概念性流程图，不直接映射具体源码文件]

### 快速命令清单
- 语法检查：docker compose config
- 启动基础环境：sh docker/deploy.sh base
- 启动业务模块：sh docker/deploy.sh modules
- 放行端口：sh docker/deploy.sh port
- 查看日志：docker compose logs -f 服务名
- 停止/删除：docker compose stop/rm

章节来源
- [deploy.sh:1-68](file://docker/deploy.sh#L1-L68)

## 结论
通过规范的编排文件、完善的日志与监控体系、严格的依赖管理与资源限制，可以显著降低容器运行与部署的风险。建议在CI/CD流水线中集成语法检查与健康检查，并建立标准化的故障恢复流程，确保系统稳定与可维护性。