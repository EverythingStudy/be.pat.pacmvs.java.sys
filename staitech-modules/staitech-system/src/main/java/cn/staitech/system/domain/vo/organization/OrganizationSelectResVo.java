package cn.staitech.system.domain.vo.organization;

import cn.staitech.sft.logaudit.annotation.IgnoreLogField;
import cn.staitech.sft.logaudit.annotation.LogFieldEnumConvert;
import cn.staitech.system.enums.OrganizationStatusEnum;
import cn.staitech.system.utils.LogFieldConvertConstants;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author gjt.
 * @data 2023/5/23 17:18
 */
@Data
public class OrganizationSelectResVo {

    @ApiModelProperty(value = "机构id")
    @IgnoreLogField
    private Long organizationId;

    @ApiModelProperty(value = "机构编号")
    private String organizationCode;
    @IgnoreLogField
    private Integer organizationNumber;

    @ApiModelProperty(value = "机构名称")
    private String organizationName;

    @ApiModelProperty(value = "联系人")
    @IgnoreLogField
    private String contactName;

    @ApiModelProperty(value = "联系方式")
    @IgnoreLogField
    private String phoneNumber;

    @ApiModelProperty(value = "帐号状态(0正常开启 1禁用)")
    @LogFieldEnumConvert(enumClass = OrganizationStatusEnum.class, valueField = LogFieldConvertConstants.VALUE, convertField = LogFieldConvertConstants.LABEL)
    private Long status;

    @ApiModelProperty(value = "删除标志(0代表存在 2代表删除)")
    @IgnoreLogField
    private Long delFlag;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String createTime;

    @ApiModelProperty(value = "授权用户人数")
    private Long authorizationMemberLimit;

    @ApiModelProperty(value = "当前用户数")
    private Long authorizationMemberUsed;

    @ApiModelProperty(value = "授权图像数量")
    @IgnoreLogField
    private Long authorizationImageLimit;

    @ApiModelProperty(value = "当前图像使用数量")
    @IgnoreLogField
    private Long authorizationImageUsed;

    @ApiModelProperty(value = "授权时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String authorizationTime;

    @ApiModelProperty(value = "到期时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String expirationTime;

    @ApiModelProperty(hidden = true)
    @IgnoreLogField
    private String statusName;

    /**
     * 返回数据加密信息：接口上有注解@EncryptResponse才会进行加密处理
     */
    @ApiModelProperty("返回数据加密信息")
    private String encrypt;

}
