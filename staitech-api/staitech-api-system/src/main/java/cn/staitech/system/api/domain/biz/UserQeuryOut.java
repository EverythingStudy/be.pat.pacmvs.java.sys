package cn.staitech.system.api.domain.biz;

import cn.staitech.sft.logaudit.annotation.IgnoreLogField;
import cn.staitech.system.api.domain.SysRole;
import cn.staitech.system.api.domain.SysUser;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class UserQeuryOut {

    private List<SysRole> roles;

    private SysUser userInfo;

    private List<Long> roleIds;


    private String status;

    /**
     * 用户账号
     */
    @ApiModelProperty(value = "用户id")
    private Long userId;

    @ApiModelProperty(value = "姓名")
    private String nickName;

    private String sex;

    @ApiModelProperty(value = "手机号码")
    private String phonenumber;

    @ApiModelProperty(value = "机构id")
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
