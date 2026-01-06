package cn.staitech.system.domain.user.in;

import cn.staitech.sft.logaudit.req.LogAuditBaseReq;
import lombok.Data;

@Data
public class DeleteOrganizationReq extends LogAuditBaseReq {

    private Long organizationId;
}
