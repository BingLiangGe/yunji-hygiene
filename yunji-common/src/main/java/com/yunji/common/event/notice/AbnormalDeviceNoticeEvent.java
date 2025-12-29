package com.yunji.common.event.notice;

import com.yunji.common.model.dto.LoginInfo;
import lombok.Data;

@Data
public class AbnormalDeviceNoticeEvent extends NoticeEvent {

    private Long containerId;
    private String errorMsg;

    public AbnormalDeviceNoticeEvent(LoginInfo loginInfo, Long containerId, String errorMsg) {
        super(loginInfo);
        this.containerId = containerId;
        this.errorMsg = errorMsg;
    }
}
