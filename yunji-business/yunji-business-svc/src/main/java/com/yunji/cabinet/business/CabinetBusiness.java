package com.yunji.cabinet.business;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.yunji.base.business.MemberBusiness;
import com.yunji.base.cache.BaseCache;
import com.yunji.cabinet.bo.*;
import com.yunji.cabinet.cache.CabinetCache;
import com.yunji.cabinet.consumer.CabinetConsumer;
import com.yunji.cabinet.context.calculate.CabinetCalculate;
import com.yunji.cabinet.context.convert.ContainerConvert;
import com.yunji.cabinet.device.DeviceCommandEngine;
import com.yunji.cabinet.device.DeviceInfoCache;
import com.yunji.cabinet.device.factory.DeviceStrategyFactory;
import com.yunji.cabinet.domain.*;
import com.yunji.cabinet.dto.*;
import com.yunji.cabinet.dto.device.CabinetCargoInfoDTO;
import com.yunji.cabinet.enums.CabinetScanActionEnums;
import com.yunji.cabinet.enums.UseStatus;
import com.yunji.cabinet.event.ContainerCellCreateEvent;
import com.yunji.cabinet.event.ContainerCellUpdateEvent;
import com.yunji.cabinet.params.SpecificUpgradeCabinetParam;
import com.yunji.cabinet.service.ICabinetTemplateService;
import com.yunji.cabinet.service.impl.ContainerCycleService;
import com.yunji.cabinet.service.impl.ContainerService;
import com.yunji.cabinet.service.impl.DeviceService;
import com.yunji.cabinet.vo.CabinetCycleVO;
import com.yunji.cabinet.vo.ContainerProductDetailVO;
import com.yunji.cabinet.vo.ContainerProductVO;
import com.yunji.cabinet.vo.SpecificUpgradeCabinetVO;
import com.yunji.common.base.BaseBusiness;
import com.yunji.common.cache.LockUtil;
import com.yunji.common.constant.LockCacheConstant;
import com.yunji.common.constant.LogicCode;
import com.yunji.common.enums.common.ErrorEnum;
import com.yunji.common.enums.common.UserType;
import com.yunji.common.event.SpringEventBus;
import com.yunji.common.event.entity.EventData;
import com.yunji.common.exception.ServiceException;
import com.yunji.common.model.cache.CabinetCacheDTO;
import com.yunji.common.model.domain.AgentDO;
import com.yunji.common.model.domain.BelongDO;
import com.yunji.common.model.dto.LoginInfo;
import com.yunji.common.model.dto.ModelBaseDTO;
import com.yunji.common.model.enums.CellUpdateEnum;
import com.yunji.common.utils.ConvertDataUtil;
import com.yunji.common.utils.JsonUtil;
import com.yunji.common.utils.StringUtils;
import com.yunji.common.utils.TimeUtils;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.hygiene.entity.dto.DeviceDetailInfoDTO;
import com.yunji.hygiene.entity.dto.DeviceInfoDTO;
import com.yunji.product.bo.ProductAgentSelectQueryBO;
import com.yunji.product.bo.ProductOrderBO;
import com.yunji.product.domain.ProductAgentDO;
import com.yunji.product.service.IProductAgentService;
import com.yunji.storage.dto.StorageFiledDTO;
import com.yunji.storage.dto.StorageProductDTO;
import com.yunji.storage.event.StorageQuantityEvent;
import com.yunji.system.context.SystemContext;
import com.yunji.system.service.TokenService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
public class CabinetBusiness extends BaseBusiness {

    @Resource
    ContainerService cabinetService;

    @Resource
    ICabinetTemplateService templateService;

    @Resource
    IProductAgentService productAgentService;

    @Resource
    TokenService tokenService;

    @Resource
    private ContainerCycleService containerCycleService;

    @Resource
    private DeviceService deviceService;
    @Autowired
    private CabinetConsumer cabinetConsumer;
    @Resource
    private MemberBusiness memberBusiness;

    public void handleParam(StorageFiledDTO param) {
        LoginInfo user = tokenService.getUser();
        Long belongId = user.getBelongId();
        String userType = user.getUserType();
        String userText = UserType.getText(userType);
        param.setBindSearch(LogicCode.NO);
        logs.info("【货柜参数】当前用户所属ID:{}, 用户类型={}:{}", belongId, userType, userText);
        if (UserType.AGENT.getCode().equals(userType)) {
            param.setParentId(belongId);
        }
        if (UserType.SITE.getCode().equals(userType)) {
            param.setBelongId(belongId);
        }
    }

    /**
     * @Title create
     * @Desc 新增货柜
     * @Date 2024-04-08 16:52:16
     * @Param container 货柜信息
     */
    public Long create(ContainerDO create) {
        // 获取经理用户信息
        String chipIMEI = create.getChipImei();
        CabinetCheckBO params = new CabinetCheckBO();
        params.setChipImei(chipIMEI);
        // 判断芯片是否被占用
        Assert.isTrue(cabinetService.checkCabinet(params), "货柜芯片已存在");
        // 随机生成qrcode
        //cabinetService.deleteAndCreateNew(null, create, null);
        return create.getContainerId();
    }

    /**
     * @Title update
     * @Desc 修改货柜
     * @Date 2024-04-08 16:55:09
     * @Param cabinet 货柜信息Ca
     */
    public void update(ContainerUpdateDTO modify) {
        Long cabinetId = modify.getContainerId();
        CabinetBO bo = cabinetService.select(cabinetId);
        Assert.isTrue(BeanUtils.isNotNull(bo), "未找到货柜信息");
        ContainerDO update = new ContainerDO();
        BeanUtils.clone(modify, update);
        SpringEventBus.getInstance().publish(new EventData<>(new ContainerCellUpdateEvent(
                Lists.newArrayList(handleReserve(update, modify.getCells(), modify.isEmpty()))
        )));
        if (modify.getSiteId() != null && !modify.getSiteId().equals(bo.getCabinet().getSiteId())) {
            batchChange(new CabinetChangeDTO(modify.getSiteId(), modify.getLocationId()
                    , Lists.newArrayList(bo.getCabinet().getContainerId()), modify.getTemplateId()
                    , modify.getCells(), modify.isEmpty()));
        }
    }

    public void appUpdateContainer(ContainerUpdateDTO dto) {
        if (dto.getTemplateId() != null) {
            CabinetTemplateBO templateBO = templateService.select(dto.getTemplateId());
            dto.setCells(templateBO.getCellList().stream().map(a -> {
                ContainerCellDTO cell = new ContainerCellDTO();
                cell.setProductId(a.getProductId());
                cell.setOrdinal(a.getOrdinal());
                return cell;
            }).collect(Collectors.toList()));
        }
        update(dto);
    }

