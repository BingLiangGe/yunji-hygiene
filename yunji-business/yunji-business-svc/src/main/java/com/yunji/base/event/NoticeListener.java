package com.yunji.base.event;

import com.google.common.collect.Lists;
import com.google.common.eventbus.Subscribe;
import com.yunji.base.cache.BaseCache;
import com.yunji.base.service.BelongService;
import com.yunji.base.service.StaffService;
import com.yunji.cabinet.bo.CabinetCellListQueryBO;
import com.yunji.cabinet.cache.CabinetCache;
import com.yunji.cabinet.domain.ContainerCell;
import com.yunji.cabinet.domain.ContainerDO;
import com.yunji.cabinet.service.impl.ContainerCellService;
import com.yunji.cabinet.service.impl.ContainerService;
import com.yunji.common.enums.common.MessageTypes;
import com.yunji.common.enums.common.NoticeTypes;
import com.yunji.common.enums.common.UserType;
import com.yunji.common.event.notice.*;
import com.yunji.common.model.cache.CabinetCacheDTO;
import com.yunji.common.model.cache.ProductCacheDTO;
import com.yunji.common.model.domain.BelongDO;
import com.yunji.common.model.domain.NoticeDO;
import com.yunji.common.model.domain.NoticeUserDO;
import com.yunji.common.model.domain.StaffDO;
import com.yunji.common.model.dto.*;
import com.yunji.common.model.enums.LoginClientTypeEnum;
import com.yunji.common.utils.ConvertDataUtil;
import com.yunji.common.utils.JsonUtil;
import com.yunji.common.utils.StringUtils;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.order.service.OrderService;
import com.yunji.product.cache.ProductCache;
import com.yunji.product.service.IProductAgentService;
import com.yunji.system.service.NoticeService;
import com.yunji.system.service.NoticeUserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.yunji.common.enums.common.NoticeTypes.*;

/**
 * 消息监听器，负责接收不同的事件并生成相应的通知。
 */
@Slf4j
@Component
public class NoticeListener implements GuavaListener {

    @Resource
    ContainerCellService cabinetCellService;  // 依赖的柜子格子服务

    @Resource
    ContainerService cabinetService;  // 依赖的柜子服务

    @Resource
    StaffService staffService;  // 依赖的员工服务

    @Resource
    NoticeService noticeService;  // 依赖的通知服务

    @Resource
    NoticeUserService noticeUserService;  // 依赖的通知用户服务

    @Resource
    BelongService belongService;  // 依赖的归属服务

    @Resource
    OrderService orderService;  // 依赖的订单服务

    @Resource
    IProductAgentService productAgentService;  // 依赖的产品代理服务

//    /**
//     * 低电量通知事件
//     * 该方法会监听低电量事件，针对每个IMEI，发送低电量通知
//     */
//    @Subscribe
//    public void LowBattleNoticeEvent(LowBattleNoticeEvent event) {
//        // 获取IMSI列表，遍历每个IMEI并发送低电量通知
//        List<String> imeiList = event.getImeiList();
//
//        for (String imei : imeiList) {
//            // 从缓存中获取货柜信息
//            CabinetCacheDTO cabinet = CabinetCache.getCabinet(imei);
//            Long belongId = cabinet.getBelongId();
//            if (belongId == null) {
//                continue;  // 如果没有找到belongId，则跳过该货柜
//            }
//            // 获取站点名称
//            String siteName = BaseCache.getSiteName(cabinet.getSiteId());
//            // 创建低电量通知DTO对象
//            LowBattleDTO lowBattleDTO = new LowBattleDTO();
//            lowBattleDTO.setNoticeType(LOW_BATTLE.getText());  // 设置通知类型
//            lowBattleDTO.setNoticeTitle(LOW_BATTLE.getTitle());  // 设置通知标题
//
//            lowBattleDTO.setNoticeContent(StringUtils.format(LOW_BATTLE.getTemplate(), siteName, cabinet.getContainerName()));  // 设置通知内容
//
//            // 分发通知，调用dispenseNotice方法，发送通知给目标用户
//            dispenseNotice(LOW_BATTLE.getCode(), JsonUtil.toJsonString(lowBattleDTO), LoginClientTypeEnum.SYSTEM_APP.name(), belongId);
//        }
//    }

