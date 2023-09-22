package cn.staitech.system.domain.user.in;

import cn.staitech.common.core.annotation.Excel;
import cn.staitech.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class UserAddIn extends BaseEntity {


    /**
     * 角色ID
     */
    @ApiModelProperty(value = "角色id")
    private Long roleId;
    /**
     * 机构ID
     */
    @ApiModelProperty(value = "机构id")
    private Long organizationId;

    /**
     * 用户账号
     */
    @ApiModelProperty(value = "用户名称")
    @Excel(name = "用户名称")
    @NotNull(message = "用户名称不能为空")
    @Length(max = 10,message = "请校验入参长度！")
    private String userName;

    /**
     * 用户昵称
     */
    @ApiModelProperty(value = "姓名")
    @Excel(name = "姓名")
    @NotNull(message = "用户姓名不能为空")
    @Length(max = 6,message = "请校验入参长度！")
    private String nickName;

    /**
     * 用户账号
     */
    @ApiModelProperty(value = "部门名称")
    @NotNull(message = "部门名称不能为空！")
    @Length(max=15,message = "部门名称不能超过15个字！")
    private String dept;

    /**
     * 用户邮箱
     */
    @ApiModelProperty(value = "用户邮箱")
    @Excel(name = "用户邮箱")
    @Email(message = "请输入正常邮箱格式！")
    private String email;

    /**
     * 手机号码
     */
    @ApiModelProperty(value = "手机号码")
    @Excel(name = "手机号码")
    @NotNull(message = "手机号码不能为空")
    @Length(min = 11,max = 11,message = "请输入正常手机号！")
    private String phonenumber;

    /**
     * 用户性别
     */
    @ApiModelProperty(value = "用户性别", notes = "0=男,1=女")
    @Excel(name = "用户性别", readConverterExp = "0=男,1=女,2=未知")
    @NotNull(message = "用户性别不能为空")
    private String sex;

    /**
     * 密码
     */
    @ApiModelProperty(value = "密码")
    private String password;

    @NotBlank(message = "角色组不能为空！")
    @ApiModelProperty(value = "角色组")
    private Long[] roleIds;


}
