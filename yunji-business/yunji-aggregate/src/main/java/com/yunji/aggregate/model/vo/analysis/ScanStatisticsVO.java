package com.yunji.aggregate.model.vo.analysis;

import com.yunji.common.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author : peter-zhu
 * @date : 2024/12/24 09:40
 * @description : TODO
 **/
@Data
public class ScanStatisticsVO {
    @Excel(name = "扫码时间", width = 15)
    @ApiModelProperty(value = "扫码时间")
    private String createTime;

    /** 新增：用户类型（0游客 1新用户 2老用户） */
    @ApiModelProperty("用户类型：0游客 1新用户 2老用户")
    private Integer userType;

    /** 如需前端直接显示汉字，可保留 */
    @ApiModelProperty("用户类型名称：游客/新用户/老用户")
    private String userTypeName;


    @ApiModelProperty(value = "扫描唯一code")
    private String scanCode;

    @ApiModelProperty(value = "扫码用户id")
    private Long scanUserId;

    @Excel(name = "用户昵称", width = 15)
    @ApiModelProperty(value = "扫码用户名")
    private String scanUserName;

    @Excel(name = "手机号码", width = 15)
    @ApiModelProperty(value = "扫码用户手机号")
    private String scanPhone;

    @ApiModelProperty(value = "扫码容器id")
    private Long containerId;

    @Excel(name = "货柜名称", width = 15)
    @ApiModelProperty(value = "货柜名称")
    private String containerName;

    @Excel(name = "代理商名称", width = 15)
    @ApiModelProperty(value = "代理商名称")
    private String agentName;

    @Excel(name = "网点名称", width = 15)
    @ApiModelProperty(value = "网点名称")
    private String siteName;

    @Excel(name = "点位名称", width = 15)
    @ApiModelProperty("点位名称")
    private String locationName;

    @Excel(name = "是否在线", width = 15)
    @ApiModelProperty(value = "是否在线")
    private int onlineStatus;

    @ApiModelProperty("电量状态 1-正常 0-低电")
    private Integer battleStatus;
    @ApiModelProperty("红外状态 0-正常 1-异常")
    private Integer infraredStatus;
    @ApiModelProperty("运行状态 1-正常 0-异常")
    private Integer runtimeStatus;
    @ApiModelProperty("剩余数量")
    private Integer remainQuantity;

    @Excel(name = "下单次数", width = 15)
    @ApiModelProperty(value = "订单访问次数")
    private int orderTimes;

    @Excel(name = "查询商品次数", width = 15)
    @ApiModelProperty(value = "查询商品次数")
    private int queryProductTimes;
    @ApiModelProperty(value = "是否点击购买 0-否 1-是", example = "0")
    private Integer clickBuy;
}