    /**
     * 低电量通知事件
     * 该方法会监听低电量事件，针对每个IMEI，发送低电量通知
     */
    @Subscribe
    public void LowBattleNoticeEvent(LowBattleNoticeEvent event) {

        List<String> imeiList = event.getImeiList();
        if (imeiList == null || imeiList.isEmpty()) {
            log.warn("【低电提醒】收到事件，但 imeiList 为空，event={}", event);
            return;
        }

        for (String imei : imeiList) {

            // 1）从缓存中获取货柜信息
            CabinetCacheDTO cabinet = CabinetCache.getCabinet(imei);
            if (cabinet == null) {
                log.warn("【低电提醒】CabinetCache.getCabinet 为空，imei={}", imei);
                continue;
            }

            Long belongId = cabinet.getBelongId();
            if (belongId == null) {
                log.warn("【低电提醒】belongId 为空，跳过。imei={}, cabinet={}", imei, cabinet);
                continue;
            }

            // 2）你要写进 JSON 的字段：从 cabinet 缓存拿
            String chipImei = cabinet.getChipImei();

            Long siteId = cabinet.getSiteId();
            String siteName = cabinet.getSiteName();
            if (siteName == null || siteName.trim().isEmpty()) {
                siteName = BaseCache.getSiteName(siteId); // 兜底
            }

            Long locationId = cabinet.getLocationId();
            String locationName = cabinet.getLocationName();
            if (locationName == null || locationName.trim().isEmpty()) {
                locationName = BaseCache.getSiteLocationName(locationId); // 兜底
            }

            Long containerId = cabinet.getContainerId();
            String containerName = cabinet.getContainerName();

            // 3）原来的文案内容（你之前只写了这个）
            String noticeContent = StringUtils.format(
                    LOW_BATTLE.getTemplate(),
                    siteName,
                    containerName
            );

            // 4）构建 DTO：除了 noticeType/title/content 外，把 7 个字段 set 进去
            LowBattleDTO lowBattleDTO = new LowBattleDTO();
            lowBattleDTO.setNoticeType(LOW_BATTLE.getText());
            lowBattleDTO.setNoticeTitle(LOW_BATTLE.getTitle());
            lowBattleDTO.setNoticeContent(noticeContent);

            // 重点：写入你要的字段（最后就会进 JSON）
            lowBattleDTO.setChipImei(chipImei);
            lowBattleDTO.setSiteId(siteId);
            lowBattleDTO.setSiteName(siteName);
            lowBattleDTO.setLocationId(locationId);
            lowBattleDTO.setLocationName(locationName);
            lowBattleDTO.setContainerId(containerId);
            lowBattleDTO.setContainerName(containerName);

            // 5）序列化并落库
            String json = JsonUtil.toJsonString(lowBattleDTO);
            log.info("【低电提醒】准备写入 notice_content，imei={}, belongId={}, json={}", imei, belongId, json);
            dispenseNotice(
                    LOW_BATTLE.getCode(),
                    json,
                    LoginClientTypeEnum.SYSTEM_APP.name(),
                    belongId
            );
        }
    }


//    /**
//     * 红外报警通知事件
//     * 该方法会监听红外报警事件，针对每个IMEI，发送红外报警通知
//     */
//    @Subscribe
//    public void InfraredWarmNoticeEvent(InfraredWarmNoticeEvent event) {
//        List<String> imeiList = event.getImeiList();
//
//        for (String imei : imeiList) {
//            // 获取货柜信息
//            CabinetCacheDTO cabinet = CabinetCache.getCabinet(imei);
//            Long belongId = cabinet.getBelongId();
//            if (belongId == null) {
//                continue;  // 如果没有找到belongId，则跳过该货柜
//            }
//            String siteName = BaseCache.getSiteName(cabinet.getSiteId());
//            // 创建红外报警通知DTO对象
//            LowBattleDTO lowBattleDTO = new LowBattleDTO();
//            lowBattleDTO.setNoticeType(ABNORMAL_DEVICE_WARM.getText());  // 设置通知类型
//            lowBattleDTO.setNoticeTitle(ABNORMAL_DEVICE_WARM.getTitle());  // 设置通知标题
//            lowBattleDTO.setNoticeContent(StringUtils.format(ABNORMAL_DEVICE_WARM.getTemplate(), siteName, cabinet.getContainerName(), cabinet.getRuntimeError()));  // 设置通知内容
//
//            // 分发通知，调用dispenseNotice方法，发送通知给目标用户
//            dispenseNotice(ABNORMAL_DEVICE_WARM.getCode(), JsonUtil.toJsonString(lowBattleDTO), LoginClientTypeEnum.SYSTEM_APP.name(), belongId);
//        }
//    }

