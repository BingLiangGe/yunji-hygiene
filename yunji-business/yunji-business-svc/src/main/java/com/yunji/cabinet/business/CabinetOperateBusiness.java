package com.yunji.cabinet.business;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.common.collect.Lists;
import com.yunji.base.cache.BaseCache;
import com.yunji.base.event.GuavaEventBus;
import com.yunji.base.service.AgentService;
import com.yunji.base.service.SiteService;
import com.yunji.cabinet.bo.*;
import com.yunji.cabinet.cache.CabinetCache;
import com.yunji.cabinet.context.calculate.CabinetCalculate;
import com.yunji.cabinet.context.convert.ContainerConvert;
import com.yunji.cabinet.context.convert.ContainerOperateConvert;
import com.yunji.cabinet.context.engine.generate.CabinetDataCodeGenerate;
import com.yunji.cabinet.context.validate.CabinetValidate;
import com.yunji.cabinet.device.ContainerTypeEnum;
import com.yunji.cabinet.device.DeviceCommandEngine;
import com.yunji.cabinet.device.DeviceCommandEnum;
import com.yunji.cabinet.device.DeviceEventEnum;
import com.yunji.cabinet.device.factory.DeviceStrategyFactory;
import com.yunji.cabinet.domain.*;
import com.yunji.cabinet.dto.CabinetBindDTO;
import com.yunji.cabinet.dto.CabinetCargoDTO;
import com.yunji.cabinet.dto.CabinetDTO;
import com.yunji.cabinet.dto.ContainerCellDTO;
import com.yunji.cabinet.dto.device.CabinetCargoInfoDTO;
import com.yunji.cabinet.dto.device.DeviceCommandDTO;
import com.yunji.cabinet.dto.device.DeviceEventDTO;
import com.yunji.cabinet.enums.AccreditStatus;
import com.yunji.cabinet.enums.MaintainStatus;
import com.yunji.cabinet.enums.MaintainType;
import com.yunji.cabinet.event.ContainerCellUpdateEvent;
import com.yunji.cabinet.service.ICabinetSiteService;
import com.yunji.cabinet.service.ITakeDeliveryService;
import com.yunji.cabinet.service.impl.*;
import com.yunji.cabinet.vo.CabinetCellVO;
import com.yunji.cabinet.vo.CabinetScanVO;
import com.yunji.common.base.BaseBusiness;
import com.yunji.common.constant.HTTPStatus;
import com.yunji.common.constant.LogicCode;
import com.yunji.common.constant.PrefixConstant;
import com.yunji.common.enums.common.ErrorEnum;
import com.yunji.common.event.SpringEventBus;
import com.yunji.common.event.entity.EventData;
import com.yunji.common.event.notice.CaptureProductNoticeEvent;
import com.yunji.common.event.notice.StockWarmNoticeEvent;
import com.yunji.common.exception.ServiceException;
import com.yunji.common.model.bo.Sys;
import com.yunji.common.model.cache.CabinetCacheDTO;
import com.yunji.common.model.cache.ProductCacheDTO;
import com.yunji.common.model.domain.AgentDO;
import com.yunji.common.model.domain.BelongDO;
import com.yunji.common.model.domain.SiteDO;
import com.yunji.common.model.dto.LoginInfo;
import com.yunji.common.model.enums.CellUpdateEnum;
import com.yunji.common.utils.DecimalUtils;
import com.yunji.common.utils.StringUtils;
import com.yunji.common.utils.TimeUtils;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.product.bo.ProductAgentSelectQueryBO;
import com.yunji.product.domain.ProductAgentDO;
import com.yunji.product.service.IProductAgentService;
import com.yunji.storage.bo.StockSelectQueryBO;
import com.yunji.storage.domain.StockDO;
import com.yunji.storage.dto.StorageProductDTO;
import com.yunji.storage.event.StorageQuantityEvent;
import com.yunji.storage.service.IStockService;
import com.yunji.system.context.SystemContext;
import com.yunji.system.service.TokenService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;



@Component
@Slf4j
public class CabinetOperateBusiness extends BaseBusiness {
    @Resource
    AgentService agentService;

    @Resource
    SiteService siteService;

    @Resource
    ICabinetSiteService cabinetSiteService;

    @Resource
    ContainerService cabinetService;

    @Resource
    CabinetTemplateBusiness templateBusiness;

    @Resource
    CabinetBusiness cabinetBusiness;

    @Resource
    ContainerCellService cellService;

    @Resource
    MaintainService maintainService;

    @Resource
    ITakeDeliveryService takeDeliveryService;

    @Resource
    FillCargoInfoService fillCargoInfoService;

    @Resource
    IProductAgentService productAgentService;

    @Resource
    IStockService stockService;

    @Resource
    TokenService tokenService;

    @Resource
    private DeviceService deviceService;

    // ==== 常量与工具 ====
    private static final String KEY_PREFIX_BEFORE = "restock:before:";
    private static final String KEY_PREFIX_TIME   = "restock:time:";
    private static final long   FIVE_MIN_MS       = 5 * 60 * 1000L;
    private static final int    SWAP_DELTA        = 10; // 10%



    /**
     * @param qrcode 二维码信息
     * @return CabinetVO 货柜详情
     * @Title selectCabinet
     * @Intro 获取货柜详情
     * @Date 2024-06-10 20:24:09.350
     */
    public CabinetScanVO selectCabinet(String qrcode) {
        ContainerDO cabinet = validateContainer(qrcode);
        Long cabinetId = cabinet.getContainerId();
        Long belongId = cabinet.getBelongId();
        logs.info("【员工操作】货柜ID:{},货柜所属ID:{}", cabinetId, belongId);
        CabinetScanVO vo = new CabinetScanVO();
        BeanUtils.clone(cabinet, vo);
        ContainerPriceBO bo = CabinetCache.getCabinetPrice(cabinet.getChipImei());
        List<CabinetCellVO> voList = ContainerConvert.BOToVO(bo);
        vo.setVolt(cabinet.getBattleLevel());
        vo.setSiteId(cabinet.getSiteId());
        vo.setSiteName(BaseCache.getSiteName(cabinet.getSiteId()));
        vo.setLocationName(BaseCache.getSiteLocationName(vo.getLocationId()));
        vo.setTypeCode(cabinet.getTypeCode());
        vo.setTypeName(CabinetCache.getTypeName(cabinet.getTypeCode()));
        vo.setCoulomb(cabinet.getBattleLevel() + "%");
        vo.setCells(voList);
        vo.setLocationAddress(BaseCache.getSiteLocation(vo.getLocationId()).getAddress());
        return vo;
    }

