package cn.staitech.common.core.domain;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import java.util.List;

/**
 * @author mugw
 * @version 2.6.0
 * @description 自定义分页对象
 * @date 2025/5/15 16:03:54
 */
public class CustomPage<T> extends Page<T>{

    public CustomPage() {
        super();
    }

    public CustomPage(long current, long size) {
        super(current, size);
    }

    public CustomPage(long current, long size, long total) {
        super(current, size, total);
    }

    public CustomPage(long current, long size, long total, boolean searchCount) {
        super(current, size, total, searchCount);
    }

    public CustomPage(PageRequest req) {
        super(req.getPageNum().longValue() , req.getPageSize().longValue());
    }

    /**
     * 当前页码
     */
    @ApiModelProperty("当前页码")
    @JsonProperty("pageNum")
    private long current;

    /**
     * 每页数量
     */
    @ApiModelProperty("每页数量")
    @JsonProperty("pageSize")
    private long size;

    /**
     * 数据内容
     */
    @ApiModelProperty("数据内容")
    @JsonProperty("list")
    private List<T> records;

    /**
     * 记录总数
     */
    @ApiModelProperty("总页数")
    private long pages;

}
