package cn.staitech.system.domain.user.in;

import cn.staitech.sft.logaudit.annotation.IgnoreLogField;
import cn.staitech.sft.logaudit.req.LogAuditBaseReq;
import cn.staitech.system.domain.vo.organization.OrganizationSelectResVo;
import lombok.Data;

@Data
public class DeleteOrganizationReq extends LogAuditBaseReq<OrganizationSelectResVo> {

    @IgnoreLogField
    private Long organizationId;
}
