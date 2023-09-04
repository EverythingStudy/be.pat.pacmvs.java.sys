package cn.staitech.system.domain.user.in;

import cn.staitech.common.core.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@Data
public class UserUpdateIn {
    /** 用户账号 */
    @ApiModelProperty(value = "用户id")
    @NotNull(message = "用户id不能为空")
    private Long userId;

    @ApiModelProperty(value = "姓名")
    @NotNull(message = "姓名不能为空")
    private String nickName;

    @ApiModelProperty(value = "用户性别",notes = "0=男,1=女")
    private String sex;

    @ApiModelProperty(value = "手机号码")
    @Size(min = 0, max = 11, message = "手机号码长度不能超过11个字符")
    private String phonenumber;

    @ApiModelProperty(value = "机构id")
    @NotNull(message = "机构id不能为空")
    private Long organizationId;

    @ApiModelProperty(value = "部门名称")
    //@Pattern(regexp = "^((?!=|\\+|-|@|>|<|%).)((?!>|<|%).)", message = "部门不能含有特殊字符")
    @Size(min = 0, max = 15, message = "所属部门不能超过15个字符")
    private String dept;

    @ApiModelProperty(value = "用户邮箱")
    @Excel(name = "用户邮箱")
    private String email;

    @ApiModelProperty(value = "系统角色id")
    @NotNull(message = "系统角色id不能为空")
    private Long roleId;
}
