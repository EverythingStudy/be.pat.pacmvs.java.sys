package cn.staitech.system.api.model;

import cn.staitech.system.api.domain.SpecialRole;
import cn.staitech.system.api.domain.SysRole;
import cn.staitech.system.api.domain.SysUser;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 用户信息
 *
 * @author staitech
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoginUser implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 用户唯一标识
     */
    private String token;

    /**
     * 用户名id
     */
    private Long userid;

    /**
     * 用户名
     */
    private String username;

    /**
     * 登录时间
     */
    private Long loginTime;

    /**
     * 过期时间
     */
    private Long expireTime;

    /**
     * 登录IP地址
     */
    private String ipaddr;

    /**
     * 用户信息
     */
    private SysUser sysUser;

    /**
     * 角色列表
     */
    private Set<String> roles;
    private List<SysRole> roleObjs;

    /**
     * 权限列表
     */
    private Set<String> permissions;

    private List<SpecialRole> specialRoleList;

    private List<SpecialRole> specialRoleList2;

    /**
     * 中文ch
     * 英文en
     */
    private String language;
}