    /**
     * 绑定员工货柜信息（员工/运维在后台把“未绑定/待投放”的柜子绑定到某个网点点位）
     *
     * 业务语义（按当前实现推断）：
     * 1）通过二维码找到“原始货柜”（origin），并校验设备在线（DeviceCommandEngine.online）
     * 2）从当前登录人（token）拿到 belongId，再反查所属的代理/网点等信息
     * 3）做一系列合法性校验：
     *    - 货柜存在、所属信息存在、网点存在
     *    - 代理柜子数量未超限（containerLimit）
     *    - 同一个柜子 + 网点不允许重复绑定（CabinetSiteDO 不存在）
     *    - 模板存在、模板格子每个商品必须在该网点所属下配置了 ProductAgent
     * 4）写入绑定信息到货柜主表（ContainerDO update）
     * 5）按模板重建该柜子的格子（删除旧格子 -> 遍历模板格子 -> 计算容量上限 -> 创建格子）
     * 6）创建柜子与网点的绑定关系 CabinetSiteDO
     *
     * 重要注意：
     * - 本方法标注 @Transactional：只对“当前服务内的 DB 操作”保证事务一致性；
     *   DeviceCommandEngine.online 属于外部调用/设备探活，不受数据库事务回滚控制（失败会直接抛异常导致整体回滚）。
     */
    @Transactional
    public void bindCabinet(CabinetBindDTO cabinet) {

        // =========================================================
        // 0）获取当前登录人信息（员工/运维账号）
        //    tokenService.getUser() 通常从 Token/ThreadLocal 取 LoginInfo：
        //    - userId：员工ID
        //    - belongId：所属ID（一般代表代理/组织/商户等归属）
        // =========================================================
        LoginInfo user = tokenService.getUser();

        // =========================================================
        // 1）根据二维码查询货柜聚合信息 CabinetBO
        //    CabinetBO 里通常包含：
        //    - bo.getCabinet()：ContainerDO（货柜主表信息）
        //    - bo.getCellList()：格子/货道信息（此处后面会重建）
        // =========================================================
        CabinetBO cabinetBO = cabinetService.select(
                CabinetSelectQueryBo.builder()
                        .qrcode(cabinet.getQrcode())
                        .build()
        );

        // 1.1）必须查到货柜，否则认为二维码无效/货柜不存在
        Assert.isTrue(BeanUtils.isNotNull(cabinetBO), ErrorEnum.BUSINESS_712001.getText());

        // 1.2）取出原始货柜主对象（origin：被绑定的那台柜子）
        ContainerDO origin = cabinetBO.getCabinet();

        // =========================================================
        // 2）设备在线校验（强校验）
        //    DeviceCommandEngine.online(imei) 通常会：
        //    - 判断 ChannelManager 是否存在通道
        //    - 或下发 ping 探活，确认设备可通信
        //    在线校验失败会抛 DeviceException / ServiceException，导致事务整体回滚
        // =========================================================
        DeviceCommandEngine.online(origin.getChipImei());

        // =========================================================
        // 3）加载所属信息（belong）与网点/代理信息
        //    belong：从缓存查“所属维度”的信息（一般包含 agentId 等）
        // =========================================================
        BelongDO belong = BaseCache.getBelong(user.getBelongId());
        Assert.isTrue(BeanUtils.isNotNull(belong), "所属信息未找到");

        // 3.1）根据 locationId 反查网点 siteId
        //      cabinet.getLocationId()：前端选择的“点位/位置”
        //      BaseCache.getSiteLocation(locationId) 返回点位对象，其中包含 siteId
        Long siteId = BaseCache.getSiteLocation(cabinet.getLocationId()).getSiteId();

        // 3.2）代理ID：从 belong 中取（说明“员工/登录人”归属到某个代理）
        Long agentId = belong.getAgentId();

        // 3.3）校验网点存在
        SiteDO site = siteService.getById(siteId);
        Assert.isTrue(BeanUtils.isNotNull(site), "网点信息未找到");

        // =========================================================
        // 4）代理柜子数量上限校验（防止代理绑定柜子超量）
        //    agent.getContainerLimit()：代理允许绑定柜子数量上限
        //    countCabinet(agentId)：当前代理已绑定/已拥有的柜子数量
        // =========================================================
        AgentDO agent = agentService.select(agentId);

        Integer limit = agent.getContainerLimit();
        int count = cabinetService.countCabinet(
                CabinetCountBO.builder()
                        .agentId(agentId)
                        .build()
        );

        // 若 count >= limit：抛业务异常（例如“超出柜子数量限制”）
        Assert.isTrue((count < limit), ErrorEnum.BUSINESS_312002.getText());

        // =========================================================
        // 5）防止重复绑定：同一个柜子在同一个网点下，不能重复创建 CabinetSite 关系
        // =========================================================
        Long cabinetId = origin.getContainerId();

        CabinetSiteListQueryBO bo = new CabinetSiteListQueryBO();
        bo.setSiteId(siteId);
        bo.setContainerId(cabinetId);

        List<CabinetSiteDO> cabinetSiteList = cabinetSiteService.search(bo);

        // 注意：你这里用的是 BeanUtils.isNull(cabinetSiteList)
        // - 如果 isNull 的语义是“集合为空或null”，那就是：必须不存在绑定关系才允许继续
        // - 如果 isNull 只判断 null（不判断 empty），可能会导致逻辑偏差（需要结合你们 BeanUtils 实现确认）
        Assert.isTrue(BeanUtils.isNull(cabinetSiteList), "货柜网点已经存在绑定");

        // =========================================================
        // 6）构建更新对象 update（用于更新货柜主表 ContainerDO）
        //    这里是“绑定行为”的核心：把柜子绑定到网点/点位/员工/代理，并配置模板/柜型等
        // =========================================================
        ContainerDO update = new ContainerDO();
        update.setContainerId(cabinetId);

        // 6.1）柜名：由前端填写/修改（例如“XX网点-1号柜”）
        update.setContainerName(cabinet.getContainerName());

        // 6.2）硬件信息沿用原柜（防止丢失芯片信息）
        update.setChipSn(origin.getChipSn());
        update.setChipImei(origin.getChipImei());

        // 6.3）柜型、模板：由绑定时选择
        update.setTypeCode(cabinet.getTypeCode());
        update.setTemplateId(cabinet.getTemplateId());

        // 6.4）使用状态/时间：标记柜子已投入使用
        //      useStatus=0：通常表示“启用/使用中”（具体枚举看你们项目定义）
        update.setUseStatus(0);
        update.setUseTime(TimeUtils.getTime());

        // 6.5）网点绑定时间/归属/网点/点位
        update.setSiteBindTime(TimeUtils.getNowDate());
        update.setBelongId(site.getBelongId());  // 绑定到该网点所属（注意：这里用 site.getBelongId，而不是 user.getBelongId）
        update.setSiteId(siteId);
        update.setLocationId(cabinet.getLocationId());

        // 6.6）绑定员工信息：谁操作绑定
        update.setStaffId(user.getUserId());
        update.setBindTime(TimeUtils.getNowDate());

        // 6.7）代理ID：从 belong 得出
        update.setAgentId(agentId);

        // =========================================================
        // 7）获取模板信息（模板决定柜子的格子结构与每格绑定的商品）
        // =========================================================
        CabinetTemplateBO template = templateBusiness.selectTemplateById(cabinet.getTemplateId());

        // 仅用于排查：输出模板信息（你后续如果要去掉日志，这里可以删）
        logs.info("【绑定货柜】货柜模板:{}", template);

        Assert.isTrue(BeanUtils.isNotNull(template), "没有该模板");

        // =========================================================
        // 8）防止遗留格子数据：先删除该柜子现有格子
        //    场景：该柜子之前可能绑定过模板/有历史格子；重新绑定时必须重建格子
        // =========================================================
        cellService.deleteByContainerIds(cabinetId);

        // =========================================================
        // 9）按模板格子重建：模板 cellList -> 校验商品 -> 校验商品在该belong下的代理配置 -> 计算容量上限 -> 创建格子
        // =========================================================
        List<CabinetTemplateCellDO> cells = template.getCellList();

        cells.forEach(c -> {

            // 9.1）模板格子里必须指定 productId，否则模板不完整
            Long productId = c.getProductId();
            Assert.isTrue(BeanUtils.isNotNull(productId), ErrorEnum.BUSINESS_512007.getText());

            // 9.2）校验该商品在当前网点所属 belongId 下存在“代理商品配置”
            //      典型语义：网点/所属方必须对该商品配置价格、上下架状态、分润等，否则不允许投放
            ProductAgentDO productAgent = productAgentService.select(
                    ProductAgentSelectQueryBO.builder()
                            .productId(productId)
                            .status(LogicCode.NO)              // 这里的 NO 具体代表“有效/未删除/启用”需结合枚举定义
                            .belongId(site.getBelongId())
                            .build()
            );
            Assert.isTrue(BeanUtils.isNotNull(productAgent), ErrorEnum.BUSINESS_512006.getText());

            // 9.3）创建货柜格子实体 ContainerCell
            ContainerCell cell = new ContainerCell();
            cell.setProductId(productId);

            // 模板里每格的序号 ordinal（货道/格口位置）
            cell.setOrdinal(c.getOrdinal());

            // 关联到本柜
            cell.setContainerId(cabinetId);

            // 9.4）计算该格子商品的容量上限 ceilingQuantity
            //      - ceiling 与柜型、商品相关（不同商品体积不同、不同柜型格子深度不同）
            CapacityCeilingBO ceilingBO = new CapacityCeilingBO();
            ceilingBO.setTypeCode(origin.getTypeCode());
            ceilingBO.setProductId(productId);

            // CabinetCalculate.getCapacityCeiling：按（柜型+商品）算可容纳最大数量
            cell.setCeilingQuantity(CabinetCalculate.getCapacityCeiling(ceilingBO));

            // 9.5）状态更新时间：用于后续状态判断/上报同步
            cell.setStatusUpdateTime(TimeUtils.getNowDate());

            // 9.6）落库创建格子
            cellService.create(cell);
        });

        // =========================================================
        // 10）创建柜子与网点绑定关系 CabinetSiteDO
        // =========================================================
        CabinetSiteDO cabinetSite = new CabinetSiteDO();
        cabinetSite.setSiteId(siteId);
        cabinetSite.setContainerId(cabinetId);

        // 创建绑定关系失败则回滚
        Assert.isTrue(cabinetSiteService.create(cabinetSite), "修改失败");

        // =========================================================
        // 11）更新货柜主表（把绑定信息写入 ContainerDO）
        // =========================================================
        Assert.isTrue(cabinetService.update(update), "修改失败");
    }



