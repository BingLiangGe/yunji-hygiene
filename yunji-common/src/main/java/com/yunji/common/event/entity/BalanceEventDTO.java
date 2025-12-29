package com.yunji.common.event.entity;

import lombok.Data;

import java.math.BigDecimal;

/**
 * @author : peter-zhu
 * @date : 2025/7/11 16:17
 * @description : TODO
 **/
@Data
public class BalanceEventDTO {
    // 账户id 目前有员工id和belongId(代理商和网点)
    private Long accountId;
    // 用户类型
    private String userType;
    // 金额
    private BigDecimal amount;
    // 事件
    //BalanceEventEnum event;
    //业务链完成状态  比如支付 退款 提现最后一步 就是true 为统计各种业务的累计
    private boolean completion;
    // 1 累计收益 2 提现收益 3 退款金额
    private Integer completionType;

    private String eventType; // 事件类型 为记录日志
    private String eventCode; // 发送事件的唯一code 为记录日志

    public BalanceEventDTO() {
    }

    //业务链完成构造
    public BalanceEventDTO(String userType, Long accountId, BigDecimal amount, String eventCode, String eventType, boolean completion, Integer completionType) {
        this.accountId = accountId;
        this.amount = amount;
        this.completion = completion;
        this.completionType = completionType;
        // this.event = event;
        this.userType = userType;
        this.eventType = eventType;
        this.eventCode = eventCode;
    }

    // 未完成构造
    public BalanceEventDTO(String userType, Long accountId, BigDecimal amount, String eventCode, String eventType) {
        this.accountId = accountId;
        this.amount = amount;
        //this.event = event;
        this.userType = userType;
        this.eventType = eventType;
        this.eventCode = eventCode;
    }

    @Override
    public String toString() {
        return "BalanceEventDTO{" +
                "accountId=" + accountId +
                ", userType='" + userType + '\'' +
                ", amount=" + amount +
                ", completion=" + completion +
                ", completionType=" + completionType +
                ", eventType='" + eventType + '\'' +
                ", eventCode='" + eventCode + '\'' +
                '}';
    }
}