    /**
     * 红外报警通知事件
     * 该方法会监听红外报警事件，针对每个IMEI，发送红外报警通知
     */
    @Subscribe
    public void InfraredWarmNoticeEvent(InfraredWarmNoticeEvent event) {

        List<String> imeiList = (event == null) ? null : event.getImeiList();
        if (imeiList == null || imeiList.isEmpty()) {
            log.warn("【红外报警】收到事件，但 imeiList 为空，event={}", event);
            return;
        }

        for (String imei : imeiList) {

            // 1）从缓存中获取货柜信息
            CabinetCacheDTO cabinet = CabinetCache.getCabinet(imei);
            if (cabinet == null) {
                log.warn("【红外报警】CabinetCache.getCabinet 为空，imei={}", imei);
                continue;
            }

            Long belongId = cabinet.getBelongId();
            if (belongId == null) {
                log.warn("【红外报警】belongId 为空，跳过。imei={}, cabinet={}", imei, cabinet);
                continue;
            }

            // 2）你要写进 JSON 的字段：从 cabinet 缓存拿（必要时兜底 BaseCache）
            String chipImei = cabinet.getChipImei();

            Long siteId = cabinet.getSiteId();
            String siteName = cabinet.getSiteName();
            if (siteName == null || siteName.trim().isEmpty()) {
                siteName = BaseCache.getSiteName(siteId);
            }

            Long locationId = cabinet.getLocationId();
            String locationName = cabinet.getLocationName();
            if (locationName == null || locationName.trim().isEmpty()) {
                locationName = BaseCache.getSiteLocationName(locationId);
            }

            Long containerId = cabinet.getContainerId();
            String containerName = cabinet.getContainerName();

            // 3）原来的文案内容（保持不变）
            String runtimeError = cabinet.getRuntimeError();
            String noticeContent = StringUtils.format(
                    ABNORMAL_DEVICE_WARM.getTemplate(),
                    siteName,
                    containerName,
                    runtimeError
            );

            // 4）构建 DTO：把 7 个字段写进去（最终会进 notice_content 的 JSON）
            LowBattleDTO dto = new LowBattleDTO();
            dto.setNoticeType(ABNORMAL_DEVICE_WARM.getText());
            dto.setNoticeTitle(ABNORMAL_DEVICE_WARM.getTitle());
            dto.setNoticeContent(noticeContent);

            dto.setChipImei(chipImei);
            dto.setSiteId(siteId);
            dto.setSiteName(siteName);
            dto.setLocationId(locationId);
            dto.setLocationName(locationName);
            dto.setContainerId(containerId);
            dto.setContainerName(containerName);

            // 5）序列化并落库
            String json = JsonUtil.toJsonString(dto);
            log.info("【红外报警】准备写入 notice_content，imei={}, belongId={}, runtimeError={}, json={}",
                    imei, belongId, runtimeError, json);

            dispenseNotice(
                    ABNORMAL_DEVICE_WARM.getCode(),
                    json,
                    LoginClientTypeEnum.SYSTEM_APP.name(),
                    belongId
            );
        }
    }


