package com.yunji.aggregate.model.vo.analysis;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FillCargoTopVO {

    @ApiModelProperty("姓名")
    private String name;
    @ApiModelProperty("占比")
    private String ratio;
    @ApiModelProperty("次数")
    private Integer nums;

}
