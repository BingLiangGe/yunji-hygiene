package com.yunji.order.wechat;

import lombok.Data;

/**
 * @Project: yunji-hygiene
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
public class WechatTrade {
    private String nonceStr;
    private String packageStr;
    private String timestamp;
    private String sign;
    private String prepay_id;
    private String appId;
    private String mchId;
    private String signType;
}