    /**
     * @param qrcode   二维码信息
     * @param ordinals 货柜格子信息
     * @Title openedCabinet
     * @Intro 打开货柜格子
     * @Date 2024-06-10 20:33:41.823
     */
    @Transactional
    public String openedCabinet(String qrcode, String ordinals) {

        LoginInfo user = SystemContext.getUser();
        String imei = cabinetService.getImeiByQrcode(qrcode);
        ContainerPriceBO bo = CabinetCache.getCabinetPrice(imei);
        CabinetCacheDTO cabinet = bo.getContainer();
        CabinetValidate.checkCabinetBind(cabinet.getAgentId());
        CabinetValidate.checkAuthority(cabinet.getSiteId(), cabinet.getAgentId());

        // 1) 先取开门前电量（不依赖维护单）——只从 t_container 周期表拿，不再从事件 JSON 兜底
        Integer before = null;
        try {
            before = deviceService.selectLatestBatteryLevelByImei(imei);
            if (before != null) {
                log.info("[补货-开门前电量] 从周期表获取成功 | imei={} 电量={}%", imei, before);
            } else {
                log.warn("[补货-开门前电量] 周期表未查到电量，不再从事件JSON兜底解析，后续将跳过基于电量的自动换电判定 | imei={}", imei);
            }
        } catch (Exception e) {
            String errMsg = e.getMessage();
            if (errMsg == null) {
                errMsg = e.getClass().getSimpleName();
            }
            log.error("[补货-开门前电量] 获取异常 | imei={} err={}", imei, errMsg, e);
        }

        // 如果最终还是拿不到电量，不再抛异常，给出明确告警，后续流程可以按“无电量信息”处理
        if (before == null) {
            log.warn("[补货-开门前电量] 最终未获取到电量，将仅记录补货会话，不进行基于电量的自动换电判定 | imei={}", imei);
        }

        // 修改占用库存
        // 处理补货信息 先查看是否有补货数据
        MaintainDO maintainDO = new MaintainDO();
        maintainDO.setUserId(user.getUserId());
        maintainDO.setUserName(user.getRealName());
        maintainDO.setUserTel(user.getPhone());
        maintainDO.setUserType(user.getUserType());
        maintainDO.setBelongId(user.getBelongId());
        maintainDO.setMaintainCode(CabinetDataCodeGenerate.generateDateCode(PrefixConstant.CABINET_MAINTAIN));
        maintainDO.setLocationId(cabinet.getLocationId());
        maintainDO.setStartNums(
                bo.getCellPriceList().stream()
                        .map(a -> a.getCell().getProductQuantity())
                        .reduce(0, Integer::sum)
        );
        maintainDO.setAgentId(cabinet.getAgentId());
        maintainDO.setAgentName(cabinet.getAgentName());
        maintainDO.setSiteId(cabinet.getSiteId());
        maintainDO.setSiteName(cabinet.getSiteName());

        MaintainDO select = new MaintainDO();
        select.setContainerId(cabinet.getContainerId());
        select.setUserId(user.getUserId());
        select.setMaintainStatus(MaintainStatus.UNCOMPLETED.getCode());
        select.setUserType(user.getUserType());
        select.setMaintainType(MaintainType.FILL_CARGO.getCode());
        MaintainDO maintain = maintainService.select(select);
        if (BeanUtils.isNotNull(maintain)) {
            maintainDO.setMaintainId(maintain.getMaintainId());
            maintainDO.setStartTime(TimeUtils.getNowDate());
            maintainService.update(maintainDO);
        } else {
            maintainDO.setContainerId(cabinet.getContainerId());
            maintainDO.setChipImei(cabinet.getChipImei());
            maintainDO.setContainerName(cabinet.getContainerName());
            maintainDO.setMaintainType(MaintainType.FILL_CARGO.getCode());
            maintainDO.setTypeCode(CabinetCache.getTypeCode(imei));
            maintainDO.setStartTime(TimeUtils.getNowDate());
            Assert.isTrue(maintainService.create(maintainDO), "新增失败");
        }

        // 3) 写入“补货会话”到 Redis（统一会话 key：IMEI + (maintainCode|qrcode) + userId）
        String maintainCode = (maintain != null && StringUtils.isNotBlank(maintain.getMaintainCode()))
                ? maintain.getMaintainCode()
                : maintainDO.getMaintainCode();
        if (StringUtils.isBlank(maintainCode)) {
            log.warn("【补货-会话写入】维护单号为空，使用二维码作为兜底标识 | imei={} qrcode={}", imei, qrcode);
            maintainCode = qrcode;
        }
        // String sessionKey = buildSessionKey(imei, maintainCode, qrcode, user.getUserId());
        String sessionKey = imei;
        try {
            // before 允许为 null：表示“开门时没有电量信息”，关门判定时按无电量处理
            redisCache.set(KEY_PREFIX_BEFORE + sessionKey, before, 6, TimeUnit.MINUTES);
            redisCache.set(KEY_PREFIX_TIME + sessionKey, System.currentTimeMillis(), 6, TimeUnit.MINUTES);

            log.info("【补货-会话写入】成功 | imei={} maintainCode={} userId={} before={} TTL=6分钟 key={}",
                    imei, maintainCode, user.getUserId(), before, sessionKey);
            log.debug("【补货-会话写入】Redis键详情 | beforeKey={} timeKey={}",
                    KEY_PREFIX_BEFORE + sessionKey, KEY_PREFIX_TIME + sessionKey);

            if (before == null) {
                log.warn("【补货-会话写入】before 电量为空，后续关门判定将不会做 |after-before|>=10% 的自动换电判断 | imei={} key={}", imei, sessionKey);
            }
        } catch (Exception e) {
            String errMsg = e.getMessage();
            if (errMsg == null) {
                errMsg = e.getClass().getSimpleName();
            }
            log.error("【补货-会话写入】异常 | imei={} key={} err={}", imei, sessionKey, errMsg, e);
        }

        DeviceEventDTO eventDTO = new DeviceEventDTO(
                maintainDO.getMaintainCode(),
                maintainDO.getMaintainId(),
                null,
                new DeviceCommandDTO(
                        DeviceEventEnum.STAFF_RESTOCK.name(),
                        DeviceCommandEnum.OPEN_RESTOCK.name(),
                        cabinet.getChipImei())
        );
        if (cabinet.getTypeCode().equals(ContainerTypeEnum.HYGIENE.getTypeCode())) {
            DeviceCommandEngine.addEvent(eventDTO);
        } else {
            DeviceCommandEngine.executeEvent(eventDTO);
        }
        return maintainDO.getMaintainCode();
    }



