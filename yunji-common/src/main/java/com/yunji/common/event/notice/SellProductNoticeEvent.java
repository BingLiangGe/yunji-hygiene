package com.yunji.common.event.notice;

import com.yunji.common.model.dto.LoginInfo;
import lombok.Data;

import java.util.Map;

@Data
public class SellProductNoticeEvent extends NoticeEvent {

    private Long orderId;
    private Map<Integer, Integer> cellQuantity;

    public SellProductNoticeEvent(LoginInfo loginInfo, Long orderId, Map<Integer, Integer> cellQuantity) {
        super(loginInfo);
        this.orderId = orderId;
        this.cellQuantity = cellQuantity;
    }
}
