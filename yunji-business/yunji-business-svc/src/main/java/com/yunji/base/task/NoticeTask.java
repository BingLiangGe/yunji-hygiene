package com.yunji.base.task;

import com.yunji.base.event.GuavaEventBus;
import com.yunji.common.enums.common.NoticeTypes;
import com.yunji.common.event.notice.InfraredWarmNoticeEvent;
import com.yunji.common.event.notice.LowBattleNoticeEvent;
import com.yunji.common.model.domain.NoticeImeiDO;
import com.yunji.common.model.dto.LoginInfo;
import com.yunji.system.service.NoticeImeiService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Collectors;

@Component("noticeTask")
@RestController
@RequestMapping("/aa")
public class NoticeTask {

    @Resource
    private NoticeImeiService noticeImeiService;

    @Transactional
    @GetMapping("/bb")
    public void noticeTask() {
        // 查找是否有需要消费的通知
        List<NoticeImeiDO> list = noticeImeiService.selectNoConsume();
        List<NoticeImeiDO> imeiDOList = list.stream().collect(Collectors.collectingAndThen(
                Collectors.toCollection(() ->
                        new TreeSet<>(Comparator.comparing(NoticeImeiDO::getImei)
                                .thenComparing(NoticeImeiDO::getNoticeType))),
                ArrayList::new
        ));

        List<String> infraredWarmList = new ArrayList<>();
        List<String> lowBattleList = new ArrayList<>();

        for (NoticeImeiDO noticeImeiDO : imeiDOList) {
            if (NoticeTypes.ABNORMAL_DEVICE_WARM.getCode().equals(noticeImeiDO.getNoticeType())) {
                infraredWarmList.add(noticeImeiDO.getImei());
            } else {
                lowBattleList.add(noticeImeiDO.getImei());
            }
        }

        GuavaEventBus.post(new InfraredWarmNoticeEvent(new LoginInfo(), infraredWarmList));
        GuavaEventBus.post(new LowBattleNoticeEvent(new LoginInfo(), lowBattleList));

        // 结束消费
        noticeImeiService.consumeNotice();

    }
}