    /**
     * 关闭货柜格子（补货完成动作）
     *
     * 核心目标：
     * 1）校验：二维码->IMEI->货柜缓存存在；补货舱门已关闭；存在“未完成”的补货记录（Maintain）
     * 2）计算：本次补货总数 allNums；提取本次有变化的格子（cargoNums != 0）
     * 3）更新：发布格子更新事件（异步更新格子数量/状态）；通知事件；库存处理；补货记录置为完成；写补货明细
     *
     * 事务：
     * @Transactional 表示：Maintain 更新 + FillCargoInfo 明细插入等 DB 操作在同一事务内
     * 注意：事件发布（EventBus）不一定受事务控制（要看实现是否事务同步/异步），可能出现“事件先消费、事务后回滚”的一致性风险
     */
    @Transactional
    public String closedCabinet(CabinetCargoDTO dto) {
        // ---------------------------
        // 1. 入参：二维码
        // ---------------------------
        // 前端扫码得到二维码（qrcode），用于反查设备IMEI（芯片码）
        String qrcode = dto.getQrcode();

        // ⚠️风险点：qrcode 为空会导致后续 getImeiByQrcode 返回 null 或抛异常
        // 通常建议：Assert.notBlank(qrcode,"二维码不能为空")（这里你没写，我只注释提示）

        // ---------------------------
        // 2. 二维码 -> IMEI
        // ---------------------------
        // 通过二维码反查设备芯片IMEI
        // 目的：后续从缓存里用IMEI拿到货柜+格子+商品+代理价等聚合信息
        String imei = cabinetService.getImeiByQrcode(qrcode);

        // ⚠️风险点：imei为空说明二维码未绑定设备，后续缓存读取会NPE
        // 建议补：Assert.notBlank(imei,"二维码未绑定设备")（你这里没做）

        // ---------------------------
        // 3. 从缓存中拿货柜价格/格子/商品聚合数据
        // ---------------------------
        // bo：通常包含“货柜基础信息 + 格子列表 + 商品归属 + 代理价”等
        // 这里是强依赖缓存：缓存如果缺失会直接导致后续 NPE
        ContainerPriceBO bo = CabinetCache.getCabinetPrice(imei);

        // ⚠️风险点：bo == null 会 NPE（bo.getContainer()）
        // 建议补：Assert.notNull(bo,"货柜缓存不存在")

        // container：货柜缓存对象（柜子ID、类型typeCode等）
        CabinetCacheDTO cabinet = bo.getContainer();

        // ⚠️风险点：cabinet==null 也会NPE（cabinet.getTypeCode）
        // 建议补：Assert.notNull(cabinet,"货柜缓存数据异常")

        // ---------------------------
        // 4. 校验补货舱门已关闭
        // ---------------------------
        // isLock(imei) 语义：设备端上报/查询“门锁状态”
        // 业务含义：补货舱门必须关闭才能“完成补货”，否则认为仍在补货中，禁止结算
        Assert.isTrue(
                DeviceStrategyFactory
                        .getStrategy(cabinet.getTypeCode()) // 根据货柜类型获取设备策略（不同硬件不同命令集）
                        .isLock(imei),                      // 查询/判断补货舱门是否已锁闭
                "补货舱门未关闭"
        );


        // ---------------------------
        // 5. 查询补货记录 Maintain（必须先开始补货）
        // ---------------------------
        // MaintainDO：维护/补货业务记录（开始补货->完成补货）
        // 这里构造一个查询条件对象 select，去查“当前用户在该货柜上是否存在未完成的补货记录”
        MaintainDO select = new MaintainDO();
        select.setContainerId(cabinet.getContainerId());                 // 哪个货柜
        select.setMaintainStatus(MaintainStatus.UNCOMPLETED.getCode());  // 状态：未完成（补货进行中）
        select.setMaintainType(MaintainType.FILL_CARGO.getCode());       // 类型：补货
        select.setUserId(SystemContext.getUserId());                     // 谁在补货（用户ID）
        select.setUserType(SystemContext.getUserType());                 // 谁在补货（用户类型：员工/代理/站点等）

        // 查询补货记录：如果查不到，说明用户没有点击“开始补货”或补货记录已完成/被关闭
        MaintainDO maintain = maintainService.select(select);

        // 如果不存在补货记录，直接阻断：必须先开始补货，才能关闭完成
        Assert.isTrue(BeanUtils.isNotNull(maintain), "请先点击开始补货");




        // ========== 自动换电判定（统一会话 key；兼容老 key） ==========
        // 说明：
        // 1) 开门时已将 “开门前电量(before)” 和 “开门时间(openTs)” 按 sessionKey 写入 Redis；
        // 2) 关门时若距开门 < FIVE_MIN_MS，则从周期表取“当前电量(after)”，计算 |after-before|;
        // 3) Δ >= SWAP_DELTA(默认10%) 视为换电；
        // 4) 不再从最近事件 JSON 兜底解析，减少 NPE 风险，保持和 openedCabinet 一致。

        // 从维护单取维护编码（可能为 null/空）
        String maintainCode = StringUtils.defaultIfBlank(maintain.getMaintainCode(), null);

        // 统一的新会话 key：imei + "::" + maintainCode(可空) + "::" + qrcode + "::" + userId
        // 这样同一设备、不同维护单/不同用户/不同二维码的会话不会“撞车”。
        //String sessionKey = buildSessionKey(imei, maintainCode, qrcode, SystemContext.getUserId());
        String sessionKey = imei;

        // 从 Redis 读取“开门时间戳”和“开门前电量”（新 key）
        Long openTs = toLong(redisCache.get(KEY_PREFIX_TIME + sessionKey));
        Integer before = toInt(redisCache.get(KEY_PREFIX_BEFORE + sessionKey));

        log.debug(
                "[AutoSwap] 尝试获取会话 | key={} imei={} maintainCode={} openTs={} before={}  (try session)",
                sessionKey, imei, maintainCode, openTs, before
        );

        // ===== 向后兼容（旧 key，仅以 maintainCode 作为后缀）=====
        // 如果新 key 没读到值，但维护编码存在，则尝试老 key，避免灰度期间漏判定
        if (openTs == null && StringUtils.isNotBlank(maintainCode)) {
            Long legacyTs = toLong(redisCache.get(KEY_PREFIX_TIME + maintainCode));
            if (legacyTs != null) {
                openTs = legacyTs;
                log.debug("[AutoSwap] 命中旧版时间Key：{} (hit legacy time key)", KEY_PREFIX_TIME + maintainCode);
            }
        }
        if (before == null && StringUtils.isNotBlank(maintainCode)) {
            Integer legacyBefore = toInt(redisCache.get(KEY_PREFIX_BEFORE + maintainCode));
            if (legacyBefore != null) {
                before = legacyBefore;
                log.debug("[AutoSwap] 命中旧版电量Key：{} (hit legacy before key)", KEY_PREFIX_BEFORE + maintainCode);
            }
        }

        int changeVolt = 0; // 默认不换电（0）

        // 为了防止自动换电这块异常影响整个关门流程，这里单独 try-catch 一层
        try {
            // 满足“会话存在且未超时（< FIVE_MIN_MS）”才进行电量差判定
            if (openTs != null && (System.currentTimeMillis() - openTs) < FIVE_MIN_MS) {

                // 获取“关门后/当前”的最新电量 —— 只从周期表取，不再从事件 JSON 兜底
                Integer after = null;
                try {
                    after = deviceService.selectLatestBatteryLevelByImei(imei);
                    if (after != null) {
                        log.info("[AutoSwap] 关门后电量从周期表获取成功 | imei={} 电量={}%", imei, after);
                    } else {
                        log.warn("[AutoSwap] 关门后电量未从周期表中查到，将无法进行基于电量的换电判定 | imei={}", imei);
                    }
                } catch (Exception e) {
                    String errMsg = e.getMessage();
                    if (errMsg == null) {
                        errMsg = e.getClass().getSimpleName();
                    }
                    log.error("[AutoSwap] 关门后电量获取异常 | imei={} err={}", imei, errMsg, e);
                }

                // before/after 都不为空才计算差值
                if (before != null && after != null) {
                    int delta = Math.abs(after - before);
                    // Δ >= 阈值(默认 10%) => 视为换电
                    changeVolt = (delta >= SWAP_DELTA) ? 1 : 0;
                    log.info(
                            "[AutoSwap] 换电判定 | imei={} before={} after={} delta={} 阈值={} 结果(changeVolt)={} (decide)",
                            imei, before, after, delta, SWAP_DELTA, changeVolt
                    );
                } else {
                    // 到此处说明缺少电量数据，给出警告日志以便后续排查
                    log.warn(
                            "[AutoSwap] 缺少电量数据，无法判定 | imei={} before={} after={} (missing battery value)",
                            imei, before, after
                    );
                }
            } else {
                // 不满足会话存在或超时 => 不做换电记录（保持 0）
                if (openTs == null) {
                    log.info("[AutoSwap] 跳过判定：未找到会话或未开启 | key={} (session not found)", sessionKey);
                } else {
                    long cost = System.currentTimeMillis() - openTs;
                    log.info("[AutoSwap] 跳过判定：耗时 {} ms ≥ {} ms，视为超时 | key={} (timeout)", cost, FIVE_MIN_MS, sessionKey);
                }
            }
        } catch (Exception e) {
            String errMsg = e.getMessage();
            if (errMsg == null) {
                errMsg = e.getClass().getSimpleName();
            }
            log.error("[AutoSwap] 自动换电判定整体异常 | imei={} err={}", imei, errMsg, e);
            // 出现异常时，不抛出，让后续补货流程照常走，只是按“未换电(changeVolt=0)”处理
        }

        // 仅改变维护单中的 changeVolt，其它关门流程保持不变
        maintain.setChangeVolt(changeVolt);

        // ===== 清理 Redis：同时清理新老两套 key，避免泄漏 =====
        redisCache.delete(KEY_PREFIX_BEFORE + sessionKey);
        redisCache.delete(KEY_PREFIX_TIME + sessionKey);
        if (StringUtils.isNotBlank(maintainCode)) {
            redisCache.delete(KEY_PREFIX_BEFORE + maintainCode);
            redisCache.delete(KEY_PREFIX_TIME + maintainCode);
        }
        log.debug(
                "[AutoSwap] 已清理Redis Key | new=[{},{}] legacy=[{},{}] (keys deleted)",
                KEY_PREFIX_BEFORE + sessionKey, KEY_PREFIX_TIME + sessionKey,
                StringUtils.isNotBlank(maintainCode) ? KEY_PREFIX_BEFORE + maintainCode : "N/A",
                StringUtils.isNotBlank(maintainCode) ? KEY_PREFIX_TIME + maintainCode : "N/A"
        );
        // ========== 自动换电判定结束 ==========

        // ---------------------------
        // 6. 将补货记录置为完成（先改内存对象，稍后update入库）
        // ---------------------------
        // changeVolt：补货过程中可能更换电池/电压变化（你的业务字段）
        maintain.setChangeVolt(dto.getChangeVolt());

        // 状态变更：未完成 -> 已完成
        maintain.setMaintainStatus(MaintainStatus.COMPLETED.getCode());

        // 结束时间
        maintain.setEndTime(TimeUtils.getNowDate());

        // ---------------------------
        // 7. 计算本次补货总数 allNums
        // ---------------------------
        // dto.getDtoList()：每个格子的补货数量（cargoNums），可能是正（补）、负（理论上你禁止）、或0（不变）
        // reduce(0, Integer::sum) 计算总和
        Integer allNums = dto.getDtoList()
                .stream()
                .map(CabinetCargoInfoDTO::getCargoNums)
                .reduce(0, Integer::sum);

        // 禁止总数为负数：补货不能为负数（意味着你这里不允许“减库存式补货”）
        // ⚠️注意：你这里只校验 allNums < 0；如果单格为负但总和仍 >=0，会漏掉
        ServiceException.throwException(allNums < 0, "补货不能为负数");

        // ---------------------------
        // 8. 提取“本次有变化的格子”：ordinal -> cargoNums
        // ---------------------------
        // filter cargoNums != 0：只记录变动格子，0表示未变动无需写明细
        // Collectors.toMap：构建 map(格子序号ordinal -> 补货数量cargoNums)
        //
        // ⚠️风险点1：若 dtoList 中 ordinal 重复，会直接抛 IllegalStateException（重复key）
        // ⚠️风险点2：cargoNums 为空会 NPE（比较/装箱）
        Map<Integer, Integer> map = dto.getDtoList()
                .stream()
                .filter(a -> a.getCargoNums() != 0)
                .collect(Collectors.toMap(
                        CabinetCargoInfoDTO::getOrdinal,
                        CabinetCargoInfoDTO::getCargoNums
                ));

        // ---------------------------
        // 9. 发布“格子更新事件”（核心：更新格子数量/状态）
        // ---------------------------
        // 构造 ContainerDO(containerId, cellDTOList)
        // 每个 ContainerCellDTO 描述：ordinal + 更新类型(FILL/MODIFY) + cargoNums
        //
        // dto.isFill():
        // - true  ：表示“补货模式”，语义更偏向 FILL（可能触发某些补货专用逻辑）
        // - false ：表示“修改模式”，语义更偏向 MODIFY（可能只是调整数量）
        //
        // ⚠️一致性注意：事件发布不一定等同于DB提交完成，若事务回滚，事件可能已被消费
        SpringEventBus.getInstance().publish(
                new EventData<>(
                        new ContainerCellUpdateEvent(
                                Lists.newArrayList(
                                        new ContainerDO(
                                                cabinet.getContainerId(),
                                                dto.getDtoList()
                                                        .stream()
                                                        .map(a -> new ContainerCellDTO(
                                                                a.getOrdinal(),
                                                                dto.isFill() ? CellUpdateEnum.FILL : CellUpdateEnum.MODIFY,
                                                                a.getCargoNums()
                                                        ))
                                                        .collect(Collectors.toList())
                                        )
                                )
                        )
                )
        );

        // ---------------------------
        // 10. 发布抓拍/缺货等通知事件（业务通知）
        // ---------------------------
        // CaptureProductNoticeEvent：通常用于触发“补货/缺货/商品变化”相关通知、消息、红点等
        // 入参：当前用户、货柜ID、本次补货总数
        GuavaEventBus.post(new CaptureProductNoticeEvent(
                SystemContext.getUser(),
                cabinet.getContainerId(),
                allNums
        ));

        // ---------------------------
        // 11. 库存处理（你的业务方法）
        // ---------------------------
        // handleStock：通常会根据补货数量更新库存、触发缺货/满货逻辑、统计等
        // ⚠️这里很关键：如果 handleStock 依赖DB状态，注意它发生在 maintain update 之前
        handleStock(cabinet, dto.getDtoList());

        // ---------------------------
        // 12. 补货记录补充字段：补货数量、补货后数量
        // ---------------------------
        // cargoNums：本次补货总数
        maintain.setCargoNums(allNums);

        // closeNums：补货结束时的数量（startNums + allNums）
        maintain.setCloseNums(maintain.getStartNums() + allNums);

        // ---------------------------
        // 13. 更新补货记录 Maintain（落库）
        // ---------------------------
        // update 失败直接抛异常，事务回滚
        Assert.isTrue(maintainService.update(maintain), "修改失败");

        // ---------------------------
        // 14. 构建补货明细 FillCargoInfoDO 列表（只记录变动格子）
        // ---------------------------
        // infoList：本次补货明细（用于补货清单、补货记录详情页、审计等）
        List<FillCargoInfoDO> infoList = new ArrayList<>();

        // bo.getCellPriceList()：缓存中每个格子的“格子 + 商品 + 代理价”等聚合
        for (ContainerCellPriceBO priceBO : bo.getCellPriceList()) {

            FillCargoInfoDO info = new FillCargoInfoDO();

            // cell：格子对象（含 ordinal 等基础字段）
            ContainerCell cell = priceBO.getCell();

            // 只有本次变动的格子（map里存在）才记录明细
            if (map.containsKey(cell.getOrdinal())) {

                // BeanUtils.clone：把格子基础信息复制到补货明细里（如格子序号、容量、商品id等看你cell里字段）
                BeanUtils.clone(cell, info);

                // 商品缓存信息：商品名、图片、原价等
                ProductCacheDTO productDTO = priceBO.getProductBelong().getProductDTO();

                // 关联补货记录ID/Code：用于补货记录-明细的关联
                info.setMaintainId(maintain.getMaintainId());
                info.setMaintainCode(maintain.getMaintainCode());

                // 补货明细展示字段：商品名、图片、价格
                info.setProductName(productDTO.getProductName());
                info.setAlbumPics(productDTO.getAlbumPics());
                info.setPrice(productDTO.getPrice());

                // 折扣价：代理价体系中的折扣价
                info.setDiscountPrice(priceBO.getProductBelong().getProductAgentDTO().getDiscountPrice());

                // 本次该格子补货数量
                info.setCargoNums(map.get(cell.getOrdinal()));

                // 收集到列表
                infoList.add(info);
            }
        }

        // ---------------------------
        // 15. 明细逐条入库
        // ---------------------------
        // 逐条create：任何一条失败都抛异常 -> 事务回滚
        for (FillCargoInfoDO fillCargoInfo : infoList) {
            Assert.isTrue(fillCargoInfoService.create(fillCargoInfo), "新增失败");
        }

        // ---------------------------
        // 16. 返回结果
        // ---------------------------
        return "关闭成功";
    }