    /**
     * 库存预警通知事件
     * 该方法会监听库存预警事件，生成库存预警通知并发送
     */
    @Subscribe
    public void StockWarmNoticeEvent(StockWarmNoticeEvent event) {
        Long productId = event.getProductId();
        LoginInfo loginInfo = event.getLoginInfo();
        // 创建库存预警通知DTO对象
        StockWarmDTO stockWarmDTO = new StockWarmDTO();
        stockWarmDTO.setNoticeType(STOCK_WARM.getText());  // 设置通知类型
        stockWarmDTO.setNoticeTitle(STOCK_WARM.getTitle());  // 设置通知标题
        stockWarmDTO.setNoticeContent(StringUtils.format(NoticeTypes.STOCK_WARM.getTemplate(), BaseCache.getBelongName(loginInfo.getBelongId()), ProductCache.getProductName(productId)));  // 设置通知内容

        // 分发通知，调用dispenseNotice方法，发送通知给目标用户
        dispenseNotice(STOCK_WARM.getCode(), JsonUtil.toJsonString(stockWarmDTO), loginInfo.getLoginMethod().name(), loginInfo.getBelongId());
    }



//    /**
//     * 无货通知事件
//     * 该方法会监听无货事件，并发送无货通知
//     */
//    @Subscribe
//    public void NoCargoNoticeEvent(NoCargoNoticeEvent event) {
//        Long containerId = event.getContainerId();
//
//        // 获取容器信息
//        ContainerDO cabinet = cabinetService.getById(containerId);
//
//        // 创建无货通知DTO对象
//        NoCargoDTO noCargoDTO = new NoCargoDTO();
//        noCargoDTO.setNoticeType(NO_CARGO.getText());  // 设置通知类型
//        noCargoDTO.setNoticeTitle(NO_CARGO.getTitle());  // 设置通知标题
//        noCargoDTO.setNoticeContent(StringUtils.format(NO_CARGO.getTemplate(), BaseCache.getSiteName(cabinet.getSiteId()), cabinet.getContainerName()));  // 设置通知内容
//
//        // 分发通知，调用dispenseNotice方法，发送通知给目标用户
//        dispenseNotice(NO_CARGO.getCode(), JsonUtil.toJsonString(noCargoDTO), LoginClientTypeEnum.CUSTOMER_APP.name(), cabinet.getBelongId());
//    }

