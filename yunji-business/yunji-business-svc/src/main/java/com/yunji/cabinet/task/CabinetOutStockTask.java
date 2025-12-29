package com.yunji.cabinet.task;

import cn.hutool.core.lang.Pair;
import com.yunji.base.cache.BaseCache;
import com.yunji.base.event.GuavaEventBus;
import com.yunji.cabinet.service.impl.ContainerService;
import com.yunji.common.event.notice.TimeoutCargoNoticeEvent;
import com.yunji.common.model.dto.LoginInfo;
import com.yunji.common.model.dto.SmsDTO;
import com.yunji.system.business.SmsBusiness;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

@Component("cabinetOutStockTask")
@RestController()
@RequestMapping("/cabinetOutStockTask")
public class CabinetOutStockTask {

    @Resource
    ContainerService cabinetService;
    @Resource
    SmsBusiness smsBusiness;

    @Transactional
    @GetMapping("/fillCargo")
    public void fillCargo() {
        // 直接搜索出全部无货的货柜 再根据网点ID区分
        List<Pair<Long, Long>> siteIds = cabinetService.countOutStockContainer();
        for (Pair<Long, Long> param : siteIds) {
            String siteTel = BaseCache.getSiteTel(param.getKey());
            smsBusiness.send(new SmsDTO(siteTel, 0,1, param.getValue().intValue()));
            List<Long> containerIds = cabinetService.selectOSContainerBySiteId(param.getKey());
            for (Long containerId : containerIds) {
                GuavaEventBus.post(new TimeoutCargoNoticeEvent(new LoginInfo(), param.getKey(), containerId));
            }
        }
    }

}
