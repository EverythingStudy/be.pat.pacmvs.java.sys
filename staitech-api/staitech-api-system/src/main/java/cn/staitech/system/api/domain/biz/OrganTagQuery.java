package cn.staitech.system.api.domain.biz;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 查询脏器标签
 *
 * @author yxy
 */
@Data
public class OrganTagQuery implements Serializable {
    /**
     * 脏器标签ID集合
     */
    @ApiModelProperty(value = "脏器标签ID")
    private List<Long> organTagIds;
}
