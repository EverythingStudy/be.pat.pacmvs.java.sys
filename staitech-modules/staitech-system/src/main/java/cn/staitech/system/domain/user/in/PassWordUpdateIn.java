package cn.staitech.system.domain.user.in;

import cn.staitech.sft.logaudit.annotation.IgnoreLogField;
import cn.staitech.sft.logaudit.req.LogAuditBaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class PassWordUpdateIn extends LogAuditBaseReq {
    @ApiModelProperty(value = "旧密码：真实字符串")
    @NotNull(message = "{PassWordUpdateIn.oldPassword.notNull}")
    @IgnoreLogField
    private String oldPassword;
    @ApiModelProperty(value = "新密码：加密后的字符串")
    @NotNull(message = "{PassWordUpdateIn.newPassword.notNull}")
    @IgnoreLogField
    private String newPassword;

}
