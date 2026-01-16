package cn.staitech.system.domain.user.in;

import cn.staitech.sft.logaudit.req.LogAuditBaseReq;
import lombok.Data;

@Data
public class UpdatePwdReq extends LogAuditBaseReq {
    private String oldPassword;
    private String newPassword;
}