    /**
     * @Title delete
     * @Desc 删除货柜信息
     * @Date 2024-04-08 18:11:15
     * @Param ids 货柜ID集合
     */
    public void delete(Long... ids) {
        // 删除货柜 解除占用库存
        for (Long id : ids) {
            CabinetBO bo = cabinetService.select(id);
            List<ContainerCell> cells = bo.getCellList();
            if (BeanUtils.isNull(cells)) {
                continue;
            }
            Long belongId = bo.getCabinet().getBelongId();
            Assert.isTrue(BeanUtils.isNotNull(belongId), ErrorEnum.BUSINESS_121005.getText());
            SpringEventBus.getInstance().publishAsync(new EventData<>(new StorageQuantityEvent(belongId,
                    cells.stream().map(a -> new StorageProductDTO(a.getProductId(),
                            BigDecimal.ZERO,
                            BigDecimal.valueOf(a.getProductQuantity()),
                            BigDecimal.ZERO,
                            BigDecimal.valueOf(a.getProductQuantity()).negate())).collect(Collectors.toList()))));
            AgentDO agentDTO = BaseCache.getAgent(bo.getCabinet().getAgentId());
            Assert.isTrue(BeanUtils.isNotNull(agentDTO), "未找到代理信息");
        }
        Assert.isTrue(BeanUtils.isNotNull(ids), "删除失败,ids为null");
        cabinetService.deleteAndCreateNews(Arrays.asList(ids), null);
    }


    /**
     * @Title batchSetProduct
     * @Desc 批量设置商品
     * @Date 2024-09-07 10:37:43.985
     */
    public void batchSetProduct(SetProductDTO dto) {
        LoginInfo user = tokenService.getUser();
        Long belongId = user.getBelongId();
        String userType = user.getUserType();
        Long siteId = dto.getSiteId();
        if (Objects.equals(UserType.SITE.getCode(), userType)) {
            BelongDO belong = BaseCache.getBelong(belongId);
            siteId = belong.getSiteId();
        } else {
            Assert.isTrue(BeanUtils.isNotNull(siteId), "请上传站点ID");
        }
        Long[] containerIds = dto.getContainerIds();
        Long templateId = dto.getTemplateId();
        List<ContainerCellDTO> cells = dto.getCells();
        Assert.isTrue(BeanUtils.isNotNull(containerIds), "请上传货柜ID");
        Assert.isTrue(BeanUtils.isNotNull(templateId), "请上传模板ID");
        Assert.isTrue(BeanUtils.isNotNull(cells), "请上传商品信息");
        // 检验商品授权
        List<Long> productIds = cells.stream().map(ContainerCellDTO::getProductId).collect(Collectors.toList());
        for (Long productId : productIds) {
            ProductAgentDO select = productAgentService.select(ProductAgentSelectQueryBO.builder().productId(productId)
                    .status(LogicCode.NO).mangerId(siteId).build());
            Assert.isTrue(BeanUtils.isNotNull(select), "缺少商品授权");
        }
        List<ContainerDO> modifyContainers = Lists.newArrayList();
        for (Long containerId : containerIds) {
            // 直接修改格子信息 不删除再新增
            //FIXME 库存未作处理
            ContainerDO update = new ContainerDO();
            update.setContainerId(containerId);
            update.setTemplateId(templateId);
            modifyContainers.add(handleReserve(new ContainerDO(containerId), dto.getCells(), dto.isEmpty()));
        }
        SpringEventBus.getInstance().publish(new EventData<>(new ContainerCellUpdateEvent(modifyContainers)));
    }

    public ContainerDO handleReserve(ContainerDO containerDO, List<ContainerCellDTO> cells, boolean empty) {
        if (CollectionUtils.isEmpty(cells))
            cells = Lists.newArrayList();
        cells.forEach((a -> a.setCellUpdate(empty ?
                CellUpdateEnum.EMPTY : CellUpdateEnum.ORIGIN)));
        containerDO.setModifyCellList(cells);
        return containerDO;
    }

