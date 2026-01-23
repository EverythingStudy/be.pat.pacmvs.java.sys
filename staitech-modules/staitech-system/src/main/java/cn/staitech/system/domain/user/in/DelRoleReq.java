package cn.staitech.system.domain.user.in;

import cn.staitech.sft.logaudit.req.LogAuditBaseReq;
import cn.staitech.system.domain.vo.RoleInfoOut;
import lombok.Data;

@Data
public class DelRoleReq extends LogAuditBaseReq<RoleInfoOut> {
    private Long roleId;
}