    /**
     * 无货通知事件
     * 该方法会监听无货事件，并发送无货通知
     */
    @Subscribe
    public void NoCargoNoticeEvent(NoCargoNoticeEvent event) {

        Long containerId = event.getContainerId();
        if (containerId == null) {
            log.warn("【无货提醒】收到事件，但 containerId 为空，event={}", event);
            return;
        }

        // 1) 获取容器信息
        ContainerDO cabinet = cabinetService.getById(containerId);
        if (cabinet == null) {
            log.warn("【无货提醒】container 不存在，containerId={}", containerId);
            return;
        }

        Long belongId = cabinet.getBelongId();
        if (belongId == null) {
            log.warn("【无货提醒】belongId 为空，containerId={}, cabinet={}", containerId, cabinet);
            return;
        }

        // 2) 组装你要写进 JSON 的字段
        String chipImei = cabinet.getChipImei();

        Long siteId = cabinet.getSiteId();
        String siteName = BaseCache.getSiteName(siteId);

        Long locationId = cabinet.getLocationId();
        String locationName = BaseCache.getSiteLocationName(locationId);

        String containerName = cabinet.getContainerName();

        // 3) 原有文案
        String noticeContent = StringUtils.format(
                NO_CARGO.getTemplate(),
                siteName,
                containerName
        );

        // 4) 构建 DTO（重点：写入结构化字段）
        NoCargoDTO noCargoDTO = new NoCargoDTO();
        noCargoDTO.setNoticeType(NO_CARGO.getText());
        noCargoDTO.setNoticeTitle(NO_CARGO.getTitle());
        noCargoDTO.setNoticeContent(noticeContent);

        noCargoDTO.setChipImei(chipImei);
        noCargoDTO.setSiteId(siteId);
        noCargoDTO.setSiteName(siteName);
        noCargoDTO.setLocationId(locationId);
        noCargoDTO.setLocationName(locationName);
        noCargoDTO.setContainerId(containerId);
        noCargoDTO.setContainerName(containerName);

        // 5) 序列化并落库
        String json = JsonUtil.toJsonString(noCargoDTO);
        log.info("【无货提醒】准备写入 notice_content，containerId={}, belongId={}, json={}", containerId, belongId, json);

        dispenseNotice(
                NO_CARGO.getCode(),
                json,
                LoginClientTypeEnum.CUSTOMER_APP.name(),
                belongId
        );
    }


//    /**
//     * 缺货通知事件
//     * 该方法会监听缺货事件，并发送缺货通知
//     */
//    @Subscribe
//    public void LackCargoNoticeEvent(LackCargoNoticeEvent event) {
//        Long containerId = event.getContainerId();
//
//        // 获取容器信息
//        ContainerDO cabinet = cabinetService.getById(containerId);
//
//        // 创建缺货通知DTO对象
//        LackCargoDTO lackCargoDTO = new LackCargoDTO();
//        lackCargoDTO.setNoticeType(LACK_CARGO.getText());  // 设置通知类型
//        lackCargoDTO.setNoticeTitle(LACK_CARGO.getTitle());  // 设置通知标题
//        lackCargoDTO.setNoticeContent(StringUtils.format(LACK_CARGO.getTemplate(), BaseCache.getSiteName(cabinet.getSiteId()), cabinet.getContainerName()));  // 设置通知内容
//
//        // 分发通知，调用dispenseNotice方法，发送通知给目标用户
//        dispenseNotice(LACK_CARGO.getCode(), JsonUtil.toJsonString(lackCargoDTO), LoginClientTypeEnum.CUSTOMER_APP.name(), cabinet.getBelongId());
//    }

    /**
     * 缺货通知事件
     * 该方法会监听缺货事件，并发送缺货通知
     */
    @Subscribe
    public void LackCargoNoticeEvent(LackCargoNoticeEvent event) {

        Long containerId = event.getContainerId();
        if (containerId == null) {
            log.warn("【缺货提醒】收到事件，但 containerId 为空，event={}", event);
            return;
        }

        // 1) 获取容器信息
        ContainerDO cabinet = cabinetService.getById(containerId);
        if (cabinet == null) {
            log.warn("【缺货提醒】container 不存在，containerId={}", containerId);
            return;
        }

        Long belongId = cabinet.getBelongId();
        if (belongId == null) {
            log.warn("【缺货提醒】belongId 为空，containerId={}, cabinet={}", containerId, cabinet);
            return;
        }

        // 2) 组装要写进 JSON 的字段
        String chipImei = cabinet.getChipImei();

        Long siteId = cabinet.getSiteId();
        String siteName = BaseCache.getSiteName(siteId);

        Long locationId = cabinet.getLocationId();
        String locationName = BaseCache.getSiteLocationName(locationId);

        String containerName = cabinet.getContainerName();

        // 3) 原有代码
        String noticeContent = StringUtils.format(
                LACK_CARGO.getTemplate(),
                siteName,
                containerName
        );

        // 4) 构建 DTO：补齐结构化字段
        LackCargoDTO lackCargoDTO = new LackCargoDTO();
        lackCargoDTO.setNoticeType(LACK_CARGO.getText());
        lackCargoDTO.setNoticeTitle(LACK_CARGO.getTitle());
        lackCargoDTO.setNoticeContent(noticeContent);

        lackCargoDTO.setChipImei(chipImei);
        lackCargoDTO.setSiteId(siteId);
        lackCargoDTO.setSiteName(siteName);
        lackCargoDTO.setLocationId(locationId);
        lackCargoDTO.setLocationName(locationName);
        lackCargoDTO.setContainerId(containerId);
        lackCargoDTO.setContainerName(containerName);

        // 5) 序列化并落库
        String json = JsonUtil.toJsonString(lackCargoDTO);
        log.info("【缺货提醒】准备写入 notice_content，containerId={}, belongId={}, json={}", containerId, belongId, json);

        dispenseNotice(
                LACK_CARGO.getCode(),
                json,
                LoginClientTypeEnum.CUSTOMER_APP.name(),
                belongId
        );
    }