    /**
     * @Title unbindCabinet
     * @Desc 解绑货柜（支持批量）
     * @Date 2024-10-24 13:53:09.868
     *
     * 核心语义（结合你这段实现来看）：
     * 1）入参是“要解绑的货柜ID列表”
     * 2）对每个货柜：
     *    - 读取当前货柜聚合信息（CabinetBO：主柜 + 格子/商品数量等）
     *    - 校验 belongId 存在：只有“已归属”的货柜才允许解绑（否则认为不可解绑）
     *    - 组装一个新的 ContainerDO（create），用于后续创建“新的柜记录/占位柜记录”（名字重置、状态置为停用等）
     *    - 对库存做异步事件：把格子里的商品数量从库存里扣减（数量负数），相当于“解绑时把库存清零/扣回”
     * 3）循环结束后，发布 ContainerCellCreateEvent：
     *    - 将 containerIds + createList 一并带出去
     *    - 由事件监听器完成“创建新柜记录 + 格子重建/复制”等后置操作（你们这里最后一个参数 false 代表的含义由事件定义决定）
     *
     * 注意点：
     * - 该方法没有直接操作数据库，而是“组装数据 + 发事件”，属于事件驱动的最终一致性模式
     * - cabinet.setDelFlag(LogicCode.NO) 这一行只改了内存对象，是否落库取决于后续事件/监听器是否更新原柜
     * - 库存处理是异步 publishAsync：可能与解绑主流程并发执行，失败需要补偿/重试/告警
     */
    public void unbindCabinet(List<Long> containerIds) {

        // 用于收集“新建柜子记录”的列表（每个被解绑的柜子，都会生成一个对应的 create 对象）
        // 最后通过事件一次性发布出去，由监听器批量落库/创建格子等
        List<ContainerDO> createList = Lists.newArrayList();

        // 遍历每一个要解绑的货柜ID（支持批量解绑）
        for (Long containerId : containerIds) {

            // 1) 查询货柜聚合信息 CabinetBO
            //    cabinetService.select(containerId) 通常返回：
            //    - bo.getCabinet()：货柜主表 ContainerDO
            //    - bo.getCellList()：格子/货道信息（包含每格的商品ID、数量等）
            CabinetBO bo = cabinetService.select(containerId);

            // 2) 取出货柜主对象（当前要解绑的货柜记录）
            ContainerDO cabinet = bo.getCabinet();

            // 3) belongId：归属ID（可能是站点/代理/商户/组织等维度的归属）
            //    你们这里把 belongId 作为“是否允许解绑”的关键条件：
            //    - belongId 为空：认为“当前货柜不可进行解绑操作”
            //    - belongId 不为空：说明该柜当前处于某个归属下，允许做解绑/回收
            Long belongId = cabinet.getBelongId();
            Assert.isTrue(BeanUtils.isNotNull(belongId), "当前货柜不可进行解绑操作");

            // 4) 构建一个新的 ContainerDO（create）
            //    从字段赋值来看：这不是“修改原柜”，而是准备“创建一条新的柜记录”
            //    用途通常是：
            //    - 解绑后保留原柜的硬件信息（IMEI/SN/二维码/格口数等）
            //    - 但状态置为停用（DISUSE），名字重置（柜+时间）
            //    - 后续可能用于工厂再入库/重新绑定/重新投放
            ContainerDO create = new ContainerDO();

            // 4.1 新柜名称：柜 + 当前时间（用于避免重名）
            //     TimeUtils.dateTimeNow()：通常返回 yyyyMMddHHmmss 或 yyyy-MM-dd HH:mm:ss 这类字符串
            create.setContainerName("柜" + TimeUtils.dateTimeNow());

            // 4.2 继承原柜的格口/货道数量
            create.setNums(cabinet.getNums());

            // 4.3 继承原柜二维码（注意：二维码是否允许重复/是否唯一，需要你们数据模型支持）
            //     如果二维码必须唯一，创建新记录复用二维码可能会冲突；
            //     如果你们的逻辑是“原柜记录后续会被替换/迁移/软删”，那复用才成立。
            create.setQrcode(cabinet.getQrcode());

            // 4.4 继承原柜硬件标识：IMEI / SN
            create.setChipImei(cabinet.getChipImei());
            create.setChipSn(cabinet.getChipSn());

            // 4.5 使用状态置为停用（DISUSE）
            //     语义：解绑后的柜子暂不可被业务侧使用（避免继续下单/开门等）
            create.setUseStatus(UseStatus.DISUSE.getCode());

            // 4.6 继承柜型编码：typeCode（用于后续判断能力/策略）
            create.setTypeCode(cabinet.getTypeCode());

            // 5) 标记原柜 delFlag
            //    这里写的是 cabinet.setDelFlag(LogicCode.NO)
            //    - 从命名看：NO 通常代表“未删除”
            //    - 但你写在解绑里会有点反直觉：解绑一般要“软删/解绑标记/归属置空”等
            //    - 这里可能是你们 LogicCode.NO 的语义不是“未删除”，而是“未绑定/无效/重置”之类
            //    - 或者这是一个历史遗留/写反了（需要结合 delFlag 的枚举含义确认）
            // 注意：这里只改了内存对象，并没有 update；是否最终落库取决于事件监听器或后续代码。
            cabinet.setDelFlag(LogicCode.NO);

            // 6) 货柜库存处理（异步事件）
            //    注释：// 货柜库存 未作处理 库存改为单个处理再做处理
            //    但你这里实际已经“发了库存扣减事件”，属于“通过事件把库存扣掉”：
            //
            //    StorageQuantityEvent(belongId, List<StorageProductDTO>)
            //    对每个格子 a：
            //      - productId：格子里的商品ID
            //      - BigDecimal.valueOf(a.getProductQuantity()).negate()：扣减数量（负数）
            //
            //    这里的构造参数（4个 BigDecimal + negate）含义要看 StorageProductDTO 字段定义，
            //    但从赋值模式可推断：
            //      - 当前库存/变更量/冻结量/出入库量 等不同维度
            //    你这里核心目的：把该柜子里“现有商品数量”从归属方库存中扣掉，等价于解绑时清空库存。
            //
            //    publishAsync：异步发布 -> 不阻塞当前解绑主流程
            //    风险：如果库存事件失败，解绑仍会继续，可能造成库存不一致，需要补偿/重试/告警。
            SpringEventBus.getInstance().publishAsync(
                    new EventData<>(
                            new StorageQuantityEvent(
                                    cabinet.getBelongId(), // 归属方ID（库存归属）
                                    bo.getCellList()
                                            .stream()
                                            .map(a -> new StorageProductDTO(
                                                    a.getProductId(),                              // 商品ID
                                                    BigDecimal.ZERO,                               // 具体含义需看DTO字段：这里给0
                                                    BigDecimal.valueOf(a.getProductQuantity()),    // 具体含义需看DTO字段：这里放入“当前数量”
                                                    BigDecimal.ZERO,                               // 具体含义需看DTO字段：这里给0
                                                    BigDecimal.valueOf(a.getProductQuantity()).negate() // 扣减数量（负数），清空库存
                                            ))
                                            .collect(Collectors.toList())
                            )
                    )
            );

            // 7) 收集 create 对象，最后统一发布“创建格口/新柜记录”的事件
            createList.add(create);
        }

        // 8) 发布“货柜格口创建/重建”事件（同步）
        //    ContainerCellCreateEvent(containerIds, createList, false)
        //    推测用途：
        //    - 根据 containerIds 找到原柜的格口结构
        //    - 使用 createList 对应的新柜信息进行创建/复制
        //    - false 可能代表：是否覆盖/是否初始化默认商品/是否立即生效 等
        //
        //    publish（同步）意味着：事件处理可能在当前线程执行（或至少会等待发布完成）
        //    若监听器耗时较长，解绑接口会变慢；但也更容易保证“核心数据创建”先完成。
        SpringEventBus.getInstance().publish(
                new EventData<>(
                        new ContainerCellCreateEvent(containerIds, createList, false)
                )
        );
    }

    /*------------------------------------------ 搜索栏 ------------------------------------------*/

    /**
     * @param name 货柜名称
     * @Title searchName
     * @Desc 货柜名称匹配搜索
     * @Date 2024-08-29 14:01:02.250
     */
    public List<String> searchName(String name) {
        Assert.isTrue((name.length() <= 15), "输入的货柜名称不合规");
        StorageFiledDTO param = new StorageFiledDTO();
        param.setContainerName(name);
        param.setSearchFiled("c.container_name");
        handleParam(param);
        List<String> list = cabinetService.searchTableField(param);
        return BeanUtils.isNotNull(list) ? list : new ArrayList<>();
    }

    /**
     * @param siteName 网点名称
     * @Title searchSiteName
     * @Desc 网点名称匹配
     * @Date 2024-08-29 14:01:39.781
     */
    public List<String> searchSiteName(String siteName) {
        Assert.isTrue((siteName.length() <= 15), "输入的网点名称不合规");
        StorageFiledDTO param = new StorageFiledDTO();
        param.setSiteName(siteName);
        param.setSearchFiled("ts.site_name");
        handleParam(param);
        List<String> list = cabinetService.searchTableField(param);
        return BeanUtils.isNotNull(list) ? list : Collections.emptyList();
    }

    /**
     * @param agentName 代理名称
     * @Title searchAgentName
     * @Desc 代理名称匹配
     * @Date 2024-08-29 14:02:12.997
     */
    public List<String> searchAgentName(String agentName) {
        Assert.isTrue((agentName.length() <= 15), "输入的代理商名称不合规");
        StorageFiledDTO param = new StorageFiledDTO();
        param.setAgentName(agentName);
        param.setSearchFiled("au.agent_name");
        handleParam(param);
        List<String> list = cabinetService.searchTableField(param);
        return BeanUtils.isNotNull(list) ? list : Collections.emptyList();
    }

    public List<CabinetCycleVO> cyclePageList(CabinetCycleDTO dto) {
        return containerCycleService.cyclePageList(dto);
    }

