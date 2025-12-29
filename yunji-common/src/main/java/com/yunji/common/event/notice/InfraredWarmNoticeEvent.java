package com.yunji.common.event.notice;

import com.yunji.common.model.dto.LoginInfo;
import lombok.Data;

import java.util.List;

@Data
public class InfraredWarmNoticeEvent extends NoticeEvent {

    private List<String> imeiList;

    public InfraredWarmNoticeEvent(LoginInfo loginInfo, List<String> imeiList) {
        super(loginInfo);
        this.imeiList = imeiList;
    }
}
