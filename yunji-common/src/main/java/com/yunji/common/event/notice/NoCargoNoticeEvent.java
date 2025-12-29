package com.yunji.common.event.notice;

import com.yunji.common.model.dto.LoginInfo;
import lombok.Data;

@Data
public class NoCargoNoticeEvent extends NoticeEvent {

    private Long containerId;

    public NoCargoNoticeEvent(LoginInfo loginInfo, Long containerId) {
        super(loginInfo);
        this.containerId = containerId;
    }
}
