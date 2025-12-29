package com.yunji.base.dao;

import com.yunji.base.params.SiteLocationParam;
import com.yunji.base.vo.SiteLocationVO;
import com.yunji.common.base.IBaseDao;
import com.yunji.common.model.domain.SiteLocationDO;

import java.math.BigDecimal;
import java.util.List;


public interface ISiteLocationDao extends IBaseDao<SiteLocationDO> {
    boolean existsLocationType(List<Long> list);

    List<SiteLocationDO> getLocationPageList(SiteLocationParam param);

    List<SiteLocationVO> getLocationByStaffId(Long staffId);

    boolean modifyStaffScale(Long locationId, BigDecimal sumExceed);

    void deleteBySiteIds(Long... ids);
}
