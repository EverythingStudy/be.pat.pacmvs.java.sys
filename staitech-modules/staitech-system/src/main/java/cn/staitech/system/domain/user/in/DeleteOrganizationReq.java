package cn.staitech.system.domain.user.in;

import cn.staitech.sft.logaudit.annotation.IgnoreLogField;
import cn.staitech.sft.logaudit.annotation.LogFieldEnumConvert;
import cn.staitech.sft.logaudit.req.LogAuditBaseReq;
import cn.staitech.system.domain.vo.organization.OrganizationSelectResVo;
import cn.staitech.system.enums.OrganizationStatusEnum;
import cn.staitech.system.utils.LogFieldConvertConstants;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class DeleteOrganizationReq extends LogAuditBaseReq<OrganizationSelectResVo> {

    @IgnoreLogField
    private Long organizationId;


    @ApiModelProperty(value = "机构名称")
    private String organizationName;

    @ApiModelProperty(value = "机构编号")
    private String organizationCode;
    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String createTime;

    @ApiModelProperty(value = "授权时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String authorizationTime;

    @ApiModelProperty(value = "到期时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String expirationTime;
    @ApiModelProperty(value = "授权用户人数")
    private Long authorizationMemberLimit;

    @ApiModelProperty(value = "当前用户数")
    private Long authorizationMemberUsed;


    @ApiModelProperty(value = "帐号状态(0正常开启 1禁用)")
    @LogFieldEnumConvert(enumClass = OrganizationStatusEnum.class, valueField = LogFieldConvertConstants.VALUE, convertField = LogFieldConvertConstants.LABEL)
    private Long status;

}
