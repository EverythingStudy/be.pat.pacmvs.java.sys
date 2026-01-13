package cn.staitech.system.domain.vo;

import cn.staitech.sft.logaudit.pojo.ChangeData;
import cn.staitech.sft.logaudit.req.OperationObjectReq;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 日志管理分页查询列表返回类
 *
 * @author yxy
 * @since 2024-08-13
 */
@Data
public class LogAuditPageQueryResp implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 日志稽查表ID
     */
    @Schema(description = "日志稽查表ID")
    private Long logAuditId;
    /**
     * 日志类型ID：1-系统；2-项目
     */
    @Schema(description = "日志类型ID：1-系统；2-项目")
    private Integer logType;
    /**
     * 日志类型-中文
     */
    @Schema(description = "日志类型-中文")
    private String logTypeName;
    /**
     * 日志类型-英文
     */
    @Schema(description = "日志类型-英文")
    private String logTypeNameEn;
    /**
     * 所属项目ID
     */
    @Schema(description = "所属项目ID")
    private Long projectId;
    /**
     * 所属项目专题编号
     */
    @Schema(description = "所属项目专题编号")
    private String projectName;
    /**
     * 模块ID
     */
    @Schema(description = "模块ID")
    private Long moduleId;
    /**
     * 模块名称-中文
     */
    @Schema(description = "模块名称-中文")
    private String moduleName;
    /**
     * 模块名称-英文
     */
    @Schema(description = "模块名称-英文")
    private String moduleNameEn;
    /**
     * 页面ID
     */
    @Schema(description = "页面ID")
    private Long pageId;
    /**
     * 页面名称-中文
     */
    @Schema(description = "页面名称-中文")
    private String pageName;
    /**
     * 页面名称-英文
     */
    @Schema(description = "页面名称-英文")
    private String pageNameEn;
    /**
     * 操作类型ID：操作类型ID：1-登录；2-登出；3-新增用户；4-修改用户；5-删除用户；6-修改用户状态；7-新增角色；8-修改角色；9-删除角色；10-修改角色状态；11-新增机构；12-修改机构；13-删除机构；14-修改机构状态；15-新增图像；16-修改图像信息；17-删除图像；18-创建项目；19-删除项目；20-切换项目状态；21-修改项目信息；22-访问；23-阅片；24-新增标注；25-修改标注；26-删除标注；27-新增测量；28-删除测量；29-下载；30-截图
     */
    @Schema(description = "操作类型ID")
    private Integer operationTypeId;
    /**
     * 操作类型-中文
     */
    @Schema(description = "操作类型-中文")
    private String operationTypeName;
    /**
     * 操作类型-英文
     */
    @Schema(description = "操作类型-英文")
    private String operationTypeNameEn;
    /**
     * 操作对象信息
     */
    @Schema(description = "操作对象信息")
    private List<OperationObjectReq> operationObjects;
    /**
     * 数据改变信息
     */
    @Schema(description = "数据改变信息")
    private ChangeData changeData;
    /**
     * 原因
     */
    @Schema(description = "原因")
    private String reason;
    /**
     * 创建者
     */
    @Schema(description = "创建者")
    private Long createBy;
    /**
     * 创建者名称
     */
    @Schema(description = "创建者名称")
    private String createByName;
    /**
     * 创建者名称-英文
     */
    @Schema(description = "创建者名称-英文")
    private String createByNameEn;
    /**
     * IP
     */
    @Schema(description = "IP")
    private String ip;
    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private Date createTime;
}
