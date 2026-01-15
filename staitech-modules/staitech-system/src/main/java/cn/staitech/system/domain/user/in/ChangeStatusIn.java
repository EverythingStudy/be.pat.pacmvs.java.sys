package cn.staitech.system.domain.user.in;

import cn.staitech.common.core.enums.RoleLevel;
import cn.staitech.sft.logaudit.annotation.IgnoreLogField;
import cn.staitech.sft.logaudit.annotation.LogFieldDBConvert;
import cn.staitech.sft.logaudit.annotation.LogFieldEnumConvert;
import cn.staitech.sft.logaudit.req.LogAuditBaseReq;
import cn.staitech.system.domain.user.out.UserQeuryOut;
import cn.staitech.system.enums.AccountStatusEnum;
import cn.staitech.system.mapper.SysUserMapper;
import cn.staitech.system.utils.LogFieldConvertConstants;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotNull;

public class ChangeStatusIn extends LogAuditBaseReq<UserQeuryOut> {
    /** 用户ID */
    @ApiModelProperty(value = "用户ID")
    @NotNull(message = "{ChangeStatusIn.userId.isnull}")
    @LogFieldDBConvert(mapper = SysUserMapper.class, convertField = LogFieldConvertConstants.USER_NAME)
    @IgnoreLogField
    private Long userId;

    @ApiModelProperty(value = "帐号状态（0正常 1停用）")
    @NotNull(message = "{ChangeStatusIn.status.isnull}")
    @LogFieldEnumConvert(enumClass = AccountStatusEnum.class, valueField = LogFieldConvertConstants.CODE, convertField = LogFieldConvertConstants.INFO)
    private String status;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
