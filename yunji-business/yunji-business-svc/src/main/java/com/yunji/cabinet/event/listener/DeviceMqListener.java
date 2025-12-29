package com.yunji.cabinet.event.listener;

import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.yunji.cabinet.bo.CabinetCellListQueryBO;
import com.yunji.cabinet.cache.CabinetCache;
import com.yunji.cabinet.context.calculate.CabinetCalculate;
import com.yunji.cabinet.context.calculate.DeviceVersionCalculate;
import com.yunji.cabinet.device.DeviceCacheCode;
import com.yunji.cabinet.device.DeviceCommandEngine;
import com.yunji.cabinet.device.DeviceConvert;
import com.yunji.cabinet.device.DeviceInfoCache;
import com.yunji.cabinet.domain.ContainerCell;
import com.yunji.cabinet.domain.ContainerDO;
import com.yunji.cabinet.domain.UpgradeFileDO;
import com.yunji.cabinet.dto.device.DeviceCellDetailDTO;
import com.yunji.cabinet.dto.device.UpgradeCommandDTO;
import com.yunji.cabinet.enums.UpgradeTaskStatus;
import com.yunji.cabinet.service.impl.ContainerCellService;
import com.yunji.cabinet.service.impl.ContainerService;
import com.yunji.cabinet.service.impl.DeviceService;
import com.yunji.common.cache.RedisCache;
import com.yunji.common.enums.common.NoticeTypes;
import com.yunji.common.exception.device.DeviceErrorEnum;
import com.yunji.common.model.cache.CabinetCacheDTO;
import com.yunji.common.model.cache.ProductCacheDTO;
import com.yunji.common.utils.ConvertDataUtil;
import com.yunji.common.utils.JsonUtil;
import com.yunji.hygiene.entity.dto.*;
import com.yunji.product.cache.ProductCache;
import com.yunji.system.context.SystemUtil;
import com.yunji.system.service.NoticeImeiService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import javax.annotation.Resource;
import java.text.MessageFormat;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import static com.yunji.common.constant.MqConstant.*;

/**
 * @author : peter-zhu
 * @date : 2025/9/28 17:09
 * @description : TODO
 **/
@Slf4j
@Component("deviceMqListener")
public class DeviceMqListener {
    private static final long EVENT_DIFF_TIME = 10 * 60 * 1000;
    private static final String STATUS_NORMAL = "正常";
    private static final String STATUS_ABNORMAL = "异常";
    private static final String ERROR_EXCEPTION = "商品数量异常";

    @Resource
    private ContainerService cabinetService;
    @Resource
    private ContainerCellService cellService;
    @Resource
    private DeviceService deviceService;
    @Resource
    private NoticeImeiService noticeImeiService;

