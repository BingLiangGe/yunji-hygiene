package com.yunji.common.event.notice;

import com.yunji.common.model.dto.LoginInfo;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class LowBattleNoticeEvent extends NoticeEvent {

    private List<String> imeiList;

    public LowBattleNoticeEvent(LoginInfo loginInfo, List<String> imeiList) {
        super(loginInfo);
        this.imeiList = imeiList;
    }
}
