package cn.staitech.system.domain;

import cn.staitech.sft.logaudit.req.LogAuditBaseReq;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * 日志管理下载请求类
 *
 * @author yxy
 * @since 2026-01-07
 */
@Data
public class LogAuditPageDownloadReq extends LogAuditBaseReq<Object> {
    private static final long serialVersionUID = 1L;
    /**
     * 当前页码
     */
    @ApiModelProperty("当前页码")
    private Integer pageNum;

    /**
     * 每页数量
     */
    @ApiModelProperty("每页数量")
    private Integer pageSize;
    /**
     * 日志类型：1-系统；2-项目
     */
    @Schema(description = "日志类型：1-系统；2-项目")
    private Integer logType;
    /**
     * 所属项目ID
     */
    @Schema(description = "所属项目ID")
    private Long projectId;
    /**
     * 模块ID
     */
    @Schema(description = "模块ID")
    private List<Long> moduleIds;
    /**
     * 页面ID
     */
    @Schema(description = "页面ID")
    private List<Long> pageIds;
    /**
     * 操作类型ID
     */
    @Schema(description = "操作类型ID")
    private List<Integer> operationTypeIds;
    /**
     * 操作对象
     */
    @Schema(description = "操作对象")
    private String operationObject;
    /**
     * 操作人
     */
    @Schema(description = "操作人")
    private List<Long> createBys;
    /**
     * IP
     */
    @Schema(description = "IP")
    private String ip;
    /**
     * 操作时间
     */
    @Schema(description = "操作时间")
    private Map<String, String> createTimeParams;
    /**
     * 机构ID
     */
    private Long organizationId;
}
