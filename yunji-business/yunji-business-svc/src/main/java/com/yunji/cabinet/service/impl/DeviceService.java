package com.yunji.cabinet.service.impl;

import com.google.common.collect.Maps;
import com.yunji.cabinet.bo.CommonDeviceInfoBO;
import com.yunji.cabinet.dao.*;
import com.yunji.cabinet.device.DeviceCommandEngine;
import com.yunji.cabinet.device.factory.DeviceStrategyFactory;
import com.yunji.cabinet.domain.*;
import com.yunji.cabinet.enums.UpgradeTaskStatus;
import com.yunji.cabinet.params.DeviceEventParam;
import com.yunji.common.enums.business.OnlineStatus;
import com.yunji.common.utils.JsonUtil;
import com.yunji.common.utils.bean.BeanUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author : peter-zhu
 * @date : 2025/1/17 17:46
 * @description : TODO
 */
@Slf4j
@Service
public class DeviceService {

    @Resource
    private IDeviceEventDao deviceEventDao;

    @Resource
    private ICabinetDao cabinetDao;

    @Resource
    private IContainerCycleDao cycleRep;

    @Resource
    private IUpgradeFileDao upgradeFileDao;

    @Resource
    private IUpgradeInfoDao upgradeInfoDao;

    @Resource
    private IUpgradeTaskDao upgradeTaskDao;


    public UpgradeFileDO getFile(Long fileId) {
        return upgradeFileDao.getById(fileId);
    }

    public Long getFileIdByInfoId(Long infoId) {
        return upgradeInfoDao.getFileIdByInfoId(infoId);
    }

    @Async
    public void onlineAndWakeup(List<String> list, boolean force) {
        for (String imei : list) {
            containerOnline(imei, force);
        }
        for (String imei : list) {
            DeviceCommandEngine.online(imei);
        }
    }

    /**
     * 设备“上线并唤醒”（异步执行）
     *
     * 业务目标：
     * - 让指定 imei 的设备尽快进入“可交互/可下发指令”的状态
     * - 通常用于：工厂激活创建完成后、设备刚上线需要唤醒、设备休眠后唤醒等场景
     *
     * 执行特点：
     * - @Async：该方法会在线程池中异步执行，调用方不会阻塞等待它完成
     * - 内部顺序：先做 containerOnline(...)（本地/业务侧标记上线 & 可能下发唤醒），再做 DeviceCommandEngine.online(...)（强在线探活）
     *
     * 重要说明：
     * - 这里的 DeviceCommandEngine.online(imei) 从你之前贴的实现看，会调用 /status/{imei}
     *   而 /status/{imei} 内部会 ping 设备等待 ACK，因此这一步属于“强探活/强校验”
     *
     * @param imei  设备唯一标识（芯片 IMEI）
     * @param force 是否强制上线/强制唤醒（具体语义取决于 containerOnline 实现）
     */
    @Async
    public void onlineAndWakeup(String imei, boolean force) {

        // =========================================================
        // Step 1：业务侧“上线 + 唤醒”处理（更偏业务逻辑）
        // ---------------------------------------------------------
        // containerOnline(imei, force) 典型可能做的事情（按命名推断）：
        // - 标记设备为在线（写 DB/Redis 在线状态、刷新最后在线时间）
        // - force=true 时：即使当前状态认为在线/休眠，也强制执行一次唤醒流程
        // - 可能下发“唤醒指令/心跳指令/上报指令”让设备立即开始上报状态
        // - 可能刷新设备缓存（DeviceInfoCache）或触发状态同步
        //
        // 注意：
        // - 该方法如果内部有数据库操作，@Async 下异常默认不会抛回调用方
        // - 建议内部自行捕获异常并记录日志（不改变你当前逻辑，仅说明）
        // =========================================================
        containerOnline(imei, force);

        // =========================================================
        // Step 2：强在线探活（更偏“通信层验证”）
        // ---------------------------------------------------------
        // DeviceCommandEngine.online(imei) 从你贴的代码链路看：
        // - 会对 imei 加分布式锁（避免并发探活）
        // - 通过 HttpUtil.get 调用 DEVICE_URI + "/status/{imei}"
        // - /status/{imei} 内部会：
        //   1) ChannelManager.online(imei) 判断通道存在
        //   2) deviceCallService.ping(imei, true) 下发 ping 等待 ACK
        // - 最终返回 ack(true/false)
        //
        // 这里你没有接返回值，说明你只是“触发探活”，不关心结果；
        // 结果通常由内部日志、离线标记、缓存更新等机制体现。
        //
        // 作用：
        // - 确认设备确实在线可通信
        // - 若 ping 失败，内部可能会触发 cabinetOffline(imei) 标记离线
        // =========================================================
        DeviceCommandEngine.online(imei);
    }


