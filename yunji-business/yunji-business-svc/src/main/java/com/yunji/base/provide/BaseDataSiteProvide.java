package com.yunji.base.provide;

import com.yunji.base.domain.SiteScaleDO;
import com.yunji.base.service.SiteService;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/12/12 15:33
 * @description : TODO
 **/
@Component
public class BaseDataSiteProvide {

    @Resource
    SiteService siteService;

    public List<SiteScaleDO> listScaleBySiteIds(List<Long> siteIds) {
        return siteService.listScaleBySiteIds(siteIds);
    }
}
