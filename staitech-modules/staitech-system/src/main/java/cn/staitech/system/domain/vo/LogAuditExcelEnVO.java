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
public class LogAuditExcelEnVO implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 日志编号
     */
    @ExcelProperty("#")
    private String index;
    /**
     * 日志类型
     */
    @ExcelProperty("Log Type")
    private String logTypeName;
    /**
     * 所属项目
     */
    @ExcelProperty("Belong to")
    private String projectName;
    /**
     * 模块名称
     */
    @ExcelProperty("Module")
    private String moduleName;
    /**
     * 页面名称
     */
    @ExcelProperty("Page")
    private String pageName;
    /**
     * 操作类型
     */
    @ExcelProperty("Operation")
    private String operationTypeName;
    /**
     * 操作对象
     */
    @ExcelProperty("Object")
    private String operationObject;
    /**
     * 字段名称
     */
    @ExcelProperty("Field")
    private String fieldName;
    /**
     * 改变前数据
     */
    @ExcelProperty("Former")
    private String before;
    /**
     * 改变后数据
     */
    @ExcelProperty("Current")
    private String after;
    /**
     * 原因
     */
    @ExcelProperty("Reason")
    private String reason;
    /**
     * 创建者名称
     */
    @ExcelProperty("Operator")
    private String createByName;
    /**
     * IP
     */
    @ExcelProperty("IP")
    private String ip;
    /**
     * 创建时间
     */
    @ExcelProperty("Operation Time")
    @DateTimeFormat("yyyy-MM-dd HH:mm:ss")
    private Date createTime;
}