    public void containerOnline(String imei) {
        containerOnline(imei, false);
    }

    /**
     * 设备/货柜上线处理（业务侧在线标记 + 后续周期/唤醒处理）
     *
     * 业务目标：
     * - 将指定 imei 对应的货柜/设备标记为“在线”
     * - 并触发后续的在线周期处理（例如：开启轮询、唤醒、刷新状态、上报调度等）
     *
     * 注意：
     * - 这里的“上线”更多是业务侧状态维护（DB/缓存），不等同于通信层真正在线（是否能收发包）
     * - 通信层强在线一般由 DeviceCommandEngine.online(...) 或 ping 探活保证
     *
     * @param imei  设备唯一标识（芯片 IMEI）
     * @param force 是否强制执行后续处理（具体语义由 handleCycle 决定：可能强制唤醒/强制刷新）
     */
    public void containerOnline(String imei, boolean force) {

        // =========================================================
        // Step 1：入参快速校验（空 imei 直接返回）
        // ---------------------------------------------------------
        // 目的：
        // - 避免 cabinetDao.containerOnline(null, ...) 引发 SQL 异常
        // - 避免把“空 imei”写入在线状态导致脏数据
        // =========================================================
        if (imei == null || imei.isEmpty())
            return;

        // =========================================================
        // Step 2：落库/更新“在线状态”
        // ---------------------------------------------------------
        // cabinetDao.containerOnline(imei, true) 的语义（按命名推断）：
        // - 根据 imei 找到对应货柜/设备记录
        // - 更新在线字段为 true（或 online_status=1）
        // - 可能同时更新 last_online_time / update_time 等字段
        //
        // 返回值 rs：
        // - 通常表示 SQL 执行结果是否成功（例如更新行数>0 -> true）
        // - 若 imei 不存在，可能返回 false（更新0行）
        //
        // 注意：
        // - 这里传入 true，说明你们用 boolean 表示在线/离线
        // - 若你们数据库字段是 int/enum，dao 内部会做转换
        // =========================================================
        boolean rs = cabinetDao.containerOnline(imei, true);

        // =========================================================
        // Step 3：记录上线处理结果日志（用于排查）
        // ---------------------------------------------------------
        // 日志字段：
        // - rs：是否更新成功
        // - imei：哪台设备
        //
        // 常见排查点：
        // - rs=false：可能 imei 不存在、SQL 条件不匹配、数据库异常等
        // =========================================================
        log.info("DeviceService cabinet online rs:{} imei:{}", rs, imei);

        // =========================================================
        // Step 4：触发“在线周期处理/在线后续动作”
        // ---------------------------------------------------------
        // handleCycle(imei, OnlineStatus.ONLINE.getCode(), force) 典型职责（按命名推断）：
        // - 根据在线状态 ONLINE 触发一系列后续动作，例如：
        //   1）启动/刷新设备轮询任务（周期拉取状态、周期 ping）
        //   2）强制唤醒设备（force=true 时，即使已有任务也重置/重新下发）
        //   3）刷新设备缓存（DeviceInfoCache）或状态快照
        //   4）更新设备心跳周期、上报周期等运行参数
        //
        // 参数说明：
        // - OnlineStatus.ONLINE.getCode()：在线状态码（如 1）
        // - force：是否强制执行（避免某些场景下被“已存在任务/已在线”短路）
        //
        // 重要点：
        // - 这里属于业务层调度逻辑，并不保证设备一定可通信
        // - 真正通信可用性仍需要 ping/ACK 或 Channel 在线判断
        // =========================================================
        handleCycle(imei, OnlineStatus.ONLINE.getCode(), force);
    }


    public void cabinetOffline(String imei) {
        cabinetOffline(imei, false);
    }

    public void cabinetOffline(String imei, boolean force) {
        boolean rs = cabinetDao.containerOnline(imei, false);
        log.info("DeviceService cabinet offline rs:{} imei:{}", rs, imei);
        handleCycle(imei, OnlineStatus.OFFLINE.getCode(), force);
    }

