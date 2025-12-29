package com.yunji.common.model.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class NoticeDataCellDTO {

    private Integer ordinal;
    private Long productId;
    private String productName;
    private String albumPics;
    private BigDecimal price;
    private BigDecimal discountPrice;
    private Integer ceilingQuantity;
    private Integer productQuantity;

}
