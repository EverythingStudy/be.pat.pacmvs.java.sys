package cn.staitech.system.domain.user.in;

import cn.staitech.sft.logaudit.annotation.IgnoreLogField;
import cn.staitech.sft.logaudit.annotation.LogFieldDBConvert;
import cn.staitech.sft.logaudit.req.LogAuditBaseReq;
import cn.staitech.system.api.domain.SysRole;
import cn.staitech.system.domain.vo.RoleInfoOut;
import cn.staitech.system.mapper.SysRoleMapper;
import cn.staitech.system.utils.LogFieldConvertConstants;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;


@Data
public class DelRoleReq extends LogAuditBaseReq<RoleInfoOut> {

    @IgnoreLogField
    @LogFieldDBConvert(mapper = SysRoleMapper.class, convertField = LogFieldConvertConstants.ROLE_NAME)
    private Long roleId;

    /**
     * 角色编号
     */
    @ApiModelProperty(value = "角色编号")
    private String roleSort;

    /**
     * 权限标识
     */
    @ApiModelProperty(value = "权限标识(必填，只允许输入字母和数字)", required = true)
    private String roleKey;
    /**
     * 角色级别
     */
    @ApiModelProperty(value = "角色级别")
    private Integer roleLevel;

    /**
     * 角色描述
     */
    @ApiModelProperty(value = "角色描述")
    private String remark;
}
