package cn.staitech.system.domain.user.out;

import cn.staitech.common.core.annotation.Excel;
import cn.staitech.sft.logaudit.annotation.IgnoreLogField;
import cn.staitech.sft.logaudit.annotation.LogFieldEnumConvert;
import cn.staitech.system.api.domain.SysRole;
import cn.staitech.system.api.domain.SysUser;
import cn.staitech.system.enums.AccountStatusEnum;
import cn.staitech.system.enums.GenderEnum;
import cn.staitech.system.utils.LogFieldConvertConstants;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.util.List;

@Data
public class UserQeuryOut {
    @ApiModelProperty("角色列表数据")
    @IgnoreLogField
    private List<SysRole> roles;
    @ApiModelProperty("用户数据")
    @IgnoreLogField
    private SysUser userInfo;
    @ApiModelProperty("角色")
    @IgnoreLogField
    private List<Long> roleIds;

    /** 帐号状态（0正常 1停用） */
    @ApiModelProperty(value = "帐号状态（0正常 1停用）")
    @Excel(name = "帐号状态", readConverterExp = "0=正常,1=停用")
    @LogFieldEnumConvert(enumClass = AccountStatusEnum.class, valueField = LogFieldConvertConstants.CODE, convertField = LogFieldConvertConstants.INFO)
    private String status;

    /**
     * 用户账号
     */
    @ApiModelProperty(value = "用户id")
    private Long userId;

    @ApiModelProperty(value = "姓名")
    private String nickName;


    @LogFieldEnumConvert(enumClass = GenderEnum.class, valueField = LogFieldConvertConstants.CODE, convertField = LogFieldConvertConstants.INFO)
    private String sex;

    @ApiModelProperty(value = "手机号码")
    private String phonenumber;

    @ApiModelProperty(value = "机构id")
    @IgnoreLogField
    private Long organizationId;

    private String organizationName;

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
