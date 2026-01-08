package cn.staitech.system.domain.user.out;

import lombok.Data;

/**
 * @Author wudi
 * @Date 2024/6/19 14:07
 * @desc
 */
@Data
public class GetPermsOut {
    private String perms;
    private String menuName;
    private String menuNameEn;
}