    /**
     * =======================================
     * 2）Business：扫码记录创建/更新（核心）
     * =======================================
     * 目标：对一次扫码行为进行统计与落库
     *
     * 说明：
     * - scanCode：一次扫码行为的唯一标识（幂等关键字段）
     * - actionType：本次扫码行为类型（下单/查商品/在线/点击购买/离线等）
     * - qrCode：货柜二维码（用于定位货柜）
     * - productId/orderId：某些 actionType 下才需要
     *
     * 并发：
     * - 同一个 scanCode 可能被前端重复提交（网络抖动、重试、用户狂点、客户端 bug）
     * - 所以这里使用 Redis 分布式锁，保证同一 scanCode 的写入是串行/幂等的
     */
    public boolean createScanMsg(CabinetScanCreateDTO dto) {

        // 【1】取扫码唯一标识：后续作为锁Key、查询Key、落库Key
        String scanCode = dto.getScanCode();

        // 【2】构造分布式锁 Key
        // 例：CABINET_SCAN_MSG_LOCK:scan_xxx
        // 目的：同一个 scanCode 在同一时间只允许一个线程进入核心逻辑，防止重复写、重复计数
        String lockCode = LockCacheConstant.CABINET_SCAN_MSG_LOCK + scanCode;

        try {
            // 【3】尝试获取分布式锁
            // tryLock(lockKey, waitSeconds, expireSeconds)
            // - wait=20：最多等待 20 秒获取锁（避免并发时直接失败）
            // - expire=60：锁60秒自动过期，避免异常导致死锁
            boolean b = LockUtil.tryLock(lockCode, 20, 60);

            // 注意：如果 b==false，表示没有拿到锁（有人正在处理同一个 scanCode）
            // 你当前逻辑会“直接跳过核心逻辑，最后 return true”。
            // 这会导致“并发情况下，本请求也返回成功，但实际上什么都没做”——是否符合预期要看业务定义。
            // 常见做法：没拿到锁 -> return false 或抛“处理中请稍后”，你可以后续优化。
            if (b) {

                // 【4】查询该 scanCode 是否已有扫码记录（用于判断“首次扫码”还是“重复扫码/补充动作”）
                // - null：第一次出现，需要创建 ContainerScanDO
                // - not null：已有记录，需要更新统计字段/尝试游客回绑
                ContainerScanDO scanMsg = cabinetService.getScanMsg(scanCode);

                // 【5】根据二维码查询货柜信息（柜子主信息 + 格子列表）
                // 目的：扫码必须能定位到“哪个货柜、哪个设备IMEI、有哪些货道/库存”
                CabinetBO cabinetBO = cabinetService.select(
                        CabinetSelectQueryBo.builder().qrcode(dto.getQrCode()).build()
                );

                // 【6】货柜不存在：直接抛业务异常
                // "没有找到货柜" + cabinetBO：这里 cabinetBO 为 null，字符串会变成 "没有找到货柜null"
                ServiceException.throwException(cabinetBO == null, "没有找到货柜" + cabinetBO);

                // 【7】取货柜实体对象（包含 containerId、chipImei、battleStatus 等）
                ContainerDO cabinet = cabinetBO.getCabinet();

                // 【8】取格子列表（货道/格子信息）
                // 每个 ContainerCell 通常包含：
                // - productQuantity：该货道商品数量
                // - deviceQuantity：红外/检测数量（为0可能表示“检测不到货”）
                List<ContainerCell> cellList = cabinetBO.getCellList();

                /**
                 * =====================================================
                 * 9）首次扫码：scanMsg == null -> 创建 ContainerScanDO
                 * =====================================================
                 */
                if (scanMsg == null) {

                    // 【9.1】拿当前登录用户（可能为 null，因为接口 @Anonymous，游客也能调用）
                    // 如果 SystemContext.getUser() 为空，则构造一个“游客用户”占位对象
                    LoginInfo wechatUser = Optional.ofNullable(SystemContext.getUser()).orElseGet(() -> {
                        LoginInfo loginInfo = new LoginInfo();
                        loginInfo.setUserId(-1L);          // -1 表示游客（你们约定）
                        loginInfo.setPhone("-");           // 游客无手机号
                        loginInfo.setNickname("游客");      // 昵称默认“游客”
                        loginInfo.setCreateTime(new Date());// 游客创建时间用当前时间兜底
                        return loginInfo;
                    });

                    // 【9.2】统计柜子总库存：把每个货道的 productQuantity 相加
                    // 等价：sum(cell.productQuantity)
                    // reduce(0, Integer::sum) 从0开始累计
                    Integer reduce = cellList.stream()
                            .map(ContainerCell::getProductQuantity)
                            .reduce(0, Integer::sum);

                    // 【9.3】红外/检测状态：如果有任何一个货道 deviceQuantity == 0，则认为红外异常/缺货检测触发
                    // infraredStatus：
                    // - 1：检测为“异常/缺货/红外触发”（你们这里定义为：存在 deviceQuantity==0）
                    // - 0：检测正常
                    int infraredStatus = cellList.stream()
                            .anyMatch(a -> a.getDeviceQuantity() == 0) ? 1 : 0;

                    /**
                     * 【9.4】创建扫码记录对象 ContainerScanDO
                     *
                     * 你这里 new ContainerScanDO(...) 参数较多，属于“聚合统计模型”：
                     * - scanCode：扫码唯一标识
                     * - userId/phone/nickname：扫码用户（游客/正式用户）
                     * - containerId/chipImei：关联货柜与设备
                     * - orderTimes/queryProductTimes/clickBuy/onlineStatus 等：行为统计字段
                     * - battleStatus：货柜当前运营状态（如：对战/营业状态）
                     * - reduce：总库存
                     * - inStockStatus：你们用库存+红外组合推导的“柜子是否有货”
                     * - infraredStatus：红外检测状态
                     * - newUserFlag：是否新用户（注册 <= 5 天）
                     */
                    scanMsg = new ContainerScanDO(
                            // 基础关联信息
                            scanCode,
                            wechatUser.getUserId(),
                            wechatUser.getPhone(),
                            wechatUser.getNickname(),
                            cabinet.getContainerId(),
                            cabinet.getChipImei(),

                            // 行为统计初始化（这里两个 0 大概率对应：下单次数/查询次数等，具体看 DO 构造器字段顺序）
                            0,
                            0,

                            // 柜子状态（业务字段）
                            cabinet.getBattleStatus(),

                            // 总库存
                            reduce,

                            // 【库存+红外】推导“是否有货”的综合状态：
                            // - (reduce > 0 && infraredStatus == 0) ：库存>0 且红外正常 => 有货
                            // - (reduce == 0 && infraredStatus == 1) ：库存=0 且红外触发 => 也认为一致（缺货状态一致）
                            // 其它组合可能视为异常（比如 库存>0 但红外触发 / 库存=0 但红外正常）
                            ((reduce > 0 && infraredStatus == 0) || (reduce == 0 && infraredStatus == 1)) ? 1 : 0,

                            // 红外状态
                            infraredStatus,

                            // 是否新用户：用户创建时间距今 <= 5 天 则记为 1，否则 0
                            // TimeUtils.differentDaysByMillisecond(创建时间, 当前时间) <= 5
                            TimeUtils.differentDaysByMillisecond(wechatUser.getCreateTime(), new Date()) <= 5 ? 1 : 0
                    );

                    // 【9.5】如果不是游客（userId != -1），更新用户扫码次数（统计/风控/增长）
                    if (wechatUser.getUserId() != -1L) {
                        memberBusiness.updateScanTimes();
                    }

                } else {
                    /**
                     * =====================================================
                     * 10）已有扫码记录：scanMsg != null
                     * =====================================================
                     * 目的：
                     * - 不重新创建记录，而是基于 actionType 增量更新统计
                     * - 并且尝试做“游客 -> 正式用户”的单向回绑（如果之前是游客扫码，后来登录了）
                     */

                    // 【10.1】同样取当前用户（游客兜底）
                    LoginInfo wechatUser = Optional.ofNullable(SystemContext.getUser()).orElseGet(() -> {
                        LoginInfo loginInfo = new LoginInfo();
                        loginInfo.setUserId(-1L);
                        loginInfo.setPhone("-");
                        loginInfo.setNickname("游客");
                        loginInfo.setCreateTime(new Date());
                        return loginInfo;
                    });

                    // 【10.2】尝试做“游客 -> 正式用户”的回绑
                    // 逻辑通常是：
                    // - 如果 scanMsg.userId == -1（游客记录）
                    // - 且当前 wechatUser.userId != -1（已登录）
                    // - 则把 scanMsg 的用户信息更新为正式用户（单向覆盖）
                    bindScanUserIfNeeded(scanMsg, wechatUser);
                }

                /**
                 * =====================================================
                 * 11）根据 actionType 更新扫码统计字段
                 * =====================================================
                 * actionType 枚举：
                 * - ORDER：下单
                 * - QUERY_PRODUCT：查询商品
                 * - ONLINE：设备在线（或用户在线动作）
                 * - CLICK_BUY：点击购买
                 * - else：离线/其它
                 */
                if (CabinetScanActionEnums.ORDER.getCode().equals(dto.getActionType())) {

                    // 【11.1】下单行为必须带 orderId，否则统计无法落库
                    if (dto.getOrderId() == null) {
                        logs.error("createScanMsg orderId is null data:{}", JsonUtil.toJsonString(dto));
                        return false; // 直接返回失败（Controller 会按 handle 返回失败）
                    }

                    // 【11.2】保存扫码下单记录（scanCode <-> orderId <-> containerId <-> imei）
                    cabinetService.saveScanOrder(
                            new ScanOrderDO(dto.getScanCode(), dto.getOrderId(), cabinet.getContainerId(), cabinet.getChipImei())
                    );

                    // 【11.3】扫码记录的下单次数 +1
                    scanMsg.setOrderTimes(scanMsg.getOrderTimes() + 1);

                    // 【11.4】把本次 orderId 追加进 orderIds 列表（用于聚合分析：一个扫码产生多少订单）
                    scanMsg.getOrderIds().add(dto.getOrderId());

                } else if (CabinetScanActionEnums.QUERY_PRODUCT.getCode().equals(dto.getActionType())) {

                    // 【11.5】查询商品行为必须带 productId
                    if (dto.getProductId() == null) {
                        logs.error("createScanMsg getProductId is null data:{}", JsonUtil.toJsonString(dto));
                        return false;
                    }

                    // 【11.6】保存/更新扫码查询商品记录（scanCode+productId 的统计）
                    // - num=1：代表本次查询一次
                    cabinetService.saveOrUpdateScanProduct(
                            new ScanProductDO(dto.getScanCode(), dto.getProductId(), 1, cabinet.getChipImei(), cabinet.getContainerId())
                    );

                    // 【11.7】扫码记录的“查询商品次数” +1
                    scanMsg.setQueryProductTimes(scanMsg.getQueryProductTimes() + 1);

                    // 【11.8】更新 scanMsg.products 列表：记录“某个商品被查询的次数”
                    List<ModelBaseDTO> products = scanMsg.getProducts();
                    boolean match = false;

                    // 遍历已有 products，看本次 productId 是否已经存在
                    for (ModelBaseDTO product : products) {
                        if (dto.getProductId().equals(product.getId())) {
                            // 如果存在：次数 +1
                            product.setNum(product.getNum() + 1);
                            match = true;
                            break;
                        }
                    }

                    // 如果不存在：新增一条（id=productId, num=1）
                    if (!match) {
                        products.add(new ModelBaseDTO(dto.getProductId(), 1));
                    }

                } else if (CabinetScanActionEnums.ONLINE.getCode().equals(dto.getActionType())) {

                    // 【11.9】在线行为：标记在线状态=1
                    scanMsg.setOnlineStatus(1);

                } else if (CabinetScanActionEnums.CLICK_BUY.getCode().equals(dto.getActionType())) {

                    // 【11.10】点击购买：标记 clickBuy=1（表示用户有购买意图）
                    scanMsg.setClickBuy(1);

                } else {

                    // 【11.11】其它行为：默认标记在线状态=0（例如离线/未知）
                    scanMsg.setOnlineStatus(0);
                }

                // 【12】落库：保存或更新扫码主记录
                // - 首次扫码：insert
                // - 已有记录：update（包含行为统计字段变化）
                cabinetService.saveOrUpdateScanMsg(scanMsg);

                // 【13】把 scanCode 写回 dto（你这里其实 scanCode 未改变，这句更多是防御性写法）
                dto.setScanCode(scanCode);
            }

        } finally {
            // 【14】释放锁：无论成功/失败都要释放，避免同 scanCode 之后无法处理

            LockUtil.unlock(lockCode);
        }

        // 【15】返回成功
        return true;
    }



//    public boolean createScanMsg(CabinetScanCreateDTO dto) {
//        String scanCode = dto.getScanCode();
//        String lockCode = LockCacheConstant.CABINET_SCAN_MSG_LOCK + scanCode;
//        try {
//            boolean b = LockUtil.tryLock(lockCode, 20, 60);
//            if (b) {
//                ContainerScanDO scanMsg = cabinetService.getScanMsg(scanCode);
//                CabinetBO cabinetBO = cabinetService.select(CabinetSelectQueryBo.builder().qrcode(dto.getQrCode()).build());
//                ServiceException.throwException(cabinetBO == null, "没有找到货柜" + cabinetBO);
//                ContainerDO cabinet = cabinetBO.getCabinet();
//                List<ContainerCell> cellList = cabinetBO.getCellList();
//
//                //前移到这里：整个方法里都能用
//                LoginInfo wechatUser = Optional.ofNullable(SystemContext.getUser()).orElseGet(() -> {
//                    LoginInfo loginInfo = new LoginInfo();
//                    loginInfo.setUserId(-1L);
//                    loginInfo.setPhone("-");
//                    loginInfo.setNickname("游客");
//                    loginInfo.setCreateTime(new Date());
//                    return loginInfo;
//                });
//
//                if (scanMsg == null) {
//                    Integer reduce = cellList.stream().map(ContainerCell::getProductQuantity).reduce(0, Integer::sum);
//                    int infraredStatus = cellList.stream().anyMatch(a -> a.getDeviceQuantity() == 0) ? 1 : 0;
//                    scanMsg = new ContainerScanDO(
//                            scanCode, wechatUser.getUserId(), wechatUser.getPhone(), wechatUser.getNickname(),
//                            cabinet.getContainerId(), cabinet.getChipImei(), 0, 0, cabinet.getBattleStatus(),
//                            reduce,
//                            ((reduce > 0 && infraredStatus == 0) || (reduce == 0 && infraredStatus == 1)) ? 1 : 0,
//                            infraredStatus,
//                            TimeUtils.differentDaysByMillisecond(wechatUser.getCreateTime(), new Date()) <= 5 ? 1 : 0
//                    );
//                    if (wechatUser.getUserId() != -1L) memberBusiness.updateScanTimes();
//                } else {
//                    // 现在 wechatUser 在作用域内了
//                    bindScanUserIfNeeded(scanMsg, wechatUser);
//                }
//
//                // ... 下面逻辑保持不变 ...
//                cabinetService.saveOrUpdateScanMsg(scanMsg);
//                dto.setScanCode(scanCode);
//            }
//        } finally {
//            LockUtil.unlock(lockCode);
//        }
//        return true;
//    }


