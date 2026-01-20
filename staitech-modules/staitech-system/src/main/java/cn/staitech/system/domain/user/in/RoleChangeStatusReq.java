package cn.staitech.system.domain.user.in;

import cn.staitech.common.core.annotation.Excel;
import cn.staitech.common.core.enums.RoleStatus;
import cn.staitech.sft.logaudit.annotation.IgnoreLogField;
import cn.staitech.sft.logaudit.annotation.LogFieldDBConvert;
import cn.staitech.sft.logaudit.annotation.LogFieldEnumConvert;
import cn.staitech.sft.logaudit.req.LogAuditBaseReq;
import cn.staitech.system.domain.vo.RoleInfoOut;
import cn.staitech.system.enums.OrganizationStatusEnum;
import cn.staitech.system.mapper.SysRoleMapper;
import cn.staitech.system.utils.LogFieldConvertConstants;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class RoleChangeStatusReq extends LogAuditBaseReq<RoleInfoOut> {

    @IgnoreLogField
    @LogFieldDBConvert(mapper = SysRoleMapper.class, convertField = LogFieldConvertConstants.ROLE_NAME)
    private Long roleId;

    @ApiModelProperty(value = "角色状态（0正常 1停用）")
    @Excel(name = "角色状态", readConverterExp = "0=正常,1=停用")
    @LogFieldEnumConvert(enumClass = RoleStatus.class, valueField = LogFieldConvertConstants.CODE, convertField = LogFieldConvertConstants.INFO)
    private String status;
}
