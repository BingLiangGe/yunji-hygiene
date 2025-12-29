package com.yunji.aggregate.model.vo.product;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author : peter-zhu
 * @date : 2025/6/23 15:19
 * @description : TODO
 **/
@Data
public class ScanProductVO {
    private Long id;

    @ApiModelProperty("sku")
    private String sku;

    @ApiModelProperty("商品名称")
    private String productName;

    @ApiModelProperty("商品类型")
    private Integer productType;

    @ApiModelProperty("商品类型描述")
    private String productTypeName;

    @ApiModelProperty("画册图片，连产品图片限制为5张，以逗号分割")
    private String albumPics;

    @ApiModelProperty("查看次数")
    private int queryProductTimes;
}
