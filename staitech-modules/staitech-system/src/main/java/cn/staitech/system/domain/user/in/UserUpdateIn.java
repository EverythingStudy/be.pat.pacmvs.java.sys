package cn.staitech.system.domain.user.in;

import cn.staitech.common.core.annotation.Excel;
import cn.staitech.sft.logaudit.annotation.IgnoreLogField;
import cn.staitech.sft.logaudit.annotation.LogFieldDBConvert;
import cn.staitech.sft.logaudit.req.LogAuditBaseReq;
import cn.staitech.system.domain.user.out.UserQeuryOut;
import cn.staitech.system.mapper.SysOrganizationMapper;
import cn.staitech.system.mapper.SysRoleMapper;
import cn.staitech.system.mapper.SysUserMapper;
import cn.staitech.system.utils.LogFieldConvertConstants;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@Data
public class UserUpdateIn extends LogAuditBaseReq<UserQeuryOut> {
    /**
     * 用户账号
     */
    @ApiModelProperty(value = "用户id")
    @NotNull(message = "{ChangeStatusIn.userId.isnull}")
    @LogFieldDBConvert(mapper = SysUserMapper.class, convertField = LogFieldConvertConstants.USER_NAME)
    @IgnoreLogField
    private Long userId;

    @ApiModelProperty(value = "姓名")
    @NotNull(message = "{UserUpdateIn.nickName.notNull}")
    @Length(max = 500,message = "{UserAddIn.userName.length}")
    @IgnoreLogField
    private String nickName;

    @ApiModelProperty(value = "用户性别", notes = "0=男,1=女")
    @IgnoreLogField
    private String sex;

    @ApiModelProperty(value = "手机号码")
    @Size(min = 0, max = 500, message = "{UserUpdateIn.phonenumber.length}")
    @Length(min = 0,max = 500,message = "{UserUpdateIn.phonenumber.length}")
    @IgnoreLogField
    private String phonenumber;

    @ApiModelProperty(value = "机构id")
    @NotNull(message = "{UserUpdateIn.organizationId.notNull}")
    @LogFieldDBConvert(mapper = SysOrganizationMapper.class, convertField = LogFieldConvertConstants.ORGANIZATION_NAME)
    private Long organizationId;

    @ApiModelProperty(value = "部门名称")
    @Size(max = 500, message = "{UserUpdateIn.dept.length}")
    @NotNull(message = "{UserAddIn.dept.notNull}")
    @Length(max=500,message = "{UserUpdateIn.dept.length}")
    private String dept;

    @ApiModelProperty(value = "用户邮箱")
    @Excel(name = "用户邮箱")
    @Email(message = "{UserAddIn.email.email}")

    @IgnoreLogField
    private String email;

    @ApiModelProperty(value = "系统角色id")
    @IgnoreLogField
    private Long roleId;

    @NotNull(message = "{UserAddIn.roleIds.notNull}")
    @ApiModelProperty(value = "角色组")
    @LogFieldDBConvert(mapper = SysRoleMapper.class, convertField = LogFieldConvertConstants.ROLE_NAME)
    @IgnoreLogField
    private Long[] roleIds;
}
