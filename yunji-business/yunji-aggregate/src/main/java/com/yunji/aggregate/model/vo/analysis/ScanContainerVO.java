package com.yunji.aggregate.model.vo.analysis;

import com.yunji.common.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author : peter-zhu
 * @date : 2025/6/21 16:51
 * @description : TODO
 **/
@Data
public class ScanContainerVO {
    private Long containerId;
    private String imei;
    @Excel(name = "货柜名称", width = 15)
    @ApiModelProperty(value = "货柜名称")
    private String containerName;
    @Excel(name = "代理商名称", width = 15)
    @ApiModelProperty(value = "代理商名称")
    private String agentName;
    @Excel(name = "网点名称", width = 15)
    @ApiModelProperty(value = "网点名称")
    private String siteName;
    @ApiModelProperty("点位名称")
    private String locationName;
    @Excel(name = "扫码次数", width = 15)
    @ApiModelProperty(value = "扫码次数")
    private int scanTimes;
    @ApiModelProperty(value = "扫码在线次数")
    private int onlineTimes;
    @Excel(name = "扫码不在线次数", width = 15)
    @ApiModelProperty(value = "扫码不在线次数")
    private int offlineTimes;
    @Excel(name = "查询商品次数", width = 15)
    @ApiModelProperty(value = "查询商品次数")
    private int queryProductTimes;
    @Excel(name = "下单次数", width = 15)
    @ApiModelProperty(value = "订单访问次数")
    private int orderTimes;
}
