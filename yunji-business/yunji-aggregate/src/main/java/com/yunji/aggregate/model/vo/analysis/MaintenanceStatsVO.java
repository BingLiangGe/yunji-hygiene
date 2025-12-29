package com.yunji.aggregate.model.vo.analysis;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class MaintenanceStatsVO {

    private Long operateId;
    @ApiModelProperty("运维姓名")
    private String operateName;
    @ApiModelProperty("运维电话")
    private String operateTel;
    @ApiModelProperty("运维性别(0:男 1:女)")
    private Integer sex;
    @ApiModelProperty("代理商名称")
    private String agentName;
    @ApiModelProperty("网点名称")
    private String siteName;
    @ApiModelProperty("点位数")
    private Integer locationNums;
    @ApiModelProperty("货柜数")
    private Integer containerNums;
    @ApiModelProperty("补货次数")
    private Integer cargoNums;
    @ApiModelProperty("补货商品数")
    private Integer cargoProduct;
    @ApiModelProperty("取货次数")
    private Integer takeNums;
    @ApiModelProperty("取货商品数")
    private Integer takeProduct;
    @ApiModelProperty("换电数")
    private Integer changeVoltNums;

}
