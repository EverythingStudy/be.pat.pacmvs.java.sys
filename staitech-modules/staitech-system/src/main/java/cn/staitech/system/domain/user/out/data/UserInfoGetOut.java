package cn.staitech.system.domain.user.out.data;

import cn.staitech.system.api.domain.SysUser;
import cn.staitech.system.domain.user.out.GetPermsOut;
import io.swagger.annotations.ApiModelProperty;


import java.util.List;
import java.util.Set;

public class UserInfoGetOut {
    @ApiModelProperty("用户数据")
    private SysUser user;
    @ApiModelProperty("是否当前机构管理员")
    private boolean isOrgAdmin;
    @ApiModelProperty("角色数据")
    private Set<String> roles;
    @ApiModelProperty("权限数据（新）")
    private List<GetPermsOut> permissions;

    public SysUser getUser() {
        return user;
    }

    public void setUser(SysUser user) {

        this.user = user;
        this.user.setPassword(null);
    }

    public Set<String> getRoles() {
        return roles;
    }

    public void setRoles(Set<String> roles) {
        this.roles = roles;
    }

    public List<GetPermsOut> getPermissions() {
        return permissions;
    }

    public void setPermissions(List<GetPermsOut> permissions) {
        this.permissions = permissions;
    }

    public boolean isOrgAdmin() {
        return isOrgAdmin;
    }

    public void setOrgAdmin(boolean orgAdmin) {
        isOrgAdmin = orgAdmin;
    }
}
