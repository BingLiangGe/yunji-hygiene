package com.yunji.common.event.notice;

import com.yunji.common.model.dto.LoginInfo;
import lombok.Data;

@Data
// 员工补货事件
public class CaptureProductNoticeEvent extends NoticeEvent {

    private Long containerId;
    private Integer cargoNums;

    public CaptureProductNoticeEvent(LoginInfo loginInfo, Long containerId, Integer cargoNums) {
        super(loginInfo);
        this.containerId = containerId;
        this.cargoNums = cargoNums;
    }
}
