package com.yunji.common.model.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class TextRecordVO {

    @ApiModelProperty("文本ID")
    private Long textId;
    @ApiModelProperty("文本类型 0-其他 1-隐私")
    private Integer textType;
    @ApiModelProperty("文本标题")
    private String textTitle;
    @ApiModelProperty("文本内容")
    private String textContent;

}
