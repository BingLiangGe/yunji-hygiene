package com.yunji.cabinet.dao.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.google.common.collect.Lists;
import com.yunji.cabinet.dao.IDeviceEventDao;
import com.yunji.cabinet.domain.CabinetCycleDO;
import com.yunji.cabinet.domain.DeviceEventDO;
import com.yunji.cabinet.mapper.DeviceMapper;
import com.yunji.cabinet.params.DeviceEventParam;
import com.yunji.common.annotation.DataScope;
import com.yunji.common.base.BaseDaoImpl;
import com.yunji.common.utils.StringUtils;
import org.springframework.stereotype.Repository;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

@Repository
public class DeviceEventDaoImpl extends BaseDaoImpl<DeviceMapper, DeviceEventDO> implements IDeviceEventDao {

    @Resource
    DeviceMapper cabinetRecordsMapper;

    @DataScope
    @Override
    public List<DeviceEventDO> search(DeviceEventParam param) {
        return pageList(param, new LambdaQueryWrapper<DeviceEventDO>()
                .eq(StringUtils.isNotEmpty(param.getUserType()), DeviceEventDO::getUserType, param.getUserType())
                .eq(StringUtils.isNotEmpty(param.getEventType()), DeviceEventDO::getEventType, param.getEventType())
                .eq(StringUtils.isNotEmpty(param.getEventCmd()), DeviceEventDO::getEventCmd, param.getEventCmd())
                .eq(StringUtils.isNotEmpty(param.getEventDataCode()), DeviceEventDO::getEventDataCode, param.getEventDataCode())
                .eq(StringUtils.isNotEmpty(param.getImei()), DeviceEventDO::getImei, param.getImei())
                .like(StringUtils.isNotEmpty(param.getSiteName()), DeviceEventDO::getSiteName, param.getSiteName())
                .like(StringUtils.isNotEmpty(param.getLocationName()), DeviceEventDO::getLocationName, param.getLocationName())
                .like(StringUtils.isNotEmpty(param.getRealName()), DeviceEventDO::getRealName, param.getRealName())
                //.like(StringUtils.isNotEmpty(param.getProductName()), DeviceEventDO::getProductName, param.getProductName())
                .like(StringUtils.isNotEmpty(param.getContainerName()), DeviceEventDO::getContainerName, param.getContainerName())
                .orderByDesc(DeviceEventDO::getCreateTime));
    }

    @Override
    public List<String> searchTableField(DeviceEventParam param) {
        return cabinetRecordsMapper.searchTableField(param);
    }

    @Override
    public DeviceEventDO getByEventDataCode(String eventDataCode, Integer finishStatus) {
        return lambdaQuery().eq(DeviceEventDO::getEventDataCode, eventDataCode)
                .eq(finishStatus != null, DeviceEventDO::getFinishStatus, finishStatus)
                .one();
    }

    @Override
    public List<DeviceEventDO> listByEventDataCode(List<String> eventDataCodeList) {
        if (CollectionUtils.isEmpty(eventDataCodeList))
            return Lists.newArrayList();
        return lambdaQuery().in(DeviceEventDO::getEventDataCode, eventDataCodeList).list();
    }

    @Override
    public void updateEvent(String eventDataCode, String afterCmd) {
        lambdaUpdate().set(DeviceEventDO::getAfterCmd, afterCmd).eq(DeviceEventDO::getEventDataCode, eventDataCode).update();
    }

    @Override
    public void updateEvent(Long eventId, String afterCmd) {
        lambdaUpdate().eq(DeviceEventDO::getEventId, eventId).set(DeviceEventDO::getAfterCmd, afterCmd)
                .set(DeviceEventDO::getUpdateTime, new Date()).update();
    }

    @Override
    public Date getUpdateTime(Long eventId) {
        return lambdaQuery()
                .select(DeviceEventDO::getUpdateTime)
                .eq(DeviceEventDO::getEventId, eventId)
                .oneOpt()
                .map(DeviceEventDO::getUpdateTime)
                .orElse(null);
    }

    @Override
    public void eventFinish(Long eventId) {
        lambdaUpdate().eq(DeviceEventDO::getEventId, eventId).set(DeviceEventDO::getFinishStatus, 1)
                .set(DeviceEventDO::getUpdateTime, new Date()).update();
    }

    @Override
    public CabinetCycleDO getNewestCycle(String imei) {
        return baseMapper.getNewestCycle(imei);
    }

    @Override
    public void addStealEvent(String imei, String afterCmd) {
        baseMapper.addStealEvent(imei,afterCmd);
    }

    @Override
    public Integer selectLatestBatteryLevelByImei(String imei) {
        return baseMapper.selectLatestBatteryLevelByImei(imei);
    }

    @Override
    public String selectLastEventParamJson(String imei) {
        return baseMapper.selectLastEventParamJson(imei);
    }
}
