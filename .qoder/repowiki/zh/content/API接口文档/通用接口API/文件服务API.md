# 文件服务API

<cite>
**本文引用的文件**
- [RemoteFileService.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteFileService.java)
- [SysFile.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysFile.java)
- [RemoteFileFallbackFactory.java](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/factory/RemoteFileFallbackFactory.java)
- [ServiceNameConstants.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/ServiceNameConstants.java)
- [FileUtils.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/file/FileUtils.java)
- [FileTypeUtils.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/file/FileTypeUtils.java)
- [MimeTypeUtils.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/file/MimeTypeUtils.java)
- [FileException.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/file/FileException.java)
- [FileNameLengthLimitExceededException.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/file/FileNameLengthLimitExceededException.java)
- [FileSizeLimitExceededException.java](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/file/FileSizeLimitExceededException.java)
- [dockerfile](file://docker/staitech/modules/file/dockerfile)
- [spring.factories](file://staitech-api/staitech-api-system/src/main/resources/META-INF/spring.factories)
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
本文件服务API提供统一的文件上传能力，通过声明式客户端远程调用“文件服务”模块（服务ID：staitech-file）。当前仓库中已实现的接口为文件上传，返回标准响应体包含文件名称与访问URL；同时配套了文件类型识别、下载校验、文件名合法性校验、媒体类型白名单等工具与异常类型，用于支撑文件上传与下载的安全与合规。

## 项目结构
- 接口定义与降级工厂位于API模块，负责声明远程文件服务接口与熔断回退逻辑。
- 工具类位于公共模块，提供文件读写、下载头设置、文件名与扩展名校验、媒体类型白名单等能力。
- 异常体系位于公共模块，对文件相关异常进行分类封装，便于统一处理。
- Docker镜像构建脚本位于docker目录，用于打包并运行文件服务模块。

```mermaid
graph TB
subgraph "API模块"
A["RemoteFileService.java"]
B["RemoteFileFallbackFactory.java"]
C["SysFile.java"]
D["spring.factories"]
end
subgraph "公共工具模块"
E["FileUtils.java"]
F["FileTypeUtils.java"]
G["MimeTypeUtils.java"]
end
subgraph "异常体系"
H["FileException.java"]
I["FileNameLengthLimitExceededException.java"]
J["FileSizeLimitExceededException.java"]
end
subgraph "部署"
K["dockerfile"]
end
A --> C
B --> A
A --> L["服务ID常量(ServiceNameConstants.java)"]
E --> F
E --> G
D --> B
K -. 构建 .-> A
```

**图示来源**
- [RemoteFileService.java:1-30](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteFileService.java#L1-L30)
- [RemoteFileFallbackFactory.java:1-36](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/factory/RemoteFileFallbackFactory.java#L1-L36)
- [SysFile.java:1-54](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysFile.java#L1-L54)
- [ServiceNameConstants.java:1-36](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/ServiceNameConstants.java#L1-L36)
- [FileUtils.java:1-262](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/file/FileUtils.java#L1-L262)
- [FileTypeUtils.java:1-95](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/file/FileTypeUtils.java#L1-L95)
- [MimeTypeUtils.java:1-62](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/file/MimeTypeUtils.java#L1-L62)
- [FileException.java:1-20](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/file/FileException.java#L1-L20)
- [FileNameLengthLimitExceededException.java:1-17](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/file/FileNameLengthLimitExceededException.java#L1-L17)
- [FileSizeLimitExceededException.java:1-17](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/file/FileSizeLimitExceededException.java#L1-L17)
- [dockerfile:1-16](file://docker/staitech/modules/file/dockerfile#L1-L16)
- [spring.factories:1-7](file://staitech-api/staitech-api-system/src/main/resources/META-INF/spring.factories#L1-L7)

**章节来源**
- [RemoteFileService.java:1-30](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteFileService.java#L1-L30)
- [ServiceNameConstants.java:1-36](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/ServiceNameConstants.java#L1-L36)
- [spring.factories:1-7](file://staitech-api/staitech-api-system/src/main/resources/META-INF/spring.factories#L1-L7)

## 核心组件
- 远程文件服务接口：定义上传接口，使用multipart/form-data传输，返回统一结果包装与文件元数据。
- 文件元数据模型：包含文件名称与访问URL。
- 降级工厂：当文件服务不可用时，返回统一错误提示。
- 工具类集合：文件读取、删除、下载头设置、文件名合法性校验、文件类型识别、媒体类型白名单。
- 异常体系：文件通用异常及长度/大小限制异常。

**章节来源**
- [RemoteFileService.java:18-29](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteFileService.java#L18-L29)
- [SysFile.java:12-52](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysFile.java#L12-L52)
- [RemoteFileFallbackFactory.java:17-35](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/factory/RemoteFileFallbackFactory.java#L17-L35)
- [FileUtils.java:21-262](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/file/FileUtils.java#L21-L262)
- [FileTypeUtils.java:14-95](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/file/FileTypeUtils.java#L14-L95)
- [MimeTypeUtils.java:8-62](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/file/MimeTypeUtils.java#L8-L62)
- [FileException.java:10-19](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/file/FileException.java#L10-L19)
- [FileNameLengthLimitExceededException.java:8-16](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/file/FileNameLengthLimitExceededException.java#L8-L16)
- [FileSizeLimitExceededException.java:8-16](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/file/FileSizeLimitExceededException.java#L8-L16)

## 架构总览
文件服务API通过OpenFeign远程调用“文件服务”模块。调用链路如下：
- 客户端或上层控制器发起上传请求。
- OpenFeign客户端根据服务ID解析目标服务，并向其发送multipart请求。
- “文件服务”模块完成文件落地与元数据生成后，返回统一结果包装与文件信息。
- 若远端不可用，触发降级工厂返回统一错误。

```mermaid
sequenceDiagram
participant Client as "调用方"
participant API as "RemoteFileService(声明式客户端)"
participant Nacos as "注册中心"
participant FileSvc as "文件服务(staitech-file)"
Client->>API : "POST /upload (multipart)"
API->>Nacos : "解析服务ID并发现实例"
API->>FileSvc : "转发上传请求"
FileSvc-->>API : "返回统一结果(含文件名/URL)"
API-->>Client : "返回统一结果"
Note over API,Nacos : "若失败，触发降级工厂返回错误"
```

**图示来源**
- [RemoteFileService.java:18-29](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteFileService.java#L18-L29)
- [ServiceNameConstants.java:20-24](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/ServiceNameConstants.java#L20-L24)
- [RemoteFileFallbackFactory.java:22-34](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/factory/RemoteFileFallbackFactory.java#L22-L34)

## 详细组件分析

### 组件一：远程文件服务接口（RemoteFileService）
- 接口职责：声明上传接口，接收MultipartFile，返回统一结果包装与文件元数据。
- 关键点：
  - 使用multipart/form-data消费。
  - 通过服务ID常量定位目标服务。
  - 采用降级工厂保障可用性。

```mermaid
classDiagram
class RemoteFileService {
+upload(file) R~SysFile~
}
class SysFile {
+String name
+String url
}
RemoteFileService --> SysFile : "返回"
```

**图示来源**
- [RemoteFileService.java:18-29](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteFileService.java#L18-L29)
- [SysFile.java:12-52](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysFile.java#L12-L52)

**章节来源**
- [RemoteFileService.java:18-29](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteFileService.java#L18-L29)
- [ServiceNameConstants.java:20-24](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/ServiceNameConstants.java#L20-L24)

### 组件二：文件元数据模型（SysFile）
- 字段说明：name（文件名称）、url（访问URL）。
- 用途：作为上传成功后的返回载体，供上层业务使用。

**章节来源**
- [SysFile.java:12-52](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysFile.java#L12-L52)

### 组件三：降级工厂（RemoteFileFallbackFactory）
- 功能：当远端文件服务不可用时，统一返回错误提示，避免调用方直接暴露异常。
- 实现要点：记录日志、构造失败结果。

**章节来源**
- [RemoteFileFallbackFactory.java:17-35](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/factory/RemoteFileFallbackFactory.java#L17-L35)

### 组件四：文件工具集（FileUtils、FileTypeUtils、MimeTypeUtils）
- FileUtils：文件读取、删除、下载头设置、文件名提取、下载合法性校验、百分号编码等。
- FileTypeUtils：从文件名或MultipartFile中提取扩展名，识别文件类型。
- MimeTypeUtils：定义图片、视频、压缩包等扩展名白名单，支持默认允许下载列表。

```mermaid
flowchart TD
Start(["开始"]) --> CheckName["校验文件名合法性"]
CheckName --> NameOK{"合法?"}
NameOK -- 否 --> ErrName["抛出文件名长度限制异常"]
NameOK -- 是 --> CheckType["检查扩展名是否在白名单"]
CheckType --> TypeOK{"在白名单?"}
TypeOK -- 否 --> ErrType["抛出文件类型异常"]
TypeOK -- 是 --> Download["设置下载头并输出文件流"]
Download --> End(["结束"])
ErrName --> End
ErrType --> End
```

**图示来源**
- [FileUtils.java:112-139](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/file/FileUtils.java#L112-L139)
- [FileTypeUtils.java:41-65](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/file/FileTypeUtils.java#L41-L65)
- [MimeTypeUtils.java:29-41](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/file/MimeTypeUtils.java#L29-L41)

**章节来源**
- [FileUtils.java:21-262](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/file/FileUtils.java#L21-L262)
- [FileTypeUtils.java:14-95](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/file/FileTypeUtils.java#L14-L95)
- [MimeTypeUtils.java:8-62](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/file/MimeTypeUtils.java#L8-L62)

### 组件五：异常体系（FileException及相关）
- FileException：文件异常基类。
- FileNameLengthLimitExceededException：文件名超长限制异常。
- FileSizeLimitExceededException：文件大小超限异常。
- 用途：在上传前或上传过程中进行约束校验，抛出对应异常以便统一处理。

**章节来源**
- [FileException.java:10-19](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/file/FileException.java#L10-L19)
- [FileNameLengthLimitExceededException.java:8-16](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/file/FileNameLengthLimitExceededException.java#L8-L16)
- [FileSizeLimitExceededException.java:8-16](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/file/FileSizeLimitExceededException.java#L8-L16)

## 依赖关系分析
- RemoteFileService依赖服务ID常量（FILE_SERVICE），用于定位“文件服务”模块。
- 降级工厂通过spring.factories自动装配，确保在远程调用失败时生效。
- 文件工具类之间存在组合关系：下载校验依赖文件类型识别与媒体类型白名单。

```mermaid
graph LR
A["RemoteFileService.java"] --> B["ServiceNameConstants.java"]
C["RemoteFileFallbackFactory.java"] --> A
D["spring.factories"] --> C
E["FileUtils.java"] --> F["FileTypeUtils.java"]
E --> G["MimeTypeUtils.java"]
```

**图示来源**
- [RemoteFileService.java:18-29](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteFileService.java#L18-L29)
- [ServiceNameConstants.java:20-24](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/constant/ServiceNameConstants.java#L20-L24)
- [RemoteFileFallbackFactory.java:17-35](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/factory/RemoteFileFallbackFactory.java#L17-L35)
- [spring.factories:1-7](file://staitech-api/staitech-api-system/src/main/resources/META-INF/spring.factories#L1-L7)
- [FileUtils.java:21-262](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/file/FileUtils.java#L21-L262)
- [FileTypeUtils.java:14-95](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/file/FileTypeUtils.java#L14-L95)
- [MimeTypeUtils.java:8-62](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/file/MimeTypeUtils.java#L8-L62)

**章节来源**
- [spring.factories:1-7](file://staitech-api/staitech-api-system/src/main/resources/META-INF/spring.factories#L1-L7)

## 性能考虑
- 上传体积限制：通过文件大小限制异常进行约束，避免过大文件导致资源压力。
- 文件名长度限制：防止过长文件名引发系统兼容性问题。
- 下载头设置：统一编码策略减少浏览器兼容性问题带来的额外重试。
- IO读写：工具类提供缓冲读取，降低内存占用与GC压力。
- 降级策略：在远端不可用时快速失败并返回统一错误，避免长时间阻塞。

[本节为通用指导，无需具体文件来源]

## 故障排查指南
- 远程调用失败：检查服务ID是否正确、注册中心是否可用、目标服务是否在线；查看降级工厂日志。
- 文件名非法：确认文件名符合正则规则，避免包含非法字符。
- 扩展名不在白名单：确认扩展名是否在默认允许下载列表中。
- 文件大小超限：调整上传阈值或拆分上传。
- 下载失败：检查下载头设置与浏览器兼容性。

**章节来源**
- [RemoteFileFallbackFactory.java:20-34](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/factory/RemoteFileFallbackFactory.java#L20-L34)
- [FileUtils.java:112-139](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/file/FileUtils.java#L112-L139)
- [MimeTypeUtils.java:29-41](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/file/MimeTypeUtils.java#L29-L41)
- [FileNameLengthLimitExceededException.java:8-16](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/file/FileNameLengthLimitExceededException.java#L8-L16)
- [FileSizeLimitExceededException.java:8-16](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/exception/file/FileSizeLimitExceededException.java#L8-L16)

## 结论
本文件服务API通过声明式客户端与统一异常/工具体系，提供了简洁可靠的文件上传能力。当前实现聚焦于上传流程与基础安全校验；如需扩展下载、删除、断点续传等功能，可在现有基础上增加相应接口与实现，并复用工具类与异常体系。

[本节为总结性内容，无需具体文件来源]

## 附录

### 接口契约与调用示例

- 上传接口
  - 方法：POST
  - 路径：/upload
  - 内容类型：multipart/form-data
  - 参数：file（必填，MultipartFile）
  - 返回：统一结果包装（包含文件名称与URL）

- 示例（概念性描述）
  - 单文件上传：使用multipart/form-data提交文件字段，接收包含文件名与URL的结果。
  - 大文件上传：建议拆分为多个小块并行上传，结合业务侧的合并逻辑。
  - 断点续传：建议由“文件服务”模块实现分片上传与合并，客户端按模块约定进行分片管理与重试。

**章节来源**
- [RemoteFileService.java:27-28](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/RemoteFileService.java#L27-L28)
- [SysFile.java:12-52](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/domain/SysFile.java#L12-L52)

### MinIO集成与配置说明
- 当前仓库未包含MinIO客户端或配置代码片段。
- 建议在“文件服务”模块中引入MinIO SDK，实现以下能力：
  - 初始化MinIO客户端（endpoint、accessKey、secretKey、bucket）。
  - 提供上传、下载、删除、列举等操作。
  - 将返回的URL与文件名封装为SysFile对象。
- 在API模块保持现有声明式客户端不变，仅替换实现。

[本节为概念性说明，未直接映射到具体源码，故不附加图示来源]

### 安全策略
- 文件名合法性：使用正则限制文件名字符集。
- 扩展名白名单：仅允许白名单内扩展名下载与处理。
- 下载头设置：统一编码策略，避免文件名乱码与XSS风险。
- 异常隔离：通过异常体系与降级工厂，避免敏感信息泄露。

**章节来源**
- [FileUtils.java:29-139](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/file/FileUtils.java#L29-L139)
- [MimeTypeUtils.java:29-41](file://staitech-common/staitech-common-core/src/main/java/cn/staitech/common/core/utils/file/MimeTypeUtils.java#L29-L41)
- [RemoteFileFallbackFactory.java:20-34](file://staitech-api/staitech-api-system/src/main/java/cn/staitech/system/api/factory/RemoteFileFallbackFactory.java#L20-L34)

### 部署与运行
- 使用Docker镜像构建文件服务模块，挂载/home/staitech目录，启动命令为java -jar执行打包好的jar文件。

**章节来源**
- [dockerfile:1-16](file://docker/staitech/modules/file/dockerfile#L1-L16)