    public static void main(String[] args) {
        ArrayList<Integer> list = new ArrayList<>();
        list.add(1);
        list.add(2);
        list.add(3);
        Integer aa = list.stream().anyMatch(a -> a == 4) ? 1 : 0;
        System.out.println(aa);
    }

    public List<SpecificUpgradeCabinetVO> specificUpgradeList(SpecificUpgradeCabinetParam param) {
        return cabinetService.specificUpgradeCabinetVOList(param);
    }

    public void deleteByCode(String code) {
        CabinetBO bo = cabinetService.select(CabinetSelectQueryBo.builder().qrcode(code).build());
        ServiceException.throwException(bo.getCabinet() == null, "此二维码没有找到此货柜");
        delete(bo.getCabinet().getContainerId());
    }

    public Integer getCapacityCeiling(CapacityCeilingDTO dto) {
        return DeviceStrategyFactory.getStrategy(dto.getTypeCode()).getProductCeiling(dto.getTypeCode(), dto.getProductId());
    }

//    public void changeProduct(SetProductDTO dto) {
//        String qrcode = dto.getQrcode();
//        CabinetBO cabinetBO = cabinetService.select(CabinetSelectQueryBo.builder().qrcode(qrcode).build());
//        Assert.isTrue(BeanUtils.isNotNull(cabinetBO), ErrorEnum.BUSINESS_712001.getText());
//        ContainerDO cabinet = cabinetBO.getCabinet();
//        List<ContainerCell> cellList = cabinetBO.getCellList();
//        Long belongId = cabinet.getBelongId();
//        // 剔除库存
//        List<StorageProductDTO> detailList = new ArrayList<>();
//        for (ContainerCell cell : cellList) {
//            StorageProductDTO stockDO = new StorageProductDTO();
//            stockDO.setProductId(cell.getProductId());
//            stockDO.setFrozenStock(BigDecimal.valueOf(cell.getProductQuantity()).negate());
//            stockDO.setUsableStock(BigDecimal.valueOf(cell.getProductQuantity()));
//            detailList.add(stockDO);
//        }
//        SpringEventBus.getInstance().publish(new EventData<>(new StorageQuantityEvent(belongId, detailList)));
//        // 删除格子
//        cellService.deleteByContainerIds(cabinet.getContainerId());
//        // 这里需要统一发送事件
//        Long productId = dto.getProductId();
//        Date now = new Date();
//        ContainerCell cell = new ContainerCell();
//        cell.setProductId(productId);
//        cell.setOrdinal(1);
//        cell.setLackStatus(LackStatus.YES.getCode());
//        cell.setLackTime(now);
//        cell.setStatus(CellStatus.UNABLE.getCode());
//        cell.setContainerId(cabinet.getContainerId());
//        CapacityCeilingBO ceilingBO = new CapacityCeilingBO();
//        ceilingBO.setProductId(productId);
//        ceilingBO.setTypeCode(cabinet.getTypeCode());
//        cell.setCeilingQuantity(CabinetCalculate.getCapacityCeiling(ceilingBO));
//        ContainerDO containerDO = new ContainerDO();
//        containerDO.setContainerId(cabinetBO.getCabinet().getContainerId());
//        containerDO.setCellStatus(0);
//        containerDO.setCellStatusTime(now);
//        cabinetService.update(containerDO);
//        cellService.create(cell);
//    }

