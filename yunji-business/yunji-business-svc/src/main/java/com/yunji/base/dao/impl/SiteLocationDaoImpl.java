package com.yunji.base.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yunji.base.dao.ISiteLocationDao;
import com.yunji.base.mapper.ISiteLocationMapper;
import com.yunji.base.params.SiteLocationParam;
import com.yunji.base.vo.SiteLocationVO;
import com.yunji.common.annotation.DataScope;
import com.yunji.common.base.BaseDaoImpl;
import com.yunji.common.model.domain.SiteLocationDO;
import com.yunji.common.utils.bean.BeanUtils;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


@Repository
public class SiteLocationDaoImpl extends BaseDaoImpl<ISiteLocationMapper, SiteLocationDO> implements ISiteLocationDao {

    @Override
    public boolean existsLocationType(List<Long> list) {
        return lambdaQuery().in(SiteLocationDO::getLocationTypeId, list).exists();
    }

    @DataScope
    @Override
    public List<SiteLocationDO> getLocationPageList(SiteLocationParam param) {
        return pageList(param, new LambdaQueryWrapper<SiteLocationDO>()
                .eq(param.getSiteId() != null, SiteLocationDO::getSiteId, param.getSiteId())
                .eq(BeanUtils.isNotNull(param.getLocationId()), SiteLocationDO::getLocationId, param.getLocationId())
                .eq(BeanUtils.isNotNull(param.getBelongId()), SiteLocationDO::getBelongId, param.getBelongId()));
    }

    @Override
    public List<SiteLocationVO> getLocationByStaffId(Long staffId) {
        return baseMapper.getLocationByStaffId(staffId);
    }

    @Override
    public boolean modifyStaffScale(Long locationId, BigDecimal sumExceed) {
        return lambdaUpdate().set(SiteLocationDO::getStaffSumScale, sumExceed).eq(SiteLocationDO::getLocationId, locationId).update();
    }

    @Override
    public void deleteBySiteIds(Long... ids) {
        baseMapper.delete(new LambdaQueryWrapper<SiteLocationDO>().in(SiteLocationDO::getSiteId,  Arrays.asList(ids)));
    }
}
