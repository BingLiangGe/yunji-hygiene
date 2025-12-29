package com.yunji.cabinet.context.engine;

import com.google.common.collect.Lists;
import com.yunji.base.cache.BaseCache;
import com.yunji.cabinet.cache.CabinetCache;
import com.yunji.cabinet.context.calculate.DeviceVersionCalculate;
import com.yunji.cabinet.device.DeviceCacheCode;
import com.yunji.cabinet.device.DeviceCommandEngine;
import com.yunji.cabinet.domain.ContainerDO;
import com.yunji.cabinet.domain.UpgradeFileDO;
import com.yunji.cabinet.domain.UpgradeInfoDO;
import com.yunji.cabinet.domain.UpgradeTaskDO;
import com.yunji.cabinet.dto.device.UpgradeCommandDTO;
import com.yunji.cabinet.enums.UpgradeTaskStatus;
import com.yunji.cabinet.service.IUpgradeFileService;
import com.yunji.cabinet.service.IUpgradeInfoService;
import com.yunji.cabinet.service.IUpgradeTaskService;
import com.yunji.common.constant.LogicCode;
import com.yunji.common.enums.common.ErrorEnum;
import com.yunji.common.utils.TimeUtils;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.system.context.SystemUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Component
@Slf4j
public class UpgradeTaskEngine {

    @Resource
    private IUpgradeInfoService upgradeInfoService;

    @Resource
    private IUpgradeTaskService upgradeTaskService;

    @Resource
    private IUpgradeFileService upgradeFileService;


    @Async
    public void createTask(UpgradeTaskDO upgradeTaskDO, List<ContainerDO> list) {
        log.info("======================创建升级任务=======================");
        List<UpgradeInfoDO> infoList = new ArrayList<>();
        for (ContainerDO cabinetDO : list) {
            UpgradeInfoDO infoDO = new UpgradeInfoDO();
            BeanUtils.clone(cabinetDO, infoDO);
            infoDO.setTaskCode(upgradeTaskDO.getTaskCode());
            infoDO.setChipType(upgradeTaskDO.getChipType());
            infoDO.setPrevVersion(cabinetDO.getVersion());
            infoDO.setVersion(upgradeTaskDO.getVersion());
            infoDO.setFileId(upgradeTaskDO.getFileId());
            infoDO.setSiteId(cabinetDO.getSiteId());
            infoDO.setSiteName(BaseCache.getSiteName(cabinetDO.getSiteId()));
            infoDO.setAgentId(cabinetDO.getAgentId());
            infoDO.setAgentName(BaseCache.getAgentName(cabinetDO.getAgentId()));
            infoDO.setTypeName(CabinetCache.getTypeName(cabinetDO.getTypeCode()));
            infoList.add(infoDO);
        }
        upgradeInfoService.saveBatch(infoList);
        // 一个就绪中 其他都是等待中
        String taskCode = upgradeTaskDO.getTaskCode();
        Assert.isTrue(upgradeTaskService.modifyStatus(taskCode, UpgradeTaskStatus.BE_READY.getCode()
                , Lists.newArrayList(UpgradeTaskStatus.TO_BE_START.getCode())), ErrorEnum.BUSINESS_712004.getText());
        Long fileId = upgradeTaskDO.getFileId();
        UpgradeFileDO fileDO = upgradeFileService.select(fileId);
        Assert.isTrue(BeanUtils.isNotNull(fileDO), ErrorEnum.BUSINESS_712005.getText());
        saveCache(infoList);
        startTask(infoList, fileDO);
    }

    private void saveCache(List<UpgradeInfoDO> infoList) {
        for (UpgradeInfoDO infoDO : infoList) {
            DeviceCommandEngine.online(infoDO.getChipImei());
        }
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            log.error(e.getMessage());
        }
        for (UpgradeInfoDO infoDO : infoList) {
            String infoKey = infoDO.getChipImei() + ":" + infoDO.getInfoId();
            SystemUtil.redisCache().set(DeviceCacheCode.DEVICE_UPGRADE_TASK + infoKey, TimeUtils.getNowDate());
        }
    }


    private void startTask(List<UpgradeInfoDO> infoList, UpgradeFileDO fileDO) {
        // 校验当前进行的taskId 是不是缓存中的taskId 不是就改为已取消
        for (UpgradeInfoDO infoDO : infoList) {
            if (!DeviceCommandEngine.isUpGrading(infoDO.getChipImei())) {
                // 如果被取消 直接不执行
                if (upgradeInfoService.checkCancel(infoDO.getInfoId())) continue;
                // 执行任务等待硬件解锁
                UpgradeCommandDTO upgrade = new UpgradeCommandDTO(infoDO.getChipImei(), fileDO.getFileId(), infoDO.getInfoId(), fileDO.getPack(),
                        DeviceVersionCalculate.getVersionPrefix(fileDO.getFileCode()), fileDO.getVersion());
                // 如果不在线或者升级失败 则进入定时任务等待执行 无需删除缓存 定时任务再去校验是否最新 需要执行定时任务
                if (!DeviceCommandEngine.upgrade(upgrade)) {
                    upgradeInfoService.modifyWhetherRetry(infoDO.getInfoId(), LogicCode.NO, Lists.newArrayList(LogicCode.YES));
                }
            }
        }
    }

    @Async
    public void retryTask(UpgradeTaskDO task, List<UpgradeInfoDO> infoList) {
        Long fileId = task.getFileId();
        UpgradeFileDO fileDO = upgradeFileService.select(fileId);
        Assert.isTrue(BeanUtils.isNotNull(fileDO), ErrorEnum.BUSINESS_712005.getText());
        startTask(infoList, fileDO);
    }
}
