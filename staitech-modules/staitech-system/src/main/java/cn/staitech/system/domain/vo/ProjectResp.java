package cn.staitech.system.domain.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 所属项目列表
 *
 * @author yxy
 * @since 2024-08-13
 */
@Data
public class ProjectResp implements Serializable {
    private static final long serialVersionUID = 1L;
    /**
     * 所属项目ID
     */
    @ApiModelProperty(value = "所属项目ID")
    private Long projectId;
    /**
     * 所属项目专题编号
     */
    @ApiModelProperty(value = "所属项目专题编号")
    private String projectName;
}