    /**
     * 查看货柜`
     */
    public CabinetScanVO viewContainer(String qrcode) {
        // 获取员工信息
        BelongDO belong = BaseCache.getBelong(SystemContext.getBelongId());
        ContainerDO cabinet = cabinetService.getByCodeOrImei(qrcode);
        ServiceException.throwException(cabinet == null, HTTPStatus.PAYMENT_REQUIRED, "货柜不存在");
        ServiceException.throwException(cabinet.getAgentId() == null, HTTPStatus.PAYMENT_REQUIRED, "当前货柜未绑定");
        Long cabinetManagerId = cabinet.getSiteId();
        // 代理看所有网点  网点和员工看当前网点
        Integer accreditStatus;
        if (SystemContext.isAgent())
            accreditStatus = belong.getAgentId().equals(cabinet.getAgentId()) ? AccreditStatus.HAVE_ACCREDIT.getCode() : AccreditStatus.NOT_ACCREDIT.getCode();
        else
            accreditStatus = (belong.getSiteId().equals(cabinetManagerId)) ? AccreditStatus.HAVE_ACCREDIT.getCode() : AccreditStatus.NOT_ACCREDIT.getCode();
        CabinetScanVO vo = new CabinetScanVO();
        vo.setContainerId(cabinet.getContainerId());
        vo.setContainerName(cabinet.getContainerName());
        vo.setChipImei(cabinet.getChipImei());
        vo.setOnlineStatus(cabinet.getOnlineStatus());
        vo.setOnlineTime(cabinet.getOnlineTime());
        vo.setOfflineTime(cabinet.getOfflineTime());
        vo.setBattleStatus(cabinet.getBattleStatus());
        vo.setUpdateBattleTime(cabinet.getUpdateBattleTime());
        vo.setAccreditStatus(accreditStatus);
        vo.setQrCode(cabinet.getQrcode());
        vo.setSiteId(cabinetManagerId);
        vo.setSiteName(BaseCache.getSiteName(cabinetManagerId));
        vo.setLocationName(BaseCache.getSiteLocationName(cabinet.getLocationId()));
        vo.setCoulomb(cabinet.getBattleLevel() + "%");
        vo.setTypeCode(cabinet.getTypeCode());
        vo.setTypeName(CabinetCache.getTypeName(cabinet.getTypeCode()));
        vo.setLocationAddress(BaseCache.getSiteLocation(cabinet.getLocationId()).getAddress());
        vo.setTemplateId(cabinet.getTemplateId());
        vo.setTemplateName(CabinetCache.getTemplateName(cabinet.getTemplateId()));
        vo.setRssi(cabinet.getRssi());
        vo.setRepairStatus(cabinet.getRepairStatus());
//        ContainerPriceBO bo = CabinetCache.getCabinetPrice(cabinet.getChipImei());
//        vo.setCells(ContainerConvert.BOToVO(bo));
        //有权限展示商品信息
        if (Objects.equals(accreditStatus, AccreditStatus.HAVE_ACCREDIT.getCode())) {
            this.fillCabinetVO(vo, cabinet);
        }
        return vo;
    }


