package com.yunji.order.dto;

import com.yunji.common.base.PageDTO;
import com.yunji.order.emuns.OrderStatusEnum;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * @author ; peter-zhu
 * @date ; 2024/12/18 11;31
 * @description ; TODO
 **/
@EqualsAndHashCode(callSuper = true)
@Data
public class OrderPageDTO extends PageDTO {
    @ApiModelProperty("订单号")
    private String orderCode;
    @ApiModelProperty("商品id")
    private Long productId;
    @ApiModelProperty("用户id")
    private Long memberId;
    @ApiModelProperty("商品名称")
    private String productName;
    @ApiModelProperty("订单状态")
    private Integer orderStatus;
    @ApiModelProperty("用户昵称")
    private String memberName;
    @ApiModelProperty("用户电话")
    private String memberPhone;
    @ApiModelProperty("货柜id")
    private Long containerId;
    @ApiModelProperty("货柜名称")
    private String containerName;
    @ApiModelProperty("网点id")
    private Long siteId;
    @ApiModelProperty("网点名称")
    private String siteName;
    @ApiModelProperty("代理名称")
    private String agentName;
    @ApiModelProperty("点位类型id")
    private Long locationTypeId;
    @ApiModelProperty("二维码")
    private String scanCode;
    @ApiModelProperty("点位id")
    private Long locationId;
    @ApiModelProperty("点位名称")
    private String locationName;
    @ApiModelProperty("支付开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate beginPayTime;
    @ApiModelProperty("支付结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate endedPayTime;
    @ApiModelProperty("创建开始时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate createTimeS;
    @ApiModelProperty("创建结束时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate createTimeE;
    private String imei;
    @ApiModelProperty("是否发生过退款 (0:未退款过;1:有退款过)")
    private Integer refund;

    public Integer getOrderStatus() {
        if (refund == null) {
            return orderStatus;
        }
        return OrderStatusEnum.PAY_SUCCESS.getCode();
    }
}