    // @RabbitListener(bindings = @QueueBinding(
    // value = @Queue(value = DEVICE_HYGIENE_QUEUE, durable = "true"),
    // exchange = @Exchange(value = DEVICE_EXCHANGE_NAME, type = ExchangeTypes.TOPIC),
    // key = DEVICE_HYGIENE_ROUTING
    // ))
    @RabbitListener(queues = DEVICE_HYGIENE_QUEUE)
    public void hygieneReport(HygieneInfoDTO devInfo) {
        boolean updateEvent = false, eventFinish = false;
        String imei = devInfo.getImei();
        log.info("接收到卫生报告消息，设备IMEI: {}", imei);
        log.info("报告内容: {}", JsonUtil.toJsonString(devInfo));

        if (devInfo.getEventId() != null && devInfo.getEventId() > 0) {
            Date updateTime = deviceService.getUpdateTime(devInfo.getEventId());
            updateTime = updateTime == null ? new Date() : updateTime;
            long diffTime = System.currentTimeMillis() - updateTime.getTime();
            log.debug("事件更新时间与当前时间差: {}", diffTime);
            if (diffTime < EVENT_DIFF_TIME) {
                updateEvent = true;
                if (devInfo.getLockStatus() == 1) {
                    eventFinish = true;
                    log.debug("事件已完成，锁定状态: {}", devInfo.getLockStatus());
                }
            }
        }

        CabinetCacheDTO cabinetDTO = CabinetCache.getCabinet(imei);
        if (cabinetDTO != null) {
            log.info("找到柜子信息，ContainerId: {}", cabinetDTO.getContainerId());
            List<DeviceDetailInfoDTO> infoList = devInfo.getInfoList();
            List<String> errorMsg = Lists.newArrayList();
            Map<Integer, ContainerCell> cellMap = ConvertDataUtil.getDataMap(() ->
                    cellService.search(CabinetCellListQueryBO.builder().containerId(cabinetDTO.getContainerId()).build()), ContainerCell::getOrdinal);

            for (DeviceDetailInfoDTO detailInfo : infoList) {
                Integer distance = detailInfo.getDistance();
                Integer motorStatus = detailInfo.getMotorStatus();
                boolean isInfraredNormal = !distance.equals(-1);
                boolean isMotorNormal = motorStatus.equals(1);

                String infraredMessage = isInfraredNormal ? STATUS_NORMAL : STATUS_ABNORMAL;
                String motorMessage = isMotorNormal ? STATUS_NORMAL : STATUS_ABNORMAL;

                log.debug("设备格子数据 - 红外状态: {}, 电机状态: {}", infraredMessage, motorMessage);

                int runtimeStatus = (!isInfraredNormal || !isMotorNormal) ? 0 : 1;
                if (runtimeStatus == 0) {
                    errorMsg.add(MessageFormat.format(DeviceErrorEnum.CHECKED_202513.getMessage(), detailInfo.getOrdinal(), infraredMessage, motorMessage));
                    log.warn("发现设备异常，Ordinal: {}, InfraredStatus: {}, MotorStatus: {}", detailInfo.getOrdinal(), infraredMessage, motorMessage);
                }

                ContainerCell cellPO = cellMap.get(detailInfo.getOrdinal());
                ProductCacheDTO product = ProductCache.getProduct(cellPO.getProductId());
                DeviceCellDetailDTO eventQuantity = CabinetCalculate.getEventQuantity(cellPO,
                        detailInfo.getDistance(), cabinetDTO.getTypeHeight(), product);

                DeviceConvert.setCellMsg(detailInfo, eventQuantity, cellPO);

                ContainerCell updateCell = new ContainerCell();
                updateCell.setCellId(cellPO.getCellId());
                updateCell.setDeviceQuantity(eventQuantity.getDeviceQuantity());
                updateCell.setDistance(distance);
                updateCell.setInfraredStatus(isInfraredNormal ? 0 : 1);
                log.debug("更新格子信息，CellId: {}, DeviceQuantity: {}", cellPO.getCellId(), eventQuantity.getDeviceQuantity());
                cellService.update(updateCell);
            }

            ContainerDO updateContainer = new ContainerDO();
            updateContainer.setContainerId(cabinetDTO.getContainerId());
            updateContainer.setRssi(devInfo.getRssi());
            updateContainer.setLockStatus(devInfo.getLockStatus());
            updateContainer.setRuntimeStatus(errorMsg.isEmpty() ? 1 : 0);
            updateContainer.setRuntimeError(Joiner.on(',').join(errorMsg));
            cabinetService.update(updateContainer);
            log.info("更新柜子状态，ContainerId: {}, RuntimeStatus: {}, 错误信息: {}", cabinetDTO.getContainerId(), updateContainer.getRuntimeStatus(), updateContainer.getRuntimeError());
        }

        if (updateEvent)
            deviceService.updateEvent(devInfo.getEventId(), JsonUtil.toJsonString(devInfo));
        if (eventFinish)
            deviceService.eventFinish(devInfo.getEventId());
        log.info("设备事件更新完成，EventId: {}", devInfo.getEventId());

        DeviceInfoCache.createInfo(devInfo);
        log.info("设备信息已保存到缓存，IMEI: {}", imei);
    }

