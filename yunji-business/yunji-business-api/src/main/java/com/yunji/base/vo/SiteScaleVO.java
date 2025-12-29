package com.yunji.base.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class SiteScaleVO {

    @ApiModelProperty("主键ID")
    private Long id;
    @ApiModelProperty("审核ID")
    private Long auditId;
    @ApiModelProperty("网点ID")
    private Long siteId;
    @ApiModelProperty("名称")
    private String scaleName;
    @ApiModelProperty("分润比例")
    private BigDecimal scaleRatio;
    @ApiModelProperty("年")
    private Integer scaleYear;

}
