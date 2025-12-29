package com.yunji.base.dao;

import com.yunji.base.domain.SiteLocationTypeDO;
import com.yunji.base.params.SiteLocationTypeParam;
import com.yunji.common.base.IBaseDao;

import java.util.List;

public interface ISiteLocationTypeDao extends IBaseDao<SiteLocationTypeDO> {

    List<SiteLocationTypeDO> searchPage(SiteLocationTypeParam params);

    List<SiteLocationTypeDO> getList(SiteLocationTypeParam params);
}