    /**
     * 超时货物通知事件
     * 该方法会监听超时货物事件，并发送超时货物通知
     */
    @Subscribe
    public void TimeoutCargoNoticeEvent(TimeoutCargoNoticeEvent event) {
        Long siteId = event.getSiteId();
        Long containerId = event.getContainerId();
        ContainerDO cabinet = cabinetService.getById(containerId);
        String containerName = cabinet.getContainerName();
        TimeoutCargoDTO timeoutCargoDTO = new TimeoutCargoDTO();
        // 获取容器格子信息
        List<ContainerCell> cells = cabinetCellService.search(CabinetCellListQueryBO.builder().containerId(containerId).build());
        List<NoticeDataCellDTO> cellList = new ArrayList<>();
        // 填充每个格子的信息
        for (ContainerCell cell : cells) {
            NoticeDataCellDTO cellDTO = new NoticeDataCellDTO();
            BeanUtils.clone(cell, cellDTO);  // 克隆容器格子信息
            cellDTO.setProductQuantity(0);  // 设置商品数量为0
            ProductCacheDTO product = ProductCache.getProduct(cell.getProductId());  // 获取商品缓存信息
            cellDTO.setAlbumPics(product.getAlbumPics());  // 设置商品相册
            cellDTO.setProductName(ProductCache.getProductName(cell.getProductId()));  // 设置商品名称
            cellDTO.setPrice(product.getPrice());  // 设置商品价格
            cellDTO.setDiscountPrice(product.getDiscountPrice());  // 设置商品折扣价
            cellList.add(cellDTO);  // 将商品格子信息添加到列表
        }
        timeoutCargoDTO.setChipImei(cabinet.getChipImei());
        timeoutCargoDTO.setContainerId(containerId);
        timeoutCargoDTO.setContainerName(cabinet.getContainerName());
        timeoutCargoDTO.setSiteId(siteId);
        timeoutCargoDTO.setSiteName(BaseCache.getSiteName(siteId));
        timeoutCargoDTO.setLocationId(cabinet.getLocationId());
        timeoutCargoDTO.setLocationName(BaseCache.getSiteLocationName(cabinet.getLocationId()));
        timeoutCargoDTO.setCellList(cellList);
        timeoutCargoDTO.setAlterCellNums(0);  // 设置格子数量为0
        timeoutCargoDTO.setNoticeType(TIMEOUT_CARGO.getText());  // 设置通知类型
        timeoutCargoDTO.setNoticeTitle(TIMEOUT_CARGO.getTitle());  // 设置通知标题
        timeoutCargoDTO.setNoticeContent(StringUtils.format(TIMEOUT_CARGO.getTemplate(), BaseCache.getSiteName(siteId), containerName));  // 设置通知内容

        String json = JsonUtil.toJsonString(timeoutCargoDTO);
        log.info("【超时提醒】准备写入 notice_content，siteId={}, containerId={}, json={}", siteId, containerId, json);
        // 分发通知，调用dispenseNotice方法，发送通知给目标用户
        dispenseNotice(TIMEOUT_CARGO.getCode(), JsonUtil.toJsonString(timeoutCargoDTO), LoginClientTypeEnum.SYSTEM_APP.name(), BaseCache.getBelongBySiteId(siteId).getBelongId());
    }