    public List<CabinetCargoInfoDTO> monitorQuantity(String maintainCode, String imei) {
        String typeCode = CabinetCache.getTypeCode(imei);
        CommonDeviceInfoBO commonDeviceInfoBO = deviceService.getDeviceInfoBO(maintainCode);
        if (BeanUtils.isNull(commonDeviceInfoBO)) {
            return new ArrayList<>();
        }
        DeviceInfoDTO beforeDeviceInfo = commonDeviceInfoBO.getBeforeDeviceInfo();
        Assert.isTrue(DeviceStrategyFactory.getStrategy(typeCode).isLock(beforeDeviceInfo.getImei()), "补货舱门未关闭");
//        DeviceInfoDTO afterDeviceInfo = DeviceSpinService.getNewest(imei,  typeCode);
        DeviceInfoDTO afterDeviceInfo = DeviceInfoCache.getInfo(imei);
        List<CabinetCargoInfoDTO> infoDTOList = new ArrayList<>();
        CabinetCacheDTO cabinet = CabinetCache.getCabinet(beforeDeviceInfo.getImei());
        List<ContainerCell> cellList = CabinetCache.getCellList(cabinet.getContainerId());
        Map<Integer, DeviceDetailInfoDTO> beforeMap = ConvertDataUtil.list2Map(beforeDeviceInfo.getInfoList(), DeviceDetailInfoDTO::getOrdinal);
        if (afterDeviceInfo != null) {
            Map<Integer, DeviceDetailInfoDTO> afterMap = ConvertDataUtil.list2Map(afterDeviceInfo.getInfoList(), DeviceDetailInfoDTO::getOrdinal);
            for (ContainerCell cell : cellList) {
                Integer ordinal = cell.getOrdinal();
                int cargoNums = afterMap.get(ordinal).getDeviceQuantity() - beforeMap.get(ordinal).getDeviceQuantity();
                infoDTOList.add(new CabinetCargoInfoDTO(
                        ordinal, cell.getProductId(),
                        cargoNums,
                        cell.getProductQuantity(),
                        cell.getCeilingQuantity() - cell.getProductQuantity()
                ));
            }
//            deviceService.updateEvent(maintainCode, String.valueOf(afterDeviceInfo));
        }
        return infoDTOList;
    }

