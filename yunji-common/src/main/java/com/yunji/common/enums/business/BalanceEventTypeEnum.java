package com.yunji.common.enums.business;

/**
 * @author : peter-zhu
 * @date : 2025/7/15 16:31
 * @description : TODO
 **/
public enum BalanceEventTypeEnum {
    UN_FROZEN_SCALE,//订单解冻时
    ORDER_SCALE,//下单分润时
    REFUND_SCALE,//退款分润时
    CANCEL_TRANSFER,//转账撤销
    CREATE_TRANSFER,//创建转账
    REJECT_TRANSFER,//拒绝转账
    FAILED_TRANSFER,//转账失败
    SUCCESS_TRANSFER,//转账成功
}
