package cn.staitech.system.domain.user.in;

import cn.staitech.sft.logaudit.annotation.LogFieldDBConvert;
import cn.staitech.sft.logaudit.req.LogAuditBaseReq;
import cn.staitech.system.api.domain.SysRole;
import cn.staitech.system.mapper.SysRoleMapper;
import cn.staitech.system.utils.LogFieldConvertConstants;
import lombok.Data;

@Data
public class DelRoleReq extends LogAuditBaseReq<SysRole> {

    @LogFieldDBConvert(mapper = SysRoleMapper.class, convertField = LogFieldConvertConstants.ROLE_NAME)
    private Long roleId;
}