    @RabbitListener(queues = DEVICE_TISSUE_QUEUE)
    public void tissueReport(WipeDeviceInfoDTO devInfo) {
        boolean updateEvent = false, eventFinish = false;
        log.info("接收到湿纸巾设备报告消息，IMEI: {}", devInfo.getImei());
        log.info("报告内容: {}", JsonUtil.toJsonString(devInfo));

        String imei = devInfo.getImei();
        if (devInfo.getEventId() != null && devInfo.getEventId() > 0) {
            Date updateTime = deviceService.getUpdateTime(devInfo.getEventId());
            updateTime = updateTime == null ? new Date() : updateTime;
            long diffTime = System.currentTimeMillis() - updateTime.getTime();
            log.debug("湿纸巾事件更新时间与当前时间差: {}", diffTime);
            if (diffTime < EVENT_DIFF_TIME) {
                updateEvent = true;
                if (devInfo.getInLimitStatus() == 1 && devInfo.getLockStatus() == 1)
                    eventFinish = true;
            }
        }

        CabinetCacheDTO cabinetDTO = CabinetCache.getCabinet(imei);
        if (cabinetDTO != null) {
            log.info("找到柜子信息，ContainerId: {}", cabinetDTO.getContainerId());
            ContainerDO updateContainer = new ContainerDO();
            Integer battleStatus = cabinetDTO.getBattleStatus();

            if (battleStatus == 1 && devInfo.getBattleLevel() <= 30) {
                updateContainer.setBattleStatus(0);
                updateContainer.setUpdateBattleTime(new Date());
                noticeImeiService.noticeImei(imei, NoticeTypes.LOW_BATTLE.getCode());
                log.warn("设备电池电量低，IMEI: {}, BattleLevel: {}", imei, devInfo.getBattleLevel());
            } else if (battleStatus == 0 && devInfo.getBattleLevel() > 30) {
                updateContainer.setBattleStatus(1);
                updateContainer.setUpdateBattleTime(new Date());
            }
            updateContainer.setBattleLevel(devInfo.getBattleLevel());
            updateContainer.setSleepStatus(devInfo.getSleepStatus());
            updateContainer.setLockStatus(devInfo.getLockStatus());
            updateContainer.setInLimitStatus(devInfo.getInLimitStatus());
            updateContainer.setOutLimitStatus(devInfo.getOutLimitStatus());
            updateContainer.setRssi(devInfo.getRssi());
            log.debug("更新容器状态，BattleStatus: {}, SleepStatus: {}", updateContainer.getBattleStatus(), updateContainer.getSleepStatus());

            ContainerCell cellPO = cellService.getCell(cabinetDTO.getContainerId(), 1);
            if (cellPO != null) {
                ProductCacheDTO product = ProductCache.getProduct(cellPO.getProductId());
                DeviceCellDetailDTO eventQuantity = CabinetCalculate.getEventQuantity(cellPO, null, cabinetDTO.getTypeHeight(), product);
                ContainerCell updateCell = new ContainerCell();
                updateCell.setDeviceQuantity(devInfo.getTissueStatus());
                devInfo.setProductQuantity(cellPO.getProductQuantity());
                cellService.update(updateCell);

                if ((devInfo.getProductQuantity() > 0 && devInfo.getTissueStatus() == 0) ||
                        (devInfo.getProductQuantity() == 0 && devInfo.getTissueStatus() == 1)) {
                    updateContainer.setRuntimeStatus(0);
                    updateContainer.setRuntimeError(ERROR_EXCEPTION);
                    noticeImeiService.noticeImei(imei, NoticeTypes.ABNORMAL_DEVICE_WARM.getCode());
                    log.warn("湿纸巾设备状态异常，IMEI: {}", imei);
                } else {
                    updateContainer.setRuntimeStatus(1);
                    updateContainer.setRuntimeError("");
                }

                DeviceConvert.setCellMsg(devInfo, eventQuantity, cellPO);
            } else
                log.error("湿纸巾报告: 找不到格子信息，ContainerId: {}", cabinetDTO.getContainerId());

            cabinetService.update(updateContainer);
        }

        if (updateEvent)
            deviceService.updateEvent(devInfo.getEventId(), JsonUtil.toJsonString(devInfo));
        if (eventFinish)
            deviceService.eventFinish(devInfo.getEventId());
        if (devInfo.getUnexpectedOpen() == 1)
            deviceService.addStealEvent(devInfo.getImei(), JsonUtil.toJsonString(devInfo));

        log.info("湿纸巾设备信息更新并保存到缓存，IMEI: {}", imei);
        DeviceInfoCache.createInfo(devInfo);
    }

