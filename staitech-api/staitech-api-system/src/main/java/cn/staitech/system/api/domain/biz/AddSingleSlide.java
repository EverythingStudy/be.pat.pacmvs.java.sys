package cn.staitech.system.api.domain.biz;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 添加脏器
 *
 * @author yxy
 */
@Data
public class AddSingleSlide implements Serializable {
    /**
     * 切片ID
     */
    @ApiModelProperty(value = "切片ID")
    private Long slideId;
    /**
     * 脏器标签ID
     */
    @ApiModelProperty(value = "脏器标签ID")
    private Long categoryId;
}
