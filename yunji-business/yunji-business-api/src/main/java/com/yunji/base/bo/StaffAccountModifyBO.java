package com.yunji.base.bo;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author : peter-zhu
 * @date : 2024/12/14 10:41
 * @description : TODO
 **/
@Builder
@Data
public class StaffAccountModifyBO {
    private Long id;
    private BigDecimal earnAmount;
    private BigDecimal cashAmount;
    private BigDecimal remainAmount;
    private BigDecimal frozenAmount;
    private BigDecimal refundAmount;
}
