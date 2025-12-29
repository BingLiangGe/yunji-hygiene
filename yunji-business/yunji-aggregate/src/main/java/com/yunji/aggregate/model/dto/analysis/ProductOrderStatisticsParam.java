package com.yunji.aggregate.model.dto.analysis;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/12/27 13:57
 * @description : TODO
 **/
@EqualsAndHashCode(callSuper = true)
@Data
public class ProductOrderStatisticsParam extends StatisticsCommonParam {
    @ApiModelProperty("商品类型")
    private Integer productType;

//    @ApiModelProperty("商品名称")
//    private String productName;

    @ApiModelProperty("商品id集合")
    private List<Long> productIdList;
}
