package cn.staitech.auth.form.out;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class LoginOut {
    @ApiModelProperty("token值")
    private String accessToken;
    @ApiModelProperty("超时时长")
    private Long expiresIn;
    @ApiModelProperty("账号登陆状态：0-首次登陆；1—非首次登录")
    private String loginState;

    @ApiModelProperty("剩余尝试次数（登录失败时返回）")
    private Integer remainingAttempts;
    @ApiModelProperty("账户是否被锁定")
    private Boolean accountLocked;
    @ApiModelProperty("密码是否过期（true-需要修改密码）")
    private Boolean passwordExpired;
    @ApiModelProperty("密码过期提示消息")
    private String passwordExpiredMessage;
}
