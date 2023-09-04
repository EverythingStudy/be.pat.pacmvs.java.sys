package cn.staitech.system.domain.user.in;

import io.swagger.annotations.ApiModelProperty;

import javax.validation.constraints.NotNull;

public class ResetPwdIn {
    /** 用户ID */
    @ApiModelProperty(value = "用户ID")
    @NotNull(message = "用户id不能为空")
    private Long userId;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
