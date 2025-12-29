package com.yunji.common.trade.entity.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

/**
 * @Project: yunji-coffee
 * @Package: com.yunji.order.payable
 * @Title: WechatOrder
 * @Description: 微信订单信息
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-04-11 19:28:26      V1.0        HuaAo       新建类
 */
@Data
public class WechatPrePayDTO {
    private String nonceStr;
    private String packageStr;
    @JsonProperty("prepay_id")
    private String prepayId;
    private String mchId;
    private String appId;
    private String signType;
    private String sign;
    private String timestamp;
}
