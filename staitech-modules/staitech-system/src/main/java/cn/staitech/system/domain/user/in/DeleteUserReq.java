package cn.staitech.system.domain.user.in;

import cn.staitech.sft.logaudit.annotation.LogFieldDBConvert;
import cn.staitech.sft.logaudit.req.LogAuditBaseReq;
import cn.staitech.system.mapper.SysUserMapper;
import cn.staitech.system.utils.LogFieldConvertConstants;
import lombok.Data;

@Data
public class DeleteUserReq extends LogAuditBaseReq {
    @LogFieldDBConvert(mapper = SysUserMapper.class, convertField = LogFieldConvertConstants.USER_NAME)
    private Long[] userIds;
}