    /**
     * 查看货柜详情
     *
     * @param param
     */
    public CabinetScanVO viewContainerInfo(CabinetDTO param) {
        Long cabinetId = param.getContainerId();
        logs.info("【查看详情】货柜ID:{}", cabinetId);
        CabinetBO bo = cabinetService.select(cabinetId);
        ContainerDO cabinet = bo.getCabinet();
        Assert.isTrue(BeanUtils.isNotNull(cabinet), "未找到货柜信息");
        CabinetScanVO vo = new CabinetScanVO();
        vo.setContainerId(cabinet.getContainerId());
        vo.setContainerName(cabinet.getContainerName());
        vo.setBattleStatus(cabinet.getBattleStatus());
        vo.setUpdateBattleTime(cabinet.getUpdateBattleTime());
        vo.setChipImei(cabinet.getChipImei());
        vo.setOnlineStatus(cabinet.getOnlineStatus());
        vo.setOnlineTime(cabinet.getOnlineTime());
        vo.setOfflineTime(cabinet.getOfflineTime());
        vo.setTypeCode(cabinet.getTypeCode());
        vo.setTypeName(CabinetCache.getTypeName(cabinet.getTypeCode()));
        vo.setQrCode(cabinet.getQrcode());
        vo.setSiteId(cabinet.getSiteId());
        vo.setSiteName(BaseCache.getSiteName(cabinet.getSiteId()));
        vo.setLocationId(cabinet.getLocationId());
        vo.setLocationName(BaseCache.getSiteLocationName(cabinet.getLocationId()));
        vo.setLocationAddress(BaseCache.getSiteLocation(cabinet.getLocationId()).getAddress());
        vo.setTemplateId(cabinet.getTemplateId());
        vo.setTemplateName(CabinetCache.getTemplateName(cabinet.getTemplateId()));
        vo.setRssi(cabinet.getRssi());
        vo.setRepairStatus(cabinet.getRepairStatus());
        this.fillCabinetVO(vo, cabinet);
        return vo;
    }

