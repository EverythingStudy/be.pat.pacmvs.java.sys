package cn.staitech.system.domain.vo.organization;

import cn.staitech.sft.logaudit.annotation.LogFieldEnumConvert;
import cn.staitech.sft.logaudit.req.LogAuditBaseReq;
import cn.staitech.system.enums.OrganizationStatusEnum;
import cn.staitech.system.utils.LogFieldConvertConstants;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * @author gjt.
 */
@Data
public class OrganizationInsertVo extends LogAuditBaseReq {

    @NotNull(message = "{OrganizationInsertVo.organizationName.notNull}")
    @Pattern(regexp = "^[\\u4e00-\\u9fa5a-zA-Z\\d]{1,20}$",message = "{OrganizationInsertVo.organizationName.pattern}")
    @ApiModelProperty(value = "机构名称", required = true)
    @Size(max = 500,message = "organizationName overlength")
    private String organizationName;


    @NotNull(message = "{OrganizationInsertVo.authorizationMemberLimit.notNull}")
    @ApiModelProperty(value = "授权用户人数")
    private Long authorizationMemberLimit;


    @NotNull(message = "{OrganizationInsertVo.authorizationTime.notNull}")
    @ApiModelProperty(value = "授权时间", required = true)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String authorizationTime;

    @NotNull(message = "OrganizationInsertVo.expirationTime.notNull")
    @ApiModelProperty(value = "到期时间", required = true)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String expirationTime;


    @ApiModelProperty("帐号状态(0正常开启 1禁用)")
    @LogFieldEnumConvert(enumClass = OrganizationStatusEnum.class, valueField = LogFieldConvertConstants.VALUE, convertField = LogFieldConvertConstants.LABEL)
    private Long statusNameLog;

    @ApiModelProperty("当前用户数")
    private Integer authorizationMemberUsedLog;

    @ApiModelProperty("创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String createTimeLog;

    @ApiModelProperty(value = "机构编号")
    private String organizationCode;

}