    /**
     * 处理设备/货柜的“周期状态记录”（Cycle）
     *
     * 业务语义（从代码推断）：
     * - 你们系统会为设备的在线/离线等状态维护一条“周期记录”（CabinetCycleDO）
     * - 当设备状态发生变化（例如 OFFLINE -> ONLINE 或 ONLINE -> OFFLINE）时：
     *   1）把上一条周期记录“结束时间”更新掉（modifyNewestCycle）
     *   2）再新增一条新的周期记录（save(cycle)）
     *
     * 这样做的好处：
     * - 运营能统计设备在线时长/离线时长
     * - 能追溯某个 imei 在某段时间内处于什么状态
     * - 能作为“设备心跳/探活”治理与报表分析的基础数据
     *
     * @param imei   设备唯一标识（芯片 IMEI）
     * @param status 状态码（例如 OnlineStatus.ONLINE.getCode() / OFFLINE.getCode()）
     * @param force  是否强制刷新周期：
     *               - true：即使状态没变，也会把上一条周期结束并新建一条
     *               - false：只有状态变化时才切换周期
     */
    private void handleCycle(String imei, Integer status, boolean force) {

        // =========================================================
        // Step 1：统一取当前时间（本次周期切换时间点）
        // ---------------------------------------------------------
        // date 会被用作：
        // - 新周期的 createTime / startTime
        // - 旧周期的结束时间（modifyNewestCycle）
        // =========================================================
        Date date = new Date();

        // =========================================================
        // Step 2：根据 imei 查询货柜/设备实体（用于拿 containerId）
        // ---------------------------------------------------------
        // cabinetDao.getByImei(imei) 典型语义：
        // - 用 imei 找到对应的 ContainerDO（货柜记录）
        // - containerId 是后续写 CabinetCycleDO 必须要关联的主键
        //
        // 如果 container 为 null：
        // - 说明 imei 在系统中还没有对应货柜（可能未创建/数据异常）
        // - 本方法直接跳过，不写周期记录（避免脏数据）
        // =========================================================
        ContainerDO container = cabinetDao.getByImei(imei);

        // =========================================================
        // Step 3：只有存在货柜记录才处理周期
        // =========================================================
        if (container != null) {

            // =========================================================
            // Step 4：查询该设备最近一条“周期记录”（最新周期）
            // ---------------------------------------------------------
            // deviceEventDao.getNewestCycle(imei) 典型语义：
            // - 按 imei 查 cycle 表中最新的一条记录（可能按 create_time/start_time 倒序）
            //
            // newestCycle 的意义：
            // - 如果存在：说明之前已经有周期在记录，需要考虑是否要结束上一周期并创建新周期
            // - 如果不存在：说明这是第一次记录该设备周期，直接插入新周期
            // =========================================================
            CabinetCycleDO newestCycle = deviceEventDao.getNewestCycle(imei);

            // =========================================================
            // Step 5：调试日志（打印最新周期）
            // ---------------------------------------------------------
            // 注意：debug 级别通常线上关闭，但排障时非常有用
            // =========================================================
            log.debug("DeviceService cabinet newestCycle {}", JsonUtil.toJsonString(newestCycle));

            // =========================================================
            // Step 6：构建“新周期记录”对象 cycle
            // ---------------------------------------------------------
            // cycle 字段解释（按字段名推断）：
            // - containerId：关联的货柜ID
            // - cycleType：周期类型/状态码（ONLINE/OFFLINE/可能还有 SLEEP 等）
            // - createTime：记录创建时间
            // - chipImei：设备IMEI
            // - startTime：本周期开始时间（与 createTime 一致）
            // =========================================================
            CabinetCycleDO cycle = new CabinetCycleDO();
            cycle.setContainerId(container.getContainerId());
            cycle.setCycleType(status);
            cycle.setCreateTime(date);
            cycle.setChipImei(imei);
            cycle.setStartTime(date);

            // =========================================================
            // Step 7：如果存在上一条周期 newestCycle，则判断是否需要“切换周期”
            // =========================================================
            if (newestCycle != null) {

                // ---------------------------------------------------------
                // 7.1 打印 newestCycle（用于排查：上一周期是什么状态、什么时候开始）
                // ---------------------------------------------------------
                log.debug("DeviceService cabinet modifyNewestCycle {}", JsonUtil.toJsonString(newestCycle));

                // ---------------------------------------------------------
                // 7.2 周期切换条件
                // ---------------------------------------------------------
                // force == true：
                // - 强制切周期（即使 status 与 newestCycle.cycleType 相同）
                // - 常见场景：
                //   - 你希望把在线周期“按天/按班次”切段统计
                //   - 或者设备在线上报异常，需要重置周期
                //
                // status != newestCycle.cycleType：
                // - 状态发生变化（比如 OFFLINE -> ONLINE）
                // - 必须结束上一周期，并开启新周期
                // ---------------------------------------------------------
                if (force || !status.equals(newestCycle.getCycleType())) {

                    // =====================================================
                    // Step 8：结束上一条周期（写入结束时间/更新时间）
                    // -----------------------------------------------------
                    // cycleRep.modifyNewestCycle(newestCycle.getId(), date) 典型语义：
                    // - 把 newestCycle 对应记录的 endTime（或 updateTime）更新为 date
                    // - 代表：上一周期在此刻结束
                    // =====================================================
                    cycleRep.modifyNewestCycle(newestCycle.getId(), date);

                    // =====================================================
                    // Step 9：保存新周期
                    // -----------------------------------------------------
                    // cycleRep.save(cycle)：
                    // - 插入一条新的周期记录（startTime=date）
                    // - 表示新的状态周期从现在开始
                    // =====================================================
                    cycleRep.save(cycle);
                }

                // ---------------------------------------------------------
                // else 分支（不满足切换条件）
                // ---------------------------------------------------------
                // - force=false 且 status == newestCycle.cycleType
                // - 表示状态没变，也不强制切换
                // - 那么就什么都不做：保持当前周期继续进行
                // ---------------------------------------------------------

            } else {

                // =========================================================
                // Step 10：没有任何历史周期（newestCycle == null）
                // ---------------------------------------------------------
                // 说明：
                // - 这是该 imei 第一次写周期记录
                // - 直接插入一条新周期即可，不需要结束上一周期
                // =========================================================
                log.debug("DeviceService cabinet save cycle {}", JsonUtil.toJsonString(cycle));
                cycleRep.save(cycle);
            }
        }

        // =========================================================
        // Step 11：container == null 的情况
        // ---------------------------------------------------------
        // - imei 没对应的货柜数据
        // - 本方法直接忽略，不写周期记录
        // - 如果你们希望排查这种情况，可以加 warn 日志（当前代码没有）
        // =========================================================
    }

