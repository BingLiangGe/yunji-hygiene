package com.yunji.base.service;

import com.yunji.base.context.convert.SiteLocationConvert;
import com.yunji.base.dao.ISiteLocationDao;
import com.yunji.base.params.SiteLocationParam;
import com.yunji.base.vo.SiteLocationVO;
import com.yunji.common.model.domain.SiteLocationDO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class SiteLocationService {

    @Autowired
    private ISiteLocationDao siteLocationDao;

    public Long create(SiteLocationDO siteLocationDO) {
        siteLocationDao.save(siteLocationDO);
        return siteLocationDO.getLocationId();
    }

    public SiteLocationVO getInfo(Long id) {
        return SiteLocationConvert.DOToVO(siteLocationDao.getById(id));
    }

    public void update(SiteLocationDO siteLocationDO) {
        siteLocationDao.updateById(siteLocationDO);
    }

    public void delete(List<Long> ids) {
        siteLocationDao.removeByIds(ids);
    }

    public boolean existsLocationType(List<Long> list) {
        return siteLocationDao.existsLocationType(list);
    }

    public List<SiteLocationVO> getLocationPageList(SiteLocationParam param) {
        List<SiteLocationDO> locationPageList = siteLocationDao.getLocationPageList(param);
        return SiteLocationConvert.DOToVOList(locationPageList);
    }

    public SiteLocationDO select(Long locationId) {
        return siteLocationDao.getById(locationId);
    }

    public List<SiteLocationVO> getLocationByStaffId(Long staffId) {
        return siteLocationDao.getLocationByStaffId(staffId);
    }

    public boolean modifyStaffScale(Long locationId, BigDecimal sumExceed) {
        return siteLocationDao.modifyStaffScale(locationId, sumExceed);
    }

    public void deleteBySiteIds(Long... ids) {
        siteLocationDao.deleteBySiteIds(ids);
    }
}