    public void checkVolt(String qrcode) {
        ContainerDO cabinet = cabinetService.getByQrcode(qrcode);
        DeviceCommandEngine.isVolt(cabinet.getChipImei());
    }

    /**
     * 根据设备 IMEI 获取“货柜 + 多商品 + 价格/代理价 + 库存/最大可购数量”等聚合信息
     *
     * 该方法通常用于：
     * - 用户扫码进入商品列表页时展示货柜商品
     * - 前置校验（维修状态）后再组装商品数据，避免“设备异常仍展示商品导致下单失败”
     *
     * 核心数据来源（按调用顺序）：
     * 1) CabinetCalculate.getNumMap(imei)       -> 设备各货道(ordinal)的库存/数量等信息（用于 maxSaleNums）
     * 2) CabinetCache.getCabinetPrice(imei)    -> 货柜价格聚合信息（柜子基本信息 + 各货道/单元格价格信息）
     * 3) cabinetConsumer.countProductOrderSale -> 商品销量统计（用于 sale 展示/排序等）
     *
     * 输出：
     * - ContainerProductVO：包含柜子基本信息 + 商品列表（去重按 sku 聚合）+ 每个商品的 sale/maxSaleNums 等字段
     */
    public ContainerProductVO getContainerProductByImei(String imei) {

        // =========================
        // 0）基础日志：打印IMEI
        // =========================
        log.info("获取货柜商品信息，IMEI: {}", imei);

        // =========================
        // 1）获取设备“货道/格子”数量映射 numMap
        // =========================
        // numMap 的 key 通常是货道序号 ordinal（例如 1,2,3...）
        // value 通常包含该货道的库存 productQuantity、设备检测数量等信息
        // 后续用于设置每个商品的“最大可购买数量 maxSaleNums”
        Map<Integer, DeviceDetailInfoDTO> numMap = CabinetCalculate.getNumMap(imei);
        log.info("获取到设备数量映射，IMEI: {}, 数量映射: {}", imei, numMap);

        // =========================
        // 2）初始化返回VO（最终返回给前端）
        // =========================
        // vo 会承载：
        // - 柜子基本信息（container）
        // - 商品列表 productList
        ContainerProductVO vo = new ContainerProductVO();

        // =========================
        // 3）从缓存获取柜子的价格聚合信息 cabinetPrice
        // =========================
        // cabinetPrice 一般包含：
        // - container（柜子基本信息：containerId、repairStatus、battleStatus等）
        // - cellPriceList（单元格/货道价格信息列表：每个货道对应一个商品、价格、库存策略等）
        ContainerPriceBO cabinetPrice = CabinetCache.getCabinetPrice(imei);
        log.info("获取到柜子价格信息，IMEI: {}, 价格信息: {}", imei, cabinetPrice);

        // =========================
        // 4）商品映射 productMap：用于“按SKU去重聚合商品”
        // =========================
        // 为什么用 Map<String, ContainerProductDetailVO>？
        // - 一个商品可能对应多个货道/格子（多个 cell）
        // - sku 作为商品维度唯一标识：将同sku聚合成一个商品详情VO
        // - 最后把 values() 转成列表返回
        Map<String, ContainerProductDetailVO> productMap = Maps.newHashMap();

        // =========================
        // 5）获取单元格价格列表 cellPriceList
        // =========================
        // cellPriceList 的每个元素：ContainerCellPriceBO
        // 通常包含：
        // - cell（货道/格子信息，含 ordinal 等）
        // - productBelong.productDTO（商品信息，含 sku、id、name等）
        // - price（该货道售卖价格/代理价等）
        List<ContainerCellPriceBO> cellPriceList = cabinetPrice.getCellPriceList();
        log.info("获取到单元格价格列表，IMEI: {}, 单元格数量: {}", imei, cellPriceList.size());

        // =========================
        // 6）获取柜子基本信息 container
        // =========================
        // container 是 CabinetCacheDTO：柜子维度的信息
        // 其中 repairStatus 是关键字段（维修状态/异常状态）
        CabinetCacheDTO container = cabinetPrice.getContainer();
        log.info("获取到柜子基本信息，IMEI: {}, 柜子状态: {}", imei, container);

        // =========================
        // 7）设备状态校验：维修/异常状态直接阻断
        // =========================
        // repairStatus == 1：表示设备异常/维修中（根据你们约定）
        // 异常设备不允许继续展示/下单购买，避免客诉
        ServiceException.throwException(container.getRepairStatus() == 1, "当前设备异常！请使用其他设备购买，谢谢！");
        log.info("设备状态正常，继续处理商品信息，IMEI: {}", imei);

        // =========================
        // 8）遍历每个单元格价格信息，组装商品详情（按SKU聚合）
        // =========================
        for (ContainerCellPriceBO cellPriceBO : cellPriceList) {

            // 8.1 取商品SKU（作为聚合key）
            // 路径：cellPriceBO -> productBelong -> productDTO -> sku
            String sku = cellPriceBO.getProductBelong().getProductDTO().getSku();

            // 8.2 取货道序号 ordinal（用于从 numMap 取库存数量等）
            Integer ordinal = cellPriceBO.getCell().getOrdinal();

            // 8.3 根据 sku 从 productMap 中取“商品详情VO”
            // - 如果已经存在，说明该 sku 之前已经处理过（可能另一个货道重复商品）
            // - 如果不存在，需要初始化一个商品详情VO
            ContainerProductDetailVO detailVO = productMap.get(sku);

            // 8.4 如果该商品尚未初始化：用转换器把 cellPriceBO 转成 VO
            // ContainerConvert.priceCellBO2VO(...) 通常会把：
            // - 商品基础信息（id、name、sku、图片等）
            // - 价格信息（售价/代理价等）
            // - 货道信息（可能包含 ordinal 等）
            // 转换为前端需要的商品详情对象
            if (detailVO == null) {
                detailVO = ContainerConvert.priceCellBO2VO(cellPriceBO);
                log.info("初始化商品详情，SKU: {}, 商品详情: {}", sku, detailVO);
            }

            // 8.5 获取该商品的销量（销售数量）
            // 目的：前端展示“已售xx”或用于排序/推荐
            // 注意：这里每个循环都会查一次销量，如果 cellPriceList 很大可能会带来性能压力
            // 可优化：先批量查销量再回填（按 productId 聚合一次查询）
            Integer sales = cabinetConsumer.countProductOrderSale(
                    ProductOrderBO.builder().productId(detailVO.getId()).build()
            );
            detailVO.setSale(sales);
            log.info("商品销售数量更新，SKU: {}, 销售数量: {}", sku, sales);

            // 8.6 从 numMap 中取出该货道的数量信息（库存/设备检测数量等）
            DeviceDetailInfoDTO value = numMap.get(ordinal);


            // - 如果 numMap 中不存在 ordinal，value 可能为 null，下面 value.getProductQuantity() 会 NPE
            // - 建议加兜底：value==null 时 maxSaleNums=0 或跳过该货道
            // 这里按你现有逻辑不改，只做提示
            // 8.7 设置最大可购买数量 maxSaleNums（通常等于该货道当前库存）
            detailVO.setMaxSaleNums(value.getProductQuantity());
            log.info("设置商品最大购买数量，SKU: {}, 最大数量: {}", sku, value.getProductQuantity());

            // 8.8 把商品详情VO放回 map（按 sku 去重）
            // - 如果同sku后续再次出现，会覆盖同一个 sku 的 detailVO 引用（本质是同一个对象）
            // - 但要注意：如果同sku多个货道库存不同，你这里最终只保留“最后一次循环的maxSaleNums”
            //   可能需要改成“同sku汇总库存/取最大/取总和”，取决于真实业务
            productMap.put(sku, detailVO);
        }

        // =========================
        // 9）把柜子基本信息复制到返回VO
        // =========================
        // BeanUtils.clone(container, vo)：
        // - 把 container 里的同名字段复制到 vo
        // - 这样 vo 就包含柜子的基本信息（如 containerId、点位信息等）
        BeanUtils.clone(container, vo);

        // =========================
        // 10）设置商品列表：Map.values 转 List
        // =========================
        vo.setProductList(new ArrayList<>(productMap.values()));
        log.info("返回商品信息，商品数量: {}", vo.getProductList().size());

        // =========================
        // 11）返回结果
        // =========================
        return vo;
    }


