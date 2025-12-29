package com.yunji.common.event.notice;

import com.yunji.common.model.dto.LoginInfo;
import lombok.Data;

import java.util.List;

@Data
public class ChangePriceNoticeEvent extends NoticeEvent {

    private List<Long> belongIds;
    private Long productId;

    public ChangePriceNoticeEvent(LoginInfo loginInfo, List<Long> belongIds, Long productId) {
        super(loginInfo);
        this.belongIds = belongIds;
        this.productId = productId;
    }
}
