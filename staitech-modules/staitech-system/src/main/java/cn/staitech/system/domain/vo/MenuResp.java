package cn.staitech.system.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 模块列表
 *
 * @author yxy
 * @since 2024-08-13
 */
@Data
public class MenuResp implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 菜单ID
     */
    @ApiModelProperty(value = "菜单ID")
    private Long menuId;
    /**
     * 菜单名称
     */
    @ApiModelProperty(value = "菜单名称")
    private String menuName;
    /**
     * 菜单英文名称
     */
    @ApiModelProperty(value = "菜单英文名称")
    private String menuNameEn;
}
