package com.yunji.base.business.common;

import com.google.common.collect.Maps;
import com.yunji.base.cache.BaseCache;
import com.yunji.base.service.SiteLocationService;
import com.yunji.base.service.StaffService;
import com.yunji.common.base.Triple;
import com.yunji.common.exception.ServiceException;
import com.yunji.common.model.domain.StaffDO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author : peter-zhu
 * @date : 2025/7/18 14:44
 * @description : 主要公用的业务是：拿到点位的所有员工比例合计
 **/
@Slf4j
@Service
public class LocationCommonHandler {
    @Resource
    private StaffService staffService;
    @Resource
    private SiteLocationService locationService;


    public BigDecimal sumExceedByList(List<StaffDO> staffDOS) {
        return staffDOS.stream().map(StaffDO::getScaleRatio).reduce(BigDecimal::add).orElse(BigDecimal.ZERO);
    }

    public BigDecimal sumExceed(List<Long> staffIds) {
        List<StaffDO> staffList = staffService.listByStaffIds(staffIds);
        return sumExceedByList(staffList);
    }

    public BigDecimal sumExceed(Long locationId) {
        List<StaffDO> staffList = staffService.listByLocationId(locationId);
        return sumExceedByList(staffList);
    }

    // 查找某个员工负责所有点位的所有员工
    public Map<Long/*点位ID*/, BigDecimal/*分润比例*/> validateStaffScale(Long modifyStaffId, BigDecimal modifyScaleRatio
            /*当前员工的分润比例，前端传的，需要替换旧值，然后百分比不能超过100*/) {
        if (modifyStaffId == null || modifyScaleRatio == null) return Maps.newHashMap();
        List<Triple<Long/*员工id*/, Long/*点位id*/, BigDecimal/*分润比例*/>> exceedList = staffService.listStaffExceed(modifyStaffId);
        Map<Long/*点位ID*/, BigDecimal/*分润比例*/> locationMap = Maps.newHashMap();
        for (Triple<Long, Long, BigDecimal> exceed : exceedList) {
            Long staffId = exceed.getFirst();
            Long locationId = exceed.getSecond();
            BigDecimal locationScale = locationMap.get(locationId);
            if (locationScale == null)
                locationScale = BigDecimal.ZERO;
            if (staffId.equals(modifyStaffId))
                locationMap.put(locationId, locationScale.add(modifyScaleRatio));
            else
                locationMap.put(locationId, locationScale.add(exceed.getThird()));
        }
        BigDecimal value100 = new BigDecimal(100);
        Set<Map.Entry<Long, BigDecimal>> entries = locationMap.entrySet();
        for (Map.Entry<Long, BigDecimal> entry : entries) {
            if (entry.getValue().compareTo(value100) > 0) {
                String errorMsg = String.format("点位:%s,分润比例：%.2f,已超过100分润比例",
                        BaseCache.getSiteLocationName(entry.getKey()), entry.getValue());
                log.error(errorMsg);
                throw new ServiceException(errorMsg);
            }
        }
        return locationMap;
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateLocationScale(Map<Long/*点位ID*/, BigDecimal/*分润比例*/> values) {
        for (Map.Entry<Long, BigDecimal> entry : values.entrySet()) {
            Long locationId = entry.getKey();
            BigDecimal scaleRatio = entry.getValue();
            locationService.modifyStaffScale(locationId, scaleRatio);
        }
    }
}