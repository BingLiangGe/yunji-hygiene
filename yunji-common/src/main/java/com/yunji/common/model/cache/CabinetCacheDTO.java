package com.yunji.common.model.cache;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yunji.common.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author : peter-zhu
 * @date : 2025/3/12 18:12
 * @description : TODO
 **/
@Data
public class CabinetCacheDTO {

    // 货柜属性
    @ApiModelProperty(value = "货柜ID")
    private Long containerId;

    @ApiModelProperty("所属ID")
    private Long belongId;

    @ApiModelProperty(value = "货柜名称")
    @Excel(name = "货柜名称")
    private String containerName;

    @ApiModelProperty(value = "芯片SN")
    @Excel(name = "芯片SN")
    private String chipSn;

    @ApiModelProperty(value = "芯片IMEI")
    private String chipImei;

    @ApiModelProperty(value = "二维码Code")
    @Excel(name = "二维码Code")
    private String qrcode;

    @ApiModelProperty("货柜在线状态 (0=离线,1=在线)")
    @Excel(name = "货柜激活状态", readConverterExp = "0=离线,1=在线")
    private Integer onlineStatus;

    @ApiModelProperty("货柜在线时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String onlineTime;

    @ApiModelProperty("货柜离线时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String offlineTime;

    @ApiModelProperty("货柜使用状态 (0-启用:1-停用:2-未绑定)")
    @Excel(name = "货柜使用状态", readConverterExp = "0-启用:1-停用:2-未绑定")
    private Integer useStatus;

    @ApiModelProperty("货柜激活时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String useTime;

    @ApiModelProperty("货柜类型code")
    private String typeCode;

    @ApiModelProperty("货柜储物格数")
    @Excel(name = "货柜储物格数")
    private Integer nums;

    @ApiModelProperty("模板ID")
    private Long templateId;

    @ApiModelProperty("代理ID")
    private Long agentId;

    @ApiModelProperty("经理用户ID")
    @Excel(name = "经理用户ID")
    private Long siteId;

    @ApiModelProperty("绑定的员工ID")
    private Long staffId;

    @ApiModelProperty("绑定时间")
    @Excel(name = "绑定时间")
    private Date bindTime;

    @ApiModelProperty("版本号")
    private String version;

    @ApiModelProperty("点位ID")
    private Long locationId;

    @ApiModelProperty("维修状态 0-运营中 1-维修中")
    private Integer repairStatus;

    @ApiModelProperty("电量 0 低电量  1 高电量")
    private Integer battleLevel;

    @ApiModelProperty("电量状态")
    private Integer battleStatus;

    @ApiModelProperty("电量变更时间")
    private Date updateBattleTime;

    @ApiModelProperty("是否休眠 1 是 0 否")
    private Integer sleepStatus;

    @ApiModelProperty("信号")
    private Integer rssi;

    // 从其他缓存读取的
    @ApiModelProperty("模板名称")
    private String templateName;

    @ApiModelProperty("代理名称")
    private String agentName;

    @ApiModelProperty("网点名称")
    private String siteName;

    @ApiModelProperty("点位名称")
    private String locationName;

    @ApiModelProperty("类型名称")
    private String typeName;

    @ApiModelProperty("类型高度")
    private BigDecimal typeHeight;

    @ApiModelProperty("进仓是否到位")
    private Integer inLimitStatus;

    @ApiModelProperty("出仓是否到位")
    private Integer outLimitStatus;

    @ApiModelProperty("补货仓是锁住")
    private Integer lockStatus;

    @ApiModelProperty("运行状态")
    private Integer runtimeStatus;
    @ApiModelProperty("运行异常")
    private String runtimeError;
}
