package com.yunji.cabinet.bo;

import lombok.Data;

import java.util.Date;

@Data
public class FillCargoBO {
    private Long cellId;
    private Long containerId;
    private Integer ordinal;
    private Long productId;
    private String productName;
    private Integer status;
    private Date statusUpdateTime;
    private Integer sendStatus;

}
