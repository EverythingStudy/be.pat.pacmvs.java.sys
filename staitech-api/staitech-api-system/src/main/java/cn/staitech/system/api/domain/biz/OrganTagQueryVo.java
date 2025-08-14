package cn.staitech.system.api.domain.biz;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 查询脏器标签
 */
@Data
public class OrganTagQueryVo {
    /**
     * 脏器标签ID
     */
    @ApiModelProperty(value = "脏器标签ID")
    private Long organTagId;
    /**
     * 种属
     */
    @ApiModelProperty(value = "种属")
    private String speciesId;
    /**
     * 脏器名称
     */
    @ApiModelProperty(value = "脏器名称")
    private String organName;
    /**
     * 脏器英文名称
     */
    @ApiModelProperty(value = "脏器名称")
    private String organEn;
    /**
     * 脏器标签编码
     */
    @ApiModelProperty("脏器标签编码")
    private String organTagCode;
    /**
     * 标签简称
     */
    @ApiModelProperty(value = "标签简称")
    private String abbreviation;
    /**
     * 机构id
     */
    @ApiModelProperty(value = "机构id")
    private Long organizationId;
    /**
     * rgb值
     */
    @ApiModelProperty(value = "rgb值")
    private String rgb;
    /**
     * 色值
     */
    @ApiModelProperty(value = "色值")
    private String chromaticValue;
    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    //@JsonFormat(pattern = DatePattern.NORM_DATETIME_PATTERN)
    private Date createTime;
    /**
     * 创建者
     */
    @ApiModelProperty(value = "创建者")
    private Long createBy;
    /**
     * 更新者
     */
    @ApiModelProperty(value = "更新者")
    private Long updateBy;
    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;
    /**
     * 删除标志(0-正常，1-删除)
     */
    @ApiModelProperty(value = "删除标志(0-正常，1-删除)")
    private Boolean delFlag;
    /**
     * 算法是否支持(0-支持，1-不支持)
     */
    @ApiModelProperty(value = "算法是否支持(0-支持，1-不支持)")
    private Integer algorithmSupportStatus;
}
