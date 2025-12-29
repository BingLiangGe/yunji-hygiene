package com.yunji.common.event.notice;

import com.yunji.common.model.dto.LoginInfo;
import lombok.Data;

@Data
public class TimeoutCargoNoticeEvent extends NoticeEvent {

    private Long siteId;
    private Long containerId;

    public TimeoutCargoNoticeEvent(LoginInfo loginInfo, Long siteId, Long containerId) {
        super(loginInfo);
        this.siteId = siteId;
        this.containerId = containerId;
    }
}
