package cn.staitech.system.domain.user.in;

import cn.staitech.common.core.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

@Data
public class UserUpdateIn {
    /**
     * 用户账号
     */
    @ApiModelProperty(value = "用户id")
    @NotNull(message = "用户id不能为空")
    private Long userId;

    @ApiModelProperty(value = "姓名")
    @NotNull(message = "姓名不能为空")
    @Length(max = 6,message = "请校验入参长度！")
    private String nickName;

    @ApiModelProperty(value = "用户性别", notes = "0=男,1=女")
    private String sex;

    @ApiModelProperty(value = "手机号码")
    @Size(min = 11, max = 11, message = "手机号码长度不能超过11个字符")
    @Length(min = 11,max = 11,message = "手机号码长度不能超过11个字符！")
    private String phonenumber;

    @ApiModelProperty(value = "机构id")
    @NotNull(message = "机构id不能为空")
    private Long organizationId;

    @ApiModelProperty(value = "部门名称")
    @Size(max = 15, message = "所属部门不能超过15个字符")
    @NotNull(message = "部门名称不能为空！")
    @Length(max=15,message = "所属部门不能超过15个字符！")
    private String dept;

    @ApiModelProperty(value = "用户邮箱")
    @Excel(name = "用户邮箱")
    @Email(message = "请输入正常邮箱格式！")
    private String email;

    @ApiModelProperty(value = "系统角色id")
    private Long roleId;

    @NotNull(message = "角色组不能为空！")
    @ApiModelProperty(value = "角色组")
    private Long[] roleIds;
}