    /**
     * @Title takeAllProduct
     * @Desc 取出全部货柜商品（员工/运维把柜子内所有商品视为“全部取出”）
     * @Date 2024-10-22 19:37:00.139
     *
     * 入参：containerId（货柜主键）
     *
     * 输出：void（失败直接抛异常，由上层统一处理）
     */
    public void takeAllProduct(Long containerId) {

        // =========================================================
        // Step 1：根据柜子ID反查设备IMEI（设备唯一标识）
        // ---------------------------------------------------------
        // 目的：
        // - 你们的缓存、设备命令、设备事件体系基本都是以 imei 为主索引
        // - 所以先从 DB/服务中获取 imei
        // =========================================================
        String imei = cabinetService.getImeiById(containerId);

        // - 若 containerId 不存在，imei 可能为 null -> 后续缓存/命令会 NPE
        // - 你们可以考虑这里 Assert.isTrue(BeanUtils.isNotNull(imei), "柜子不存在/IMEI为空");

        // =========================================================
        // Step 2：从柜子缓存获取“柜子+格子+价格/数量”等聚合数据
        // ---------------------------------------------------------
        // CabinetCache.getCabinetPrice(imei) 典型返回：
        // - ContainerPriceBO bo
        //   - bo.getContainer()       : CabinetCacheDTO（柜子聚合信息）
        //   - bo.getCellPriceList()   : List<ContainerCellPriceBO>（每个格子的商品/价格/数量等）
        //
        // 为什么取缓存：
        // - 取出全部商品是一个“强依赖格子当前状态”的操作
        // - 缓存中通常已经把柜子/格子/商品/价格聚合好了，避免 DB 多表查询
        // =========================================================
        ContainerPriceBO bo = CabinetCache.getCabinetPrice(imei);

        // 从 bo 中取柜子聚合信息（包含 agentId/siteId/typeCode/chipImei 等）
        CabinetCacheDTO cabinet = bo.getContainer();

        // =========================================================
        // Step 3：获取当前操作人（员工/运维）
        // ---------------------------------------------------------
        // SystemContext.getUser() 通常来自 ThreadLocal / Token 解析
        // 能拿到：
        // - userId / phone / realName / userType / belongId 等
        // =========================================================
        LoginInfo user = SystemContext.getUser();

        // =========================================================
        // Step 4：取出所有格子的“价格与库存信息列表”
        // ---------------------------------------------------------
        // ContainerCellPriceBO 通常包含：
        // - cell：格子信息（ordinal/productId/productQuantity/...）
        // - price：价格信息（不同代理/不同网点可能不同）
        // =========================================================
        List<ContainerCellPriceBO> priceBOList = bo.getCellPriceList();

        // =========================================================
        // Step 5：构造“取货明细列表 TakeDeliveryInfoDO”
        // ---------------------------------------------------------
        // 每个格子映射一条明细：
        // - ordinal（格子序号）
        // - productId（商品ID）
        // - takeNums（取出数量：一般就是当前格子库存数量）
        // - 价格/商品名称等（看 buildTakeDeliveryInfo 实现）
        //
        // 注意：这里是 “stream map -> collect”
        // =========================================================
        List<TakeDeliveryInfoDO> infoList = priceBOList.stream()
                .map(ContainerOperateConvert::buildTakeDeliveryInfo)
                .collect(Collectors.toList());

        // =========================================================
        // Step 6：构造“取货主单 TakeDeliveryDO”
        // ---------------------------------------------------------
        // buildTakeDeliveryDO(cabinet) 通常会先填充一些柜子维度的字段：
        // - containerId / containerName / chipImei / typeCode / siteId / agentId ...
        //
        // 然后下面会把“操作人维度 + 代理/网点维度 + 统计维度”补齐
        // =========================================================
        TakeDeliveryDO takeDeliveryDO = ContainerOperateConvert.buildTakeDeliveryDO(cabinet);

        // =========================
        // 6.1 操作人信息（谁执行的“取出全部商品”）
        // =========================
        takeDeliveryDO.setUserId(user.getUserId());
        takeDeliveryDO.setUserTel(user.getPhone());
        takeDeliveryDO.setUserName(user.getRealName());
        takeDeliveryDO.setUserType(user.getUserType());

        // =========================
        // 6.2 代理信息（柜子当前归属代理）
        // =========================
        takeDeliveryDO.setAgentId(cabinet.getAgentId());
        takeDeliveryDO.setAgentName(cabinet.getAgentName());

        // =========================
        // 6.3 网点信息（柜子当前绑定网点）
        // =========================
        takeDeliveryDO.setSiteId(cabinet.getSiteId());
        takeDeliveryDO.setSiteName(cabinet.getSiteName());

        // =========================
        // 6.4 所属信息（操作人所属 belongId）
        // =========================
        takeDeliveryDO.setBelongId(user.getBelongId());

        // =========================
        // 6.5 汇总取出数量 takeNums
        // ---------------------------------------------------------
        // 从每条明细中取 takeNums 求和
        // - reduce(Integer::sum) -> Optional
        // - orElse(0) 避免空集合时 NPE
        // =========================
        takeDeliveryDO.setTakeNums(
                infoList.stream()
                        .map(TakeDeliveryInfoDO::getTakeNums)
                        .reduce(Integer::sum)
                        .orElse(0)
        );

        // =========================================================
        // Step 7：落库取货记录（主单 + 明细）
        // ---------------------------------------------------------
        // takeDeliveryService.create(takeDeliveryDO, infoList) 典型行为：
        // - 插入 take_delivery 主表（生成 takeId/takeCode 等）
        // - 批量插入 take_delivery_info 明细表
        //
        // 注意：
        // - 后面构造设备事件时会用到 takeDeliveryDO.getTakeCode()/getTakeId()
        // - 所以这里 create() 必须确保把 takeId、takeCode 回填到 takeDeliveryDO
        // =========================================================
        takeDeliveryService.create(takeDeliveryDO, infoList);

        // =========================================================
        // Step 8：构造设备事件 DeviceEventDTO，并下发“开补货门”指令
        // ---------------------------------------------------------
        // 业务语义：
        // - 这是员工取货动作（STAFF_TAKE）
        // - 同时需要设备执行 OPEN_RESTOCK（打开补货门/补货仓门）
        //
        // 关键字段：
        // - takeCode：用于业务链路追踪（本次取货的业务编码）
        // - takeId  ：用于关联落库记录主键
        // - DeviceCommandDTO：
        //    - event：DeviceEventEnum.STAFF_TAKE
        //    - cmd  ：DeviceCommandEnum.OPEN_RESTOCK
        //    - imei ：cabinet.getChipImei()（设备真实IMEI）
        // =========================================================
        DeviceEventDTO eventDTO = new DeviceEventDTO(
                takeDeliveryDO.getTakeCode(),
                takeDeliveryDO.getTakeId(),
                null,
                new DeviceCommandDTO(
                        DeviceEventEnum.STAFF_TAKE.name(),
                        DeviceCommandEnum.OPEN_RESTOCK.name(),
                        cabinet.getChipImei()
                )
        );

        // =========================================================
        // Step 9：按柜型决定事件下发方式
        // ---------------------------------------------------------
        // 你们这里的逻辑：
        // - 如果是 HYGIENE（湿厕纸机/湿巾柜？）：走 addEvent（可能进入事件队列，异步串行）
        // - 否则：直接 executeEvent（可能同步立刻执行）
        //
        // 这通常用于：
        // - 某些柜型必须“事件队列化”，避免并发指令冲突
        // =========================================================
        if (cabinet.getTypeCode().equals(ContainerTypeEnum.HYGIENE.getTypeCode())) {
            DeviceCommandEngine.addEvent(eventDTO);
        } else {
            DeviceCommandEngine.executeEvent(eventDTO);
        }

        // =========================================================
        // Step 10：发布“格子状态更新事件”——把所有格子置空 EMPTY
        // ---------------------------------------------------------
        // 这里通过 SpringEventBus 发布 ContainerCellUpdateEvent：
        // - 构造一个 ContainerDO(containerId, cellDtoList)
        // - cellDtoList：把每个格子的 ordinal 提取出来，状态改为 EMPTY
        //
        // 第二个参数 false：通常代表是否立即同步/是否强制（需要结合你们事件定义）
        // =========================================================
        SpringEventBus.getInstance().publish(
                new EventData<>(
                        new ContainerCellUpdateEvent(
                                Lists.newArrayList(
                                        new ContainerDO(
                                                cabinet.getContainerId(),
                                                priceBOList.stream()
                                                        .map(a -> new ContainerCellDTO(
                                                                a.getCell().getOrdinal(),
                                                                CellUpdateEnum.EMPTY
                                                        ))
                                                        .collect(Collectors.toList())
                                        )
                                ),
                                false
                        )
                )
        );

        // =========================================================
        // Step 11：发布“库存数量变更事件”——把库存扣减为 0（清空）
        // ---------------------------------------------------------
        // StorageQuantityEvent 参数：
        // - belongId：归属维度（通常用于统计/库存中心）
        // - List<StorageProductDTO>：每个商品一条库存变化
        //
        // 你们这里构造的 StorageProductDTO 字段（按你给的代码推断）：
        // - productId
        // - BigDecimal.ZERO                           ：某个“增加量/入库量”（此处为0）
        // - productQuantity                           ：某个“减少量/出库量”（这里用当前库存）
        // - BigDecimal.ZERO                           ：某个“其他维度变化量”（0）
        // - -productQuantity                          ：净变化（负数表示扣减）
        //
        // 最终语义：把该柜子里所有商品库存一次性扣减到 0
        // =========================================================
        SpringEventBus.getInstance().publish(
                new EventData<>(
                        new StorageQuantityEvent(
                                cabinet.getBelongId(),
                                bo.getCellPriceList().stream()
                                        .map(a -> new StorageProductDTO(
                                                a.getCell().getProductId(),
                                                BigDecimal.ZERO,
                                                BigDecimal.valueOf(a.getCell().getProductQuantity()),
                                                BigDecimal.ZERO,
                                                BigDecimal.valueOf(a.getCell().getProductQuantity()).negate()
                                        ))
                                        .collect(Collectors.toList())
                        )
                )
        );
    }

    /**
     * @param qrcode 二维码信息
     * @return Cabinet 货柜信息
     * @Title handleQRCode
     * @Intro 处理二维码信息
     * @Date 2024-06-10 21:56:04.860
     */
    private ContainerDO validateContainer(String qrcode) {
        ContainerDO cabinet = cabinetService.getByQrcode(qrcode);
        ServiceException.throwException(cabinet == null, "找不到货柜二维码:" + qrcode);
        CabinetValidate.checkCabinetBind(cabinet.getAgentId());
        String chip = cabinet.getChipImei();
        DeviceCommandEngine.validateOnline(chip);
        Long belongId = SystemContext.getBelongId();
        Assert.isTrue(BeanUtils.isNotNull(belongId), "请先登录");
        // 判断员工是否能打开对应的货柜
        BelongDO belong = BaseCache.getBelong(belongId);
        if ((SystemContext.isAgent() && !cabinet.getAgentId().equals(belong.getAgentId())) ||
                (!SystemContext.isAgent() && !cabinet.getSiteId().equals(belong.getSiteId())))
            throw new ServiceException(HTTPStatus.FORBIDDEN, "您没有权限打开此柜子");
        CabinetValidate.checkAuthority(cabinet.getSiteId(), cabinet.getAgentId());
        return cabinet;
    }


