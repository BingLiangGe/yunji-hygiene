package com.yunji.common.event.notice;

import com.yunji.common.model.dto.LoginInfo;
import lombok.Data;

@Data
public class StockWarmNoticeEvent extends NoticeEvent {

    private Long productId;

    public StockWarmNoticeEvent(LoginInfo loginInfo, Long productId) {
        super(loginInfo);
        this.productId = productId;
    }
}
