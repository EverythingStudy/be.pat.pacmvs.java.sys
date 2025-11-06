package cn.staitech.system.api.domain.biz;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class StructureTagPageVo {

    @ApiModelProperty(value = "脏器编号")
    @JsonProperty("organId")
    private String organCode;
    @ApiModelProperty(value = "中文结构名称")
    @JsonProperty("structureName")
    private String name;
    @ApiModelProperty(value = "英文结构名称")
    @JsonProperty("structureNameEn")
    private String nameEn;
    @ApiModelProperty(value = "标签名称")
    private String structureTagName;
    @ApiModelProperty(value = "颜色名称")
    private String color;
    @ApiModelProperty(value = "颜色值rgb")
    private String rgb;
    @ApiModelProperty(value = "颜色值HEX")
    private String hex;
    @ApiModelProperty(value = "标签编号")
    @JsonProperty("number")
    private String structureId;
    @ApiModelProperty(value = "图层顺序")
    private Integer orderNumber;
    @ApiModelProperty(value = "创建者名字")
    private String userName;
    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    @JsonProperty("categoryId")
    private Long structureTagId;
}
