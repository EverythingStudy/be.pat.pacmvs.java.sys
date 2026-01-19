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

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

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
    @NotBlank(message = "权限标识不能为空")
    @Size(min = 0, max = 100, message = "权限标识长度不能超过100个字符")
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
    @Size(min = 0, max = 50, message = "角色描述长度过长")
    private String remark;
}
