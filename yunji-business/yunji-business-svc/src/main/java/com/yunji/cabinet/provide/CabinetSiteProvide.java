package com.yunji.cabinet.provide;

import com.yunji.cabinet.domain.CabinetSiteDO;
import com.yunji.cabinet.service.ICabinetSiteService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

@Component
public class CabinetSiteProvide {

    @Resource
    private ICabinetSiteService cabinetSiteService;

    public List<CabinetSiteDO> searchBySiteIds(Long... ids) {
        return cabinetSiteService.searchBySiteIds(ids);
    }
}
