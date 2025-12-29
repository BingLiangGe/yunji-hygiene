package com.yunji.aggregate.model.vo.analysis;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author : peter-zhu
 * @date : 2024/12/19 19:41
 * @description : TODO
 **/
@Data
public class ProductAmtSumVO {
    private String productName;
    private BigDecimal saleAmount;
}