    /**
     * 补充货柜信息
     *
     * @param vo
     * @param cabinet
     */
    public void fillCabinetVO(CabinetScanVO vo, ContainerDO cabinet) {
        Long cabinetId = cabinet.getContainerId();
        Long belongId = cabinet.getBelongId();
        logs.info("【货柜详情】货柜ID:{},所属ID:{}", cabinetId, belongId);
        ContainerPriceBO bo = CabinetCache.getCabinetPrice(cabinet.getChipImei());
        List<CabinetCellVO> voList = ContainerConvert.BOToVO(bo);
        logs.info("【查看货柜】货柜格子信息：{}", voList);
        int emptyQuantity = 0;
        int productQuantity = 0;
        int ceilingQuantity = 0;
        for (CabinetCellVO cell : voList) {
            emptyQuantity = emptyQuantity + (cell.getCeilingQuantity() - cell.getProductQuantity());
            productQuantity += cell.getProductQuantity();
            ceilingQuantity += cell.getCeilingQuantity();
        }
        vo.setCoulomb(cabinet.getBattleLevel() + "%");
        vo.setCells(voList);
        vo.setEmptyQuantity(emptyQuantity);
        vo.setProductQuantity(productQuantity);
        vo.setCeilingQuantity(ceilingQuantity);
    }


    /**
     * @Title handleStock
     * @Desc 员工补货 商品补货入库
     * @Date 2024-09-14 16:05:56.097
     */
    private void handleStock(CabinetCacheDTO cabinet, List<CabinetCargoInfoDTO> infoDTOList) {
        List<StorageProductDTO> dtoList = infoDTOList.stream().map(a -> {
            StorageProductDTO detail = new StorageProductDTO();
            BigDecimal productNums = BigDecimal.valueOf(a.getCargoNums());
            detail.setProductId(a.getProductId());
            detail.setUsableStock(productNums.negate());
            detail.setFrozenStock(productNums);
            return detail;
        }).collect(Collectors.toList());
        SpringEventBus.getInstance().publishAsync(new EventData<>(new StorageQuantityEvent(cabinet.getBelongId(), dtoList)));
        LoginInfo loginInfo = SystemContext.getUser();
        for (CabinetCargoInfoDTO dto : infoDTOList) {
            Long productId = dto.getProductId();
            StockDO stock = stockService.select(new StockSelectQueryBO(cabinet.getBelongId(), productId));
            if (BeanUtils.isNotNull(stock)) {
                BigDecimal warmValue = stock.getWarmValue();
                BigDecimal usableStock = stock.getUsableStock();
                logs.info("【预警消息】预警值:{},可用库存:{}", warmValue, usableStock);
                if (DecimalUtils.more(warmValue, usableStock)) {
                    loginInfo.setBelongId(cabinet.getBelongId());
                    GuavaEventBus.post(new StockWarmNoticeEvent(loginInfo, productId));
                }
            }
        }
    }

    /**
     * 根据货柜二维码解绑货柜（入口方法）
     *
     * 典型场景：
     * - 员工/运维在后台或管理端对某个货柜做“解绑”操作
     * - 解除货柜与站点/代理/设备/业务关系（具体解绑范围由 cabinetBusiness.unbindCabinet 决定）
     *
     * 重要说明：
     * - 本方法只负责：通过二维码找到货柜 -> 取出 containerId -> 交给业务层做批量解绑
     * - 真正的“解绑细节”（例如清理绑定关系、更新数据库状态、清缓存、写日志、发事件等）
     *   都在 cabinetBusiness.unbindCabinet(containerIds) 内部完成
     */
    public void unbindCabinet(String qrcode) {

        // 1) 通过二维码查询货柜聚合对象 CabinetBO
        //    CabinetBO 通常是“货柜聚合信息”的承载对象，里面可能包含：
        //    - 货柜主表 ContainerDO（bo.getCabinet()）
        //    - 货柜格子/货道信息（cellList）
        //    - 价格/商品/代理信息等（取决于 select 的实现）
        //
        //    这里用 CabinetSelectQueryBo.builder().qrcode(qrcode).build()
        //    表示查询条件只按二维码过滤（二维码应是唯一的）
        CabinetBO bo = cabinetService.select(
                CabinetSelectQueryBo.builder()
                        .qrcode(qrcode)
                        .build()
        );

        // 2) 断言：必须查询到货柜信息，否则直接抛业务异常
        //    BeanUtils.isNotNull(bo) 用于判空（你们项目自定义的工具类）
        //    Assert.isTrue(...) 若条件不成立则抛出异常（通常是 ServiceException 或 IllegalArgumentException）
        //
        //    ErrorEnum.BUSINESS_712001.getText()：
        //    - 业务错误码/错误文案
        //    - 从命名来看：大概率表示“未找到货柜 / 二维码无效 / 货柜不存在”
        Assert.isTrue(BeanUtils.isNotNull(bo), ErrorEnum.BUSINESS_712001.getText());

        // 3) 从聚合对象中取出货柜主实体，再获取 containerId（货柜ID）
        //    bo.getCabinet() 一般返回 ContainerDO（货柜主表对象）
        //    getContainerId() 是货柜主键/唯一ID
        Long containerId = bo.getCabinet().getContainerId();

        // 4) 交给业务层做真正解绑
        //    unbindCabinet 的入参是 List<Long>，说明它支持批量解绑
        //    这里用 Lists.newArrayList(containerId) 把单个ID包装成集合，复用业务层批量逻辑
        //
        //    注意：解绑过程中通常会涉及：
        //    - 清除货柜与站点/代理/设备/员工的绑定关系
        //    - 更新货柜状态（例如：未绑定/待绑定）
        //    - 清理缓存（CabinetCache/DeviceInfoCache等）
        //    - 写操作日志/补货记录/事件通知等
        //    这些都应当在 cabinetBusiness.unbindCabinet 内部完成
        cabinetBusiness.unbindCabinet(Lists.newArrayList(containerId));
    }


    public String scanCodeViewContainerByImei(String imei) {
        ContainerDO domain =cabinetService.getByImei(imei);
        Assert.isTrue(BeanUtils.isNotNull(domain), ErrorEnum.BUSINESS_712001.getText());
        return domain.getQrcode();

    }


    private String buildSessionKey(String imei, String maintainCode, String qrcode, Long userId) {
        String middle = StringUtils.isNotBlank(maintainCode) ? maintainCode : qrcode;
        if (middle == null) middle = "NA";
        middle = middle.replace(':','_');
        return imei + "::" + middle + "::" + (userId == null ? -1L : userId);
    }

    private static Long toLong(Object v) {
        if (v == null) return null;
        if (v instanceof Number) return ((Number) v).longValue();
        try { return Long.parseLong(String.valueOf(v)); } catch (Exception e) { return null; }
    }

    private static Integer toInt(Object v) {
        if (v == null) return null;
        if (v instanceof Number) return ((Number) v).intValue();
        try { return Integer.parseInt(String.valueOf(v)); } catch (Exception e) { return null; }
    }

    /** 兜底：从事件 JSON 中解析电量字段（battleLevel / batteryLevel 任取其一） */
    private Integer parseBattleLevel(String json) {
        try {
            if (StringUtils.isBlank(json)) return null;
            JsonNode n = new ObjectMapper().readTree(json);
            if (n.has("battleLevel") && !n.get("battleLevel").isNull()) {
                return n.get("battleLevel").asInt();
            }
            if (n.has("batteryLevel") && !n.get("batteryLevel").isNull()) {
                return n.get("batteryLevel").asInt();
            }
        } catch (Exception ignore) {}
        return null;
    }

}