    @RabbitListener(queues = DEVICE_QUEUE)
    public void deviceReport(DeviceQueueDTO dto) {
        log.info("接收到设备报告消息: {}", JsonUtil.toJsonString(dto));
        String imei = dto.getImei();

        if (dto.getOnline()) {
            RedisCache redisCache = SystemUtil.redisCache();
            List<String> imeiInfoIdKeys = redisCache.scanPattern(DeviceCacheCode.DEVICE_UPGRADE_TASK + imei + ":*");
            if (!CollectionUtils.isEmpty(imeiInfoIdKeys) && !DeviceCommandEngine.isUpGrading(imei)) {
                log.info("找到设备升级任务，IMEI: {}", imei);
                String maxImeiInfoIdKey = imeiInfoIdKeys.stream().max(Comparator.naturalOrder()).orElse(null);
                if (maxImeiInfoIdKey != null) {
                    for (String imeiInfoIdKey : imeiInfoIdKeys) {
                        if (!imeiInfoIdKey.equals(maxImeiInfoIdKey))
                            redisCache.delete(imeiInfoIdKey);
                    }
                    String replace = maxImeiInfoIdKey.replace(DeviceCacheCode.DEVICE_UPGRADE_TASK + imei + ":", "");
                    Long infoId = Long.parseLong(replace);
                    Long fileId = deviceService.getFileIdByInfoId(infoId);
                    UpgradeFileDO file = deviceService.getFile(fileId);
                    log.info("开始升级设备，IMEI: {}, 升级文件: {}", imei, JsonUtil.toJsonString(file));
                    UpgradeCommandDTO upgradeCommandDTO = new UpgradeCommandDTO(imei,
                            fileId, infoId, file.getPack(), DeviceVersionCalculate.getVersionPrefix(file.getFileCode()), file.getVersion());
                    boolean upgrade = DeviceCommandEngine.upgrade(upgradeCommandDTO);
                    if (!upgrade)
                        log.error("设备升级失败，IMEI: {}", imei);
                }
            }
            deviceService.containerOnline(imei);
        } else
            deviceService.cabinetOffline(imei);
    }

    @RabbitListener(queues = DEVICE_VERSION_QUEUE)
    public void versionReport(DeviceVersionDTO dto) {
        String imei = dto.getImei();
        String reportVersion = dto.getVersion();
        log.info("接收到版本报告消息，IMEI: {}, 版本: {}", imei, reportVersion);

        CabinetCacheDTO cabinetDTO = CabinetCache.getCabinet(imei);
        if (cabinetDTO == null) return;

        String preVersion = cabinetDTO.getVersion();
        ContainerDO update = new ContainerDO();
        update.setVersion(reportVersion);
        update.setPrevVersion(!preVersion.equals(reportVersion) ? preVersion : null);
        cabinetService.update(update);

        SystemUtil.redisCache().set(DeviceCacheCode.DEVICE_VERSION + imei, reportVersion);
        String versionPrefix = DeviceVersionCalculate.getVersionPrefix(reportVersion);
        UpgradeFileDO newest = deviceService.getCurrentVersionFile(versionPrefix);

        if (newest != null && !DeviceCommandEngine.isUpGrading(imei)) {
            if (DeviceVersionCalculate.versionCompare(reportVersion, newest.getVersion())) {
                log.info("版本更新可用，IMEI: {}, 当前版本: {}, 上报版本: {}", imei, newest.getVersion(), reportVersion);
                UpgradeCommandDTO upgradeCommandDTO = new UpgradeCommandDTO(imei,
                        newest.getFileId(), -1L, newest.getPack(), versionPrefix, newest.getVersion());
                boolean upgrade = DeviceCommandEngine.upgrade(upgradeCommandDTO);
                if (!upgrade)
                    log.error("版本升级失败，IMEI: {}, 上报版本: {}, 当前版本: {}", imei, reportVersion, newest.getVersion());
            } else
                log.info("无需版本更新，IMEI: {}, 上报版本: {}, 当前版本: {}", imei, reportVersion, newest.getVersion());
        }
    }

    @RabbitListener(queues = DEVICE_UPGRADE_QUEUE)
    public void upgradeReport(DeviceTaskDTO dto) {
        Long infoId = dto.getInfoId();
        log.info("接收到升级报告消息: {}", JsonUtil.toJsonString(dto));

        if (infoId == null || infoId <= 0)
            return;

        if (UpgradeTaskStatus.BE_FINISHED.getCode().equals(dto.getStatus())) {
            deviceService.finishTask(infoId);
            String infoKey = dto.getImei() + ":" + infoId;
            SystemUtil.redisCache().delete(DeviceCacheCode.DEVICE_UPGRADE_TASK + infoKey);
        } else if (UpgradeTaskStatus.IN_PROGRESS.getCode().equals(dto.getStatus())) {
            deviceService.startUpgrade(infoId);
        }
    }
}
