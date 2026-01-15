package cn.staitech.system.domain.user.out;

import cn.staitech.common.core.annotation.Excel;
import cn.staitech.sft.logaudit.annotation.IgnoreLogField;
import cn.staitech.system.api.domain.SysRole;
import cn.staitech.system.api.domain.SysUser;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.util.List;

@Data
public class UserQeuryOut {
    @ApiModelProperty("角色列表数据")
    private List<SysRole> roles;
    @ApiModelProperty("用户数据")
    private SysUser userInfo;
    @ApiModelProperty("角色")
    private List<Long> roleIds;

    /** 帐号状态（0正常 1停用） */
    @ApiModelProperty(value = "帐号状态（0正常 1停用）")
    @Excel(name = "帐号状态", readConverterExp = "0=正常,1=停用")
    private String status;

    /**
     * 用户账号
     */
    @ApiModelProperty(value = "用户id")
    private Long userId;

    @ApiModelProperty(value = "姓名")
    private String nickName;

    @ApiModelProperty(value = "用户性别", notes = "0=男,1=女")
    private String sex;

    @ApiModelProperty(value = "手机号码")
    private String phonenumber;

    @ApiModelProperty(value = "机构id")
    private Long organizationId;

    @ApiModelProperty(value = "部门名称")
    private String dept;

    @ApiModelProperty(value = "用户邮箱")
    private String email;

    @ApiModelProperty(value = "系统角色id")
    @IgnoreLogField
    private Long roleId;

    /** 密码 */
    @ApiModelProperty(value = "密码")
    private String password;

}
