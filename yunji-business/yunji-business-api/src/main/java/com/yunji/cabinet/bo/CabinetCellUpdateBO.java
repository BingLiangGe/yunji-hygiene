package com.yunji.cabinet.bo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CabinetCellUpdateBO {

    private Long productId;
    private Integer unlock;
    private Integer status;
    private Integer sendStatus;

    private Long cellId;
    private Integer ordinal;
    private Long containerId;
    private Date statusUpdateTime;
    private Integer productQuantity;
    private Integer ceilingQuantity;
    private BigDecimal identityHeight;
    private Integer infraredStatus;
    private Integer lackStatus;
    private Date lackTime;

}