    public List<DeviceEventDO> search(DeviceEventParam param) {
        return deviceEventDao.search(param);
    }

    public CommonDeviceInfoBO getDeviceInfoBO(String eventDataCode) {
        return getDeviceInfoBO(eventDataCode, null);
    }

    public CommonDeviceInfoBO getDeviceInfoBO(String eventDataCode, Integer finishStatus) {
        DeviceEventDO data = deviceEventDao.getByEventDataCode(eventDataCode, finishStatus);
        if (BeanUtils.isNull(data)) return null;
        return DeviceCommandEngine.getDeviceInfo(data, data.getContainerType());
    }

    public Map<String, CommonDeviceInfoBO> getDeviceInfoBOMap(List<String> eventDataCodeList) {
        List<DeviceEventDO> dataList = deviceEventDao.listByEventDataCode(eventDataCodeList);
        Map<String, CommonDeviceInfoBO> maps = Maps.newHashMap();
        for (DeviceEventDO dto : dataList) {
            maps.put(dto.getEventDataCode(), DeviceStrategyFactory.getStrategy(dto.getContainerType()).getDeviceInfo(dto));
        }
        return maps;
    }

    public boolean createEvent(DeviceEventDO records) {
        return deviceEventDao.save(records);
    }

    public List<String> searchTableField(DeviceEventParam param) {
        return deviceEventDao.searchTableField(param);
    }

    public DeviceEventDO getEventById(Long eventId) {
        return deviceEventDao.getById(eventId);
    }

    public void updateEvent(String eventDataCode, String afterCmd) {
        deviceEventDao.updateEvent(eventDataCode, afterCmd);
    }

    public void updateEvent(Long eventId, String afterCmd) {
        deviceEventDao.updateEvent(eventId, afterCmd);
    }

    public Date getUpdateTime(Long eventId) {
        return deviceEventDao.getUpdateTime(eventId);
    }

    public void eventFinish(Long eventId) {
        deviceEventDao.eventFinish(eventId);
    }

    public UpgradeFileDO getCurrentVersionFile(String versionPrefix) {
        return upgradeFileDao.getCurrentVersionFile(versionPrefix);
    }

    public void addStealEvent(String imei, String afterCmd) {
        deviceEventDao.addStealEvent(imei,afterCmd);
    }

    public void finishTask(Long infoId) {
        UpgradeInfoDO upgradeInfoDO = new UpgradeInfoDO();
        upgradeInfoDO.setInfoId(infoId);
        upgradeInfoDO.setCloseTime(new Date());
        upgradeInfoDO.setInfoStatus(UpgradeTaskStatus.BE_FINISHED.getCode());
        upgradeInfoDao.updateById(upgradeInfoDO);
        upgradeTaskDao.finishTask(infoId);
    }

    public void startUpgrade(Long infoId) {
        UpgradeInfoDO upgradeInfoDO = new UpgradeInfoDO();
        upgradeInfoDO.setInfoId(infoId);
        upgradeInfoDO.setStartTime(new Date());
        upgradeInfoDO.setInfoStatus(UpgradeTaskStatus.IN_PROGRESS.getCode());
        upgradeInfoDao.updateById(upgradeInfoDO);
        upgradeTaskDao.startUpgrade(infoId);
    }

    public Integer selectLatestBatteryLevelByImei(String imei) {
        return deviceEventDao.selectLatestBatteryLevelByImei(imei);
    }
    public String selectLastEventParamJson(String imei) {
        return deviceEventDao.selectLastEventParamJson(imei);
    }

}
