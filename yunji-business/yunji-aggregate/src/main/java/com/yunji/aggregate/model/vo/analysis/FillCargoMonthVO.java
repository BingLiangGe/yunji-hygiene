package com.yunji.aggregate.model.vo.analysis;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FillCargoMonthVO {

    @ApiModelProperty("补货次数")
    private Integer cargoNums = 0;

    @ApiModelProperty("商品数量")
    private Integer cargoProductNums = 0;

}