    public String getImeiByQrcode(String qrcode) {
        return cabinetService.getImeiByQrcode(qrcode);
    }

    /**
     * 按网点一键解绑：
     * - 入参只需要 siteId
     * - containerIds 由 siteId 查出来
     * - 查不到柜子：直接返回（幂等）
     */
    public void unbindBySite(CabinetUnbindDTO dto) {
        Assert.notNull(dto, "请求体不能为空");
        Assert.notNull(dto.getSiteId(), "siteId不能为空");

        Long siteId = dto.getSiteId();
        log.info("【网点一键解绑】开始处理，网点ID：{}", siteId);

        List<Long> containerIds = cabinetService.getContainerIdsBySiteId(siteId);

        // 注意：DAO/Mapper 有时会返回 null，这里统一当成空集合处理
        if (CollectionUtils.isEmpty(containerIds)) {
            log.info("【网点一键解绑】结束处理，网点ID：{}，该网点下未查询到可解绑的货柜（可能为空/已解绑/已删除），无需处理", siteId);
            return;
        }
        // 真正解绑
        unbindCabinet(containerIds);
        log.info("【网点一键解绑】结束处理，网点ID：{}，本次解绑货柜数量：{}", siteId, containerIds.size());
    }


    public void batchChange(CabinetChangeDTO dto) {
        List<CabinetBO> list = cabinetService.searchList(new CabinetListQueryBO(dto.getContainerIds(), true));
        Map<Integer, Long> cellMap = ConvertDataUtil.list2KeyValueMap(dto.getCells(), ContainerCellDTO::getOrdinal, ContainerCellDTO::getProductId);
        List<ContainerDO> createCabinets = Lists.newArrayList();
        List<Long> oldContainerIds = Lists.newArrayList();
        for (CabinetBO bo : list) {
            ContainerDO cabinet = bo.getCabinet();
            List<ContainerCell> cellList = bo.getCellList();
            List<ContainerCell> createCellList = new ArrayList<>();
            oldContainerIds.add(cabinet.getContainerId());
            // 先清除库存
            ContainerDO createCabinet = new ContainerDO();
            BeanUtils.clone(cabinet, createCabinet);
            createCabinet.setContainerId(null);
            createCabinet.setSiteId(dto.getNewSiteId());
            createCabinet.setBelongId(BaseCache.getBelongBySiteId(dto.getNewSiteId()).getBelongId());
            createCabinet.setTemplateId(dto.getTemplateId());
            createCabinet.setLocationId(dto.getNewLocationId());
            createCabinet.setStaffId(null);
            createCabinet.setAgentId(BaseCache.getBelongBySiteId(dto.getNewSiteId()).getAgentId());
//            if (cabinetService.isRepeatName(cabinet.getContainerName(), cabinet.getContainerId()))
//                createCabinet.setContainerName(createCabinet.getContainerName() + "(重复)");
            for (ContainerCell cellDO : cellList) {
                cellDO.setProductId(cellMap.get(cellDO.getOrdinal()));
                cellDO.setCellId(null);
                createCellList.add(cellDO);
            }
            createCabinet.setCreateList(createCellList);
            createCabinets.add(createCabinet);
        }
        SpringEventBus.getInstance().publish(new EventData<>(new ContainerCellCreateEvent(oldContainerIds, createCabinets, dto.isEmpty())));
    }

    @Async
    public void reset(List<String> imeiList) {
        for (String imei : imeiList) {
            DeviceCommandEngine.reset(imei);
        }
    }

    public void replaceByCode(String oldCode, String newCode) {
        // 基础校验（空、长度）
        if (StringUtils.isBlank(oldCode) || StringUtils.isBlank(newCode)) {
            throw new IllegalArgumentException("oldCode/newCode 不能为空");
        }
        cabinetService.replaceByCode(oldCode.trim(), newCode.trim());
    }

    /**
     * 游客登录
     *
     * @param scanMsg
     * @param user
     */
    private void bindScanUserIfNeeded(ContainerScanDO scanMsg, LoginInfo user) {
        if (scanMsg == null || user == null) return;
        // 已登录才修正
        if (user.getUserId() == null || user.getUserId() == -1L) return;

        boolean isGuestOnRecord = (scanMsg.getScanUserId() == null || scanMsg.getScanUserId() == -1L)
                || StringUtils.isBlank(scanMsg.getScanPhone())
                || "-".equals(scanMsg.getScanPhone());

        if (!isGuestOnRecord) return;

        // 1) 先把内存对象改掉，确保后续 saveOrUpdate 能落库
        scanMsg.setScanUserId(user.getUserId());
        scanMsg.setScanPhone(user.getPhone());
        // 仅当原有昵称是“游客”或空时再覆盖，避免覆盖用户自定义昵称
        if (StringUtils.isBlank(scanMsg.getScanUserName()) || "游客".equals(scanMsg.getScanUserName())) {
            scanMsg.setScanUserName(StringUtils.isNotNull(user.getNickname()) ? user.getNickname() : "微信用户");
        }
        // 2) 为保证并发安全与幂等，执行一次条件 UPDATE（只在仍是占位时才更新）
        cabinetService.updateScanUserByCodeIfGuest(scanMsg.getScanCode(),
                user.getUserId(), user.getPhone(), scanMsg.getScanUserName());
    }

}



