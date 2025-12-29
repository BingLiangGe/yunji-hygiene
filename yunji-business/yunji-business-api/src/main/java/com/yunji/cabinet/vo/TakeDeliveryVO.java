package com.yunji.cabinet.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yunji.cabinet.domain.TakeDeliveryInfoDO;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class TakeDeliveryVO {

    @ApiModelProperty("取货ID")
    private Long takeId;
    @ApiModelProperty("货柜ID")
    private Long containerId;
    @ApiModelProperty("货柜Imei")
    private String chipImei;
    @ApiModelProperty("用户ID")
    private Long userId;
    @ApiModelProperty("用户电话")
    private String userTel;
    @ApiModelProperty("用户姓名")
    private String userName;
    @ApiModelProperty("用户类型")
    private String userType;
    @ApiModelProperty("取货数量")
    private Integer takeNums;
    @ApiModelProperty("开始时间/取货时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date startTime;
    @ApiModelProperty("结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date closeTime;
    @ApiModelProperty("备注")
    private String remarks;
    private Long locationId;
    @ApiModelProperty("点位名称")
    private String locationName;
    @ApiModelProperty("货柜名称")
    private String containerName;
    private Long siteId;
    @ApiModelProperty("网点名称")
    private String siteName;
    private Long agentId;
    @ApiModelProperty("代理名称")
    private String agentName;
    @ApiModelProperty("取货详情")
    private List<TakeDeliveryInfoDO> infoList;

}