    /**
     * 分发通知
     *
     * @param noticeType 消息类型
     * @param content    消息内容
     * @param loginType  消息发送者类型
     * @param belongId   接收者的belongId
     */
    private void dispenseNotice(Integer noticeType, String content, String loginType, Long belongId) {
        Long noticeId = noticeService.save(new NoticeDO(MessageTypes.NOTICE.getCode(), noticeType, NoticeTypes.getTitle(noticeType), content, loginType));
        ArrayList<NoticeUserDO> list = new ArrayList<>();
        // 获取可以阅读此通知的用户类型
        List<String> readRangeTypes = NoticeTypes.getReadRangeTypes(noticeType);
        Map<String, List<Long>> map = handleUserId(belongId);
        // 根据用户类型分发通知
        for (String readRangeType : readRangeTypes) {
            if (UserType.PLATE.getCode().equals(readRangeType)) {
                NoticeUserDO noticeUserDO = new NoticeUserDO(readRangeType, 1L, noticeId);
                list.add(noticeUserDO);
            } else if (UserType.AGENT.getCode().equals(readRangeType)) {
                List<Long> agentIds = map.containsKey(UserType.AGENT.getCode()) ? map.get(UserType.AGENT.getCode()) : new ArrayList<>();
                for (Long agentId : agentIds) {
                    NoticeUserDO noticeUserDO = new NoticeUserDO(readRangeType, agentId, noticeId);
                    list.add(noticeUserDO);
                }
            } else if (UserType.SITE.getCode().equals(readRangeType)) {
                List<Long> siteIds = map.containsKey(UserType.SITE.getCode()) ? map.get(UserType.SITE.getCode()) : new ArrayList<>();
                for (Long siteId : siteIds) {
                    NoticeUserDO noticeUserDO = new NoticeUserDO(readRangeType, siteId, noticeId);
                    list.add(noticeUserDO);
                }
            } else if (UserType.STAFF.getCode().equals(readRangeType)) {
                List<Long> staffIds = map.containsKey(UserType.STAFF.getCode()) ? map.get(UserType.STAFF.getCode()) : new ArrayList<>();
                for (Long staffId : staffIds) {
                    NoticeUserDO noticeUserDO = new NoticeUserDO(readRangeType, staffId, noticeId);
                    list.add(noticeUserDO);
                }
            }
        }
        // 批量保存通知接收信息
        noticeUserService.saveBatch(list);
    }

    /**
     * 处理用户ID，根据belongId获取对应用户
     */
    private Map<String, List<Long>> handleUserId(Long belongId) {
        Map<String, List<Long>> map = new HashMap<>();
        BelongDO belong = BaseCache.getBelong(belongId);

        // 获取站点的所有belong对象
        List<BelongDO> siteBelongs = belongService.listByPid(UserType.SITE.getCode(), belong.getParentId());
        BelongDO agentBelong = BaseCache.getBelong(belong.getParentId());

        // 根据belong类型处理不同的用户ID
        List<Long> staffIds = new ArrayList<>();
        if (UserType.SITE.getCode().equals(belong.getBelongType())) {
            Long siteId = belong.getSiteId();
            staffIds = ConvertDataUtil.list2FieldList(staffService.listByManagerId(siteId), StaffDO::getId);
        } else if (UserType.AGENT.getCode().equals(belong.getBelongType())) {
            for (BelongDO siteBelong : siteBelongs) {
                Long siteId = siteBelong.getSiteId();
                staffIds.addAll(ConvertDataUtil.list2FieldList(staffService.listByManagerId(siteId), StaffDO::getId));
            }
        }
        map.put(UserType.STAFF.getCode(), staffIds);

        // 获取站点和代理商相关用户
        List<Long> userIds = ConvertDataUtil.list2FieldList(siteBelongs, BelongDO::getUserId);
        map.put(UserType.SITE.getCode(), userIds);
        map.put(UserType.AGENT.getCode(), Lists.newArrayList(agentBelong.getUserId()));

        return map;
    }
}
