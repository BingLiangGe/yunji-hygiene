package com.yunji.base.dao;

import com.yunji.base.dto.SiteFieldDTO;
import com.yunji.common.base.IBaseDao;
import com.yunji.common.model.domain.SiteDO;

import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/12/11 17:47
 * @description : TODO
 **/
public interface ISiteDao extends IBaseDao<SiteDO> {
    SiteDO getByBelongId(Long belongId);

    boolean existSiteName(SiteDO siteName);

    List<String> searchTableFiled(SiteFieldDTO param);

    //List<LinkageQueryVO> siteLinkageQuery(LinkageQueryParam param);
}
