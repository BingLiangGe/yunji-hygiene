package com.yunji.common.event.notice;

import com.yunji.common.model.dto.LoginInfo;
import lombok.Data;

@Data
public class NoticeEvent {

    private LoginInfo loginInfo;

    public NoticeEvent() {
    }

    public NoticeEvent(LoginInfo loginInfo) {
        this.loginInfo = loginInfo;
    }
}
