package cn.staitech.system.domain.vo;

import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 日志excel
 *
 * @author yxy
 * @since 2024-08-13
 */
@Data
public class LogAuditExcelVO implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 日志编号
     */
    @ExcelProperty("日志编号")
    private String index;
    /**
     * 日志类型
     */
    @ExcelProperty("日志类型")
    private String logTypeName;
    /**
     * 所属项目
     */
    @ExcelProperty("所属项目")
    private String projectName;
    /**
     * 模块名称
     */
    @ExcelProperty("模块")
    private String moduleName;
    /**
     * 页面名称
     */
    @ExcelProperty("页面")
    private String pageName;
    /**
     * 操作类型
     */
    @ExcelProperty("操作类型")
    private String operationTypeName;
    /**
     * 操作对象
     */
    @ExcelProperty("操作对象")
    private String operationObject;
    /**
     * 字段名称
     */
    @ExcelProperty("字段")
    private String fieldName;
    /**
     * 改变前数据
     */
    @ExcelProperty("操作前")
    private String before;
    /**
     * 改变后数据
     */
    @ExcelProperty("操作后")
    private String after;
    /**
     * 原因
     */
    @ExcelProperty("修改原因")
    private String reason;
    /**
     * 创建者名称
     */
    @ExcelProperty("操作人")
    private String createByName;
    /**
     * IP
     */
    @ExcelProperty("IP")
    private String ip;
    /**
     * 创建时间
     */
    @ExcelProperty("操作时间")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private Date createTime;
}
