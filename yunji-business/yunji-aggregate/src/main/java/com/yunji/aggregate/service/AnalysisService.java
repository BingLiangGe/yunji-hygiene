package com.yunji.aggregate.service;

import com.alibaba.fastjson2.util.DateUtils;
import com.aliyun.oss.common.utils.DateUtil;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Sets;
import com.yunji.aggregate.cache.AggregateCache;
import com.yunji.aggregate.convert.AggregateConvert;
import com.yunji.aggregate.convert.TimeSeriesUtils;
import com.yunji.aggregate.mapper.IAnalysisComplexMapper;
import com.yunji.aggregate.mapper.IAnalysisSimpleMapper;
import com.yunji.aggregate.model.dto.analysis.*;
import com.yunji.aggregate.model.dto.base.AllianceCountParam;
import com.yunji.aggregate.model.dto.base.AuditCountParam;
import com.yunji.aggregate.model.dto.base.ProductAgentCountParam;
import com.yunji.aggregate.model.dto.container.CabinetCountDTO;
import com.yunji.aggregate.model.dto.container.FillCargoCountParam;
import com.yunji.aggregate.model.dto.container.FillCargoParam;
import com.yunji.aggregate.model.dto.container.FillCargoTopParam;
import com.yunji.aggregate.model.dto.order.ScanProductParam;
import com.yunji.aggregate.model.dto.stock.StatisticsDataParam;
import com.yunji.aggregate.model.vo.analysis.*;
import com.yunji.aggregate.model.vo.container.CabinetCellVO;
import com.yunji.aggregate.model.vo.container.FillCargoContainerVO;
import com.yunji.aggregate.model.vo.container.FillCargoProductVO;
import com.yunji.aggregate.model.vo.product.ScanProductVO;
import com.yunji.common.base.BaseBusiness;
import com.yunji.common.constant.LogicCode;
import com.yunji.common.enums.business.*;
import com.yunji.common.enums.common.ErrorEnum;
import com.yunji.common.enums.common.UserType;
import com.yunji.common.exception.ServiceException;
import com.yunji.common.model.dto.LoginInfo;
import com.yunji.common.utils.DecimalUtils;
import com.yunji.common.utils.Pair;
import com.yunji.common.utils.TimeUtils;
import com.yunji.system.context.SystemContext;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjuster;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class AnalysisService extends BaseBusiness {
    @Resource
    private IAnalysisComplexMapper complexMapper;
    @Resource
    private IAnalysisSimpleMapper simpleMapper;
    // 首页商品销售条数限制
    private static final Integer ITEM_LIMIT = 14;
    // 首页商品销售多余数据统一名称
    private static final String OTHER = "其他";

    /**
     * @Desc 获取当日数据
     */
    public HomeCurrentVO todayData() {
        LocalDate today = LocalDate.now();
        // 今日销售总额
        BigDecimal orderAmount = simpleMapper.countOrderAmount(today, today.plusDays(1));
        // 今日销售笔数
        Integer orderNums = simpleMapper.countOrderNums(today, today.plusDays(1));
        // 本月销售笔数
        Integer monthOrderNums = simpleMapper.countOrderNums( TimeUtils.getFirstDayOfMonth(today),today.plusDays(1));
        LoginInfo user = SystemContext.getUser();
        // 今日销售收益
        BigDecimal orderEarns = simpleMapper.countOrderEarns(user.getUserId(), user.getUserType(),
                today, today.plusDays(1));
        BigDecimal monthOrderEarns = simpleMapper.countOrderEarns(user.getUserId(), user.getUserType(),
                TimeUtils.getFirstDayOfMonth(today),today.plusDays(1));
        // 今日售后笔数
        Integer orderRefund = simpleMapper.countOrderRefund();
        HomeCurrentVO data = new HomeCurrentVO();
        data.setOrderAmount(orderAmount);
        data.setOrderNums(orderNums);
        data.setOrderEarns(orderEarns);
        data.setOrderRefund(orderRefund);
        data.setMonthOrderNums(monthOrderNums);
        data.setMonthOrderEarns(monthOrderEarns);
        return data;
    }

    /**
     * @Desc 销售走势图
     */
    public List<SaleTrendVO> saleTrend(Integer trendType) {
        StatisticsCommonParam p = AggregateConvert.convertTime(trendType);
        return TimeSeriesUtils.fillMissingDate(simpleMapper.countOrderSaleTrend(p), p, SaleTrendVO::new);
    }

    /**
     * @Desc 收益趋势图
     */
    public Map<String, List<EarnTrendVO>> earnTrend(Integer trendType) {
        LoginInfo user = SystemContext.getUser();
        String userType = user.getUserType();
        StatisticsCommonParam p = AggregateConvert.convertTime(trendType);
        List<EarnTrendVO> adminList = complexMapper.countOrderEarns(TradeTypes.PLATE.getCode(), TradeTypes.PLATE_REFUND.getCode(),p);
        List<EarnTrendVO> agentList = complexMapper.countOrderEarns(TradeTypes.AGENT_SCALE.getCode(), TradeTypes.AGENT_SCALE_REFUND.getCode(),p);
        List<EarnTrendVO> siteList = complexMapper.countOrderEarns(TradeTypes.SITE_SCALE.getCode(), TradeTypes.SITE_SCALE_REFUND.getCode(),p);
        Map<String, List<EarnTrendVO>> map = new HashMap<>();
        if (Objects.equals(UserType.SITE.getCode(), userType)) {
            map.put(UserType.SITE.getCode(), TimeSeriesUtils.fillMissingDate(siteList, p, EarnTrendVO::new));
        } else if (Objects.equals(UserType.AGENT.getCode(), userType)) {
            map.put(UserType.AGENT.getCode(), TimeSeriesUtils.fillMissingDate(agentList, p, EarnTrendVO::new));
        } else {
            map.put(UserType.SITE.getCode(), TimeSeriesUtils.fillMissingDate(siteList, p, EarnTrendVO::new));
            map.put(UserType.AGENT.getCode(), TimeSeriesUtils.fillMissingDate(agentList, p, EarnTrendVO::new));
            map.put(UserType.PLATE.getCode(), TimeSeriesUtils.fillMissingDate(adminList, p, EarnTrendVO::new));
        }
        return map;
    }

    /**
     * @Desc 商品销售额占比
     */
    public List<ProductRatioVO> amountRatio(Integer trendType) {
        StatisticsCommonParam p = AggregateConvert.convertTime(trendType);
        List<ProductRatioVO> ratioList = simpleMapper.salesOfProducts(p.getStartTime(), p.getEndTime());
        if (!CollectionUtils.isEmpty(ratioList) && ratioList.size() > ITEM_LIMIT) {
            ProductRatioVO other = new ProductRatioVO();
            BigDecimal otherAmount = BigDecimal.ZERO;
            int otherCount = 0;
            for (int i = ITEM_LIMIT; i < ratioList.size() - 1; i++) {
                otherAmount = otherAmount.add(ratioList.get(i).getProductAmount());
                otherCount = otherCount + ratioList.get(i).getProductCount();
            }
            other.setProductAmount(otherAmount);
            other.setProductCount(otherCount);
            other.setProductName(OTHER);
            ratioList = ratioList.stream().limit(ITEM_LIMIT).collect(Collectors.toList());
            ratioList.add(other);
        }

        return ratioList;
    }

    /**
     * @Desc 待处理事项
     */
    public AwaitHandleVO awaitHandle() {
        LoginInfo user = SystemContext.getUser();
        String userType = user.getUserType();
        Long belongId = user.getBelongId();
        // 统计售后待审核
        RefundCountParam refundParam = new RefundCountParam();
        refundParam.setApplyStatus(0);
        Integer refundNums = simpleMapper.countRefund(refundParam);
        // 统计提现待审核
        PayoutCountParam payoutParam = new PayoutCountParam();
        // 自营网点待审核
        AuditCountParam siteParam = new AuditCountParam();
        // 统计坏返待审核
        AuditCountParam repairParam = new AuditCountParam();
        // 统计报废待审核
        AuditCountParam discardParam = new AuditCountParam();
        // 统计盘点待审核
        AuditCountParam stockTakeParam = new AuditCountParam();
        // 统计待入库单
        StorageTicketCountParam storageTicketParam = new StorageTicketCountParam();
        // 统计待上传物流信息
        StorageTicketCountParam outStorageParam = new StorageTicketCountParam();
        if (!Objects.equals(UserType.PLATE.getCode(), userType)) {
            payoutParam.setBelongId(belongId);
            siteParam.setBelongId(belongId);
            repairParam.setBelongId(belongId);
            discardParam.setBelongId(belongId);
            stockTakeParam.setBelongId(belongId);
        }
        storageTicketParam.setBelongId(belongId);
        outStorageParam.setBelongId(belongId);
        payoutParam.setApplyStatus(1);
        Integer payoutNums = simpleMapper.countPayout(payoutParam);
        siteParam.setAuditStatus(AuditStatus.WAIT.getCode());
        Integer siteNums = simpleMapper.countSiteAudit(siteParam);
        // 统计加盟待审核
        AllianceCountParam allianceParam = new AllianceCountParam();
        allianceParam.setAllianceStatus(AuditStatus.WAIT.getCode());
        Integer allianceNums = simpleMapper.countAlliance(allianceParam);
        repairParam.setAuditStatus(AuditStatus.WAIT.getCode());
        Integer repairNums = simpleMapper.countRepair(repairParam);
        discardParam.setAuditStatus(AuditStatus.WAIT.getCode());
        Integer discardNums = simpleMapper.countDiscard(discardParam);
        stockTakeParam.setAuditStatus(AuditStatus.WAIT.getCode());
        Integer stockTakeNums = simpleMapper.countStockTake(stockTakeParam);
        storageTicketParam.setStorageStatus(StorageStatus.WAIT_STORAGE.getCode());
        storageTicketParam.setStorageType(StorageType.INTO_STORAGE.getCode());
        Integer intoNums = simpleMapper.countStorageTicket(storageTicketParam);
        outStorageParam.setOperateStatus(StorageOperateSatus.NONE.getCode());
        outStorageParam.setStorageStatus(StorageStatus.ALREADY_STORAGE.getCode());
        outStorageParam.setStorageType(StorageType.OUT_STORAGE.getCode());
        Integer outNums = simpleMapper.countStorageTicket(outStorageParam);
        AwaitHandleVO awaitHandleData = new AwaitHandleVO();
        Map<Integer, Integer> map = new HashMap<>();
        if (Objects.equals(UserType.PLATE.getCode(), userType)) {
            map.put(AuditTypes.REFUND.getCode(), refundNums);
            map.put(AuditTypes.ALLIANCE.getCode(), allianceNums);
        }
        map.put(AuditTypes.PAYOUT.getCode(), payoutNums);
        map.put(AuditTypes.SITE.getCode(), siteNums);
        map.put(AuditTypes.REPAIR.getCode(), repairNums);
        map.put(AuditTypes.DISCARD.getCode(), discardNums);
        map.put(AuditTypes.STOCK_TAKE.getCode(), stockTakeNums);
        awaitHandleData.setAuditMap(map);
        awaitHandleData.setIntoStorage(intoNums);
        awaitHandleData.setExpressStorage(outNums);
        return awaitHandleData;
    }

    /**
     * @Desc 商品概况
     */
    public ProductInfoVO productInfo() {
        LoginInfo user = SystemContext.getUser();
        Long belongId = user.getBelongId();
        // 统计全部商品
        Integer productNums = simpleMapper.countProduct(ProductAgentCountParam.builder().belongId(belongId).status(LogicCode.NO).build());
        // 可用库存
        BigDecimal usableStock = simpleMapper.allUsableStock(belongId);
        // 达到预警值的库存
        Integer lowStock = simpleMapper.warnStock(belongId);
        ProductInfoVO productInfoData = new ProductInfoVO();
        productInfoData.setProductNums(productNums);
        productInfoData.setUsableStock(usableStock);
        productInfoData.setLowStock(lowStock);
        return productInfoData;
    }

    /**
     * @Desc 销售统计
     */
    public List<SaleTrendVO> salesStats(StatisticsDataParam param) {
        return TimeSeriesUtils.fillMissingDate(complexMapper.salesStats(param), param, SaleTrendVO::new);
    }

//    /**
//     * @Desc 收益统计保留原有的代码,方便回滚与调试
//     */
//    public List<EarnTrendVO> earnsStats(StatisticsDataParam param) {
//        if (Objects.equals(UserType.PLATE.getCode(), SystemContext.getUser().getUserType())) {
//            param.setEarnType(TradeTypes.PLATE.getCode());
//            param.setRefundType(TradeTypes.PLATE_REFUND.getCode());
//        } else if (Objects.equals(UserType.AGENT.getCode(), SystemContext.getUser().getUserType())) {
//            param.setEarnType(TradeTypes.AGENT_SCALE.getCode());
//            param.setRefundType(TradeTypes.AGENT_SCALE_REFUND.getCode());
//        } else if (Objects.equals(UserType.SITE.getCode(), SystemContext.getUser().getUserType())) {
//            param.setEarnType(TradeTypes.SITE_SCALE.getCode());
//            param.setRefundType(TradeTypes.SITE_SCALE_REFUND.getCode());
//        }
//        List<EarnTrendVO> list = complexMapper.earnsStatsByDay(param);
//        // 处理收益比例
//        for (EarnTrendVO trendData : list) {
//            BigDecimal orderAmount = trendData.getOrderAmount();
//            BigDecimal earnAmount = trendData.getEarnAmount();
//            if (!DecimalUtils.compare(orderAmount, BigDecimal.ZERO) && !DecimalUtils.compare(earnAmount, BigDecimal.ZERO)) {
//                BigDecimal ratio = trendData.getEarnAmount().divide(trendData.getOrderAmount(), RoundingMode.CEILING);
//                trendData.setRatio(ratio);
//            }
//        }
//        return TimeSeriesUtils.fillMissingDate(list, param, EarnTrendVO::new);
//    }


    /**
     * @Desc 收益统计  TODO时间范围需要分析一下、是不是因为时间过滤问题
     * @param param 过滤信息
     * @Return List<EarnTrendVO> 统计结果列表
     */
    public List<EarnTrendVO> earnsStats(StatisticsDataParam param) {
        // 根据用户类型设置相应的收益和退款类型
        if (Objects.equals(UserType.PLATE.getCode(), SystemContext.getUser().getUserType())) {
            param.setEarnType(TradeTypes.PLATE.getCode());
            param.setRefundType(TradeTypes.PLATE_REFUND.getCode());
        } else if (Objects.equals(UserType.AGENT.getCode(), SystemContext.getUser().getUserType())) {
            param.setEarnType(TradeTypes.AGENT_SCALE.getCode());
            param.setRefundType(TradeTypes.AGENT_SCALE_REFUND.getCode());
        } else if (Objects.equals(UserType.SITE.getCode(), SystemContext.getUser().getUserType())) {
            param.setEarnType(TradeTypes.SITE_SCALE.getCode());
            param.setRefundType(TradeTypes.SITE_SCALE_REFUND.getCode());
        }
        List<EarnTrendVO> list;
        // 根据 timeScopeType 判断是按天还是按月统计
        if (Objects.equals(param.getTimeScopeType(), 1)) {
            // 按天统计
            list = complexMapper.earnsStatsByDay(param);
        } else if (Objects.equals(param.getTimeScopeType(), 2)) {
            // 按月统计
            list = complexMapper.earnsStatsByMonth(param);
        } else {
            // 如果 timeScopeType 不是1或2，默认按天统计
            list = complexMapper.earnsStatsByDay(param);
        }
        // 处理收益比例
        for (EarnTrendVO trendData : list) {
            BigDecimal orderAmount = trendData.getOrderAmount();
            BigDecimal earnAmount = trendData.getEarnAmount();
            if (!DecimalUtils.compare(orderAmount, BigDecimal.ZERO) && !DecimalUtils.compare(earnAmount, BigDecimal.ZERO)) {
                BigDecimal ratio = trendData.getEarnAmount().divide(trendData.getOrderAmount(), RoundingMode.CEILING);
                trendData.setRatio(ratio);
            }
        }
        return TimeSeriesUtils.fillMissingDate(list, param, EarnTrendVO::new);
    }

    /**
     * @Desc 代理联动查询
     */
    public List<LinkageQueryVO> agentLinkageQuery(LinkageQueryParam param) {
        return simpleMapper.agentLinkageQuery(param);
    }

    /**
     * @Desc 网点联动查询
     */
    public List<LinkageQueryVO> siteLinkageQuery(LinkageQueryParam param) {
        return simpleMapper.siteLinkageQuery(param);
    }

    public List<LinkageQueryVO> locationLinkageQuery(LinkageQueryParam param) {
        return simpleMapper.locationLinkageQuery(param);
    }

    /**
     * @Desc 分页查询货柜补货列表
     * @Return List<FillCargoContainerVO> 货柜补货列表
     */
    public List<FillCargoContainerVO> fillCargoContainerList(FillCargoParam cabinetParam) {
        if (!SystemContext.isAgent()) cabinetParam.setBelongId(SystemContext.getBelongId());
        List<FillCargoContainerVO> list = complexMapper.fillCargoContainerList(cabinetParam);
        List<Long> containerIds = complexMapper.getContainerIds(SystemContext.isAgent() ? null : SystemContext.getBelongId());
        Map<Long, List<CabinetCellVO>> map = containerIds.stream().collect(Collectors.toMap(a -> a, b -> new ArrayList<>()));
        if (!containerIds.isEmpty()) {
            List<CabinetCellVO> cellList = complexMapper.getLockCabinetCell(containerIds);
            for (CabinetCellVO cellVO : cellList) {
                cellVO.setProductName(AggregateCache.getProductName(cellVO.getProductId()));
                List<CabinetCellVO> vos = map.get(cellVO.getContainerId());
                vos.add(cellVO);
            }
        }
        for (FillCargoContainerVO vo : list) {
            Long containerId = vo.getContainerId();
            vo.setLocationName(AggregateCache.getLocationName(vo.getLocationId()));
            List<CabinetCellVO> cellVOS = map.get(containerId);
            vo.setVoList(cellVOS);
        }
        return list;
    }

    /**
     * @Desc 分页查询商品补货列表
     * @Return List<FillCargoProductVO> 商品补货列表
     */
    public List<FillCargoProductVO> fillCargoProductList(FillCargoParam cabinetParam) {
        return complexMapper.fillCargoProductList(cabinetParam);
    }

    /**
     * @Desc 商品补货详情
     * @Return List<FillCargoContainerVO> 商品补货详情
     */
    public List<FillCargoContainerVO> fillCargoProductInfo(FillCargoParam fillCargoParam) {
        return complexMapper.fillCargoContainerList(fillCargoParam);
    }

    /**
     * @Desc 补货数据
     * @Return FillCargoDataVO 补货数据
     */
    public FillCargoDataVO fillCargoData() {
        LoginInfo user = SystemContext.getUser();
        Long userId = user.getUserId();
        Long belongId = user.getBelongId();
        logs.info("【商品补货详情】当前用户ID:{}, 所属ID:{}", userId, belongId);
        FillCargoParam param = new FillCargoParam();
        if (SystemContext.isStaff()) param.setUserId(userId);
        // 补货点位
        Integer locationNums = simpleMapper.countCargoLocationByBelongId(param);
        // 可补商品
        param.setExport(true);
        Integer productNums = simpleMapper.countUnFillCargoProduct();
        // 无货货柜
        param.setCellStatusList(Sets.newHashSet(0));
        Integer withoutContainerNums = complexMapper.fillCargoContainerList(param).size();
        // 缺货货柜
        param.setCellStatusList(Sets.newHashSet(2));
        Integer lackContainerNums = complexMapper.fillCargoContainerList(param).size();
        // 可补货柜
        param.setCellStatusList(Sets.newHashSet(0, 2));
        Integer containerNums = complexMapper.fillCargoContainerList(param).size();
        // 今日已补货
        Integer todayFillCargoNums = simpleMapper.countStaffFillCargoNums(param, LogicCode.NO);
        // 总共已补货
        Integer totalFillCargoNums = simpleMapper.countStaffFillCargoNums(param, LogicCode.YES);
        // 今日已补货商品数
        Integer todayProductNums = simpleMapper.countFillCargoProductNums(param, LogicCode.NO);
        // 总共补货商品数
        Integer totalProductNums = simpleMapper.countFillCargoProductNums(param, LogicCode.YES);
        FillCargoDataVO vo = new FillCargoDataVO();
        vo.setLocationNums(locationNums);
        vo.setProductNums(productNums);
        vo.setContainerNums(containerNums);
        vo.setWithoutContainerNums(withoutContainerNums);
        vo.setLackContainerNums(lackContainerNums);
        vo.setTodayFillCargoNums(todayFillCargoNums);
        vo.setTotalFillCargoNums(totalFillCargoNums);
        vo.setTodayProductNums(todayProductNums);
        vo.setTotalProductNums(totalProductNums);
        return vo;
    }

    /**
     * @Desc 员工每月补货数据
     */
    public FillCargoMonthVO fillCargoDataByMonth(FillCargoCountParam param) {
        LoginInfo user = SystemContext.getUser();
        if (user.isStaff()) param.setStaffId(user.getUserId());
        return simpleMapper.fillCargoDataByMonth(param);
    }

    /**
     * @Desc 员工按年分月补货次数
     */
    public List<FillCargoTimeDataVO> fillCargoCountByDate(FillCargoCountParam param) {
        LoginInfo user = SystemContext.getUser();
        Long userId = user.getUserId();
        param.setExport(true);
        param.setStaffId(userId);
        List<FillCargoTimeDataVO> dataList = new ArrayList<>();
        if (param.getViewType() == 0) {
            dataList = simpleMapper.fillCargoNums(param);
        } else {
            dataList = simpleMapper.fillCargoProductNums(param);
        }
        return dataList;
    }

    //--------------------------------------------- 补参 -----------------------------------------------


    /**
     * @Desc 获取员工货柜数据统计
     */
    public StaffContainerVO getStaffContainerData() {
        StaffContainerVO staffData = new StaffContainerVO();
        List<CabinetCountDTO> cabinetList = simpleMapper.getCabinetByBelongId(SystemContext.isAgent() ? null : SystemContext.getUser().getBelongId());
        long onlineCount = cabinetList.stream()
                .filter(c -> Objects.equals(c.getOnlineStatus(), OnlineStatus.ONLINE.getCode())).count();
        long normalVoltCount = cabinetList.stream()
                .filter(c -> Objects.equals(c.getBattleStatus(), 1)).count();
        staffData.setTotalCount(cabinetList.size());
        staffData.setOnlineCount((int) onlineCount);
        staffData.setOfflineCount(cabinetList.size() - (int) onlineCount);
        staffData.setNormalVoltCount((int) normalVoltCount);
        staffData.setLowVoltCount(cabinetList.size() - (int) normalVoltCount);
        return staffData;
    }

    public List<ScanStatisticsVO> scanStatisticsPage(ScanStatisticsParam param) {
        return simpleMapper.scanStatisticsPage(param);
    }

    public List<ScanStatisticsGroupVO> scanStatisticsGroup(ScanStatisticsParam param) {
        return simpleMapper.scanStatisticsGroup(param);
    }

    public List<ScanContainerVO> scanContainerPage(ScanStatisticsParam param) {
        return simpleMapper.scanContainerPage(param);
    }

    public List<ScanProductVO> scanProductPage(ScanProductParam param) {
        List<ScanProductVO> scanProductVOS = simpleMapper.scanProductPage(param);
        for (ScanProductVO scanProductVO : scanProductVOS) {
            scanProductVO.setProductTypeName(AggregateCache.getProductTypeName(scanProductVO.getProductType()));
        }
        return scanProductVOS;
    }

    public List<FillCargoLocationVO> fillCargoLocation(FillCargoParam param) {
        if (!SystemContext.isAgent()) param.setBelongId(SystemContext.getBelongId());
        return complexMapper.fillCargoLocation(param);
    }

    // app收益数据看板
    public Map<String, BigDecimal> getEarnDashboard() {
        LoginInfo user = SystemContext.getUser();
        LocalDate today = LocalDate.now();
        BigDecimal todayEarn = simpleMapper.countOrderEarns(user.getUserId(), user.getUserType(), today, today.plusDays(1));
        LocalDate firstDayOfMonth = today.withDayOfMonth(1);
        BigDecimal monthEarn = simpleMapper.countOrderEarns(user.getUserId(), user.getUserType(), firstDayOfMonth, firstDayOfMonth.plusMonths(1));
        BigDecimal earn = simpleMapper.countOrderEarns(user.getUserId(), user.getUserType(), null, null);
        return ImmutableMap.of(
                "todayEarn", DecimalUtils.leftTwo(todayEarn),
                "monthEarn", DecimalUtils.leftTwo(monthEarn),
                "earnAmount", DecimalUtils.leftTwo(earn)
        );
    }

    public List<OrderStatisticsGroupVO> mergeOrderGroup(LoginInfo user, StatisticsCommonParam param) {
        List<OrderStatisticsGroupVO> countList = simpleMapper.orderCountGroup(param);
        List<OrderStatisticsGroupVO> scaleList = simpleMapper.orderScaleGroup(user.getUserId(), user.getUserType(), param);
        Map<String, OrderStatisticsGroupVO> map =
                scaleList.stream().collect(Collectors.toMap(OrderStatisticsGroupVO::getTime, a -> a));
        for (OrderStatisticsGroupVO o : countList) {
            OrderStatisticsGroupVO g = map.get(o.getTime());
            if (g != null)
                BeanUtils.copyProperties(g, o, "orderNums");
        }
        return countList;
    }

    // 订单收益看板
    public Map<String, Object> getOrderStatistics(StatisticsCommonParam param) {
        ServiceException.throwException(param.getTime() == null, "选中时间不能为空");
        LoginInfo user = SystemContext.getUser();
        //区间按月查询 返回日
        BigDecimal orderEarn = simpleMapper.countOrderEarns(user.getUserId(), user.getUserType(), param.getStartTime(), param.getEndTime());
        Integer orderNums = simpleMapper.countOrderNums(param.getStartTime(), param.getEndTime());
        List<OrderStatisticsGroupVO> dayList = mergeOrderGroup(user, param);
        //区间按年查询 返回月
        param.setTimeScopeType(2);
        List<OrderStatisticsGroupVO> monthList = mergeOrderGroup(user, param);
        return ImmutableMap.of(
                "orderEarn", DecimalUtils.leftTwo(orderEarn),
                "orderNums", orderNums,
                "dayList", dayList,
                "monthList", monthList
        );
    }

    public List<OrderStatisticsGroupVO> statisticsOrder(OrderStatisticsParam param) {
        ServiceException.throwException(param.getTime() == null, "选中时间不能为空");
        if (param.getStatisticsOrderType() == 1)
            return simpleMapper.statisticsOrderCount(param);
        return simpleMapper.statisticsOrderScale(param);
    }

    public List<OrderStatisticsGroupVO> statisticsOrderSite(OrderStatisticsParam param) {
        param.setStatisticsOrderField("site_name");
        return statisticsOrder(param);
    }

    public List<OrderStatisticsGroupVO> statisticsOrderLocation(OrderStatisticsParam param) {
        param.setStatisticsOrderField("location_name");
        return statisticsOrder(param);
    }

    public AppMainDataVO getAppMainData() {
        AppMainDataVO appMainData = new AppMainDataVO();
        HomeCurrentVO homeCurrentVO = todayData();
        appMainData.setOrderAmount(homeCurrentVO.getOrderAmount());
        appMainData.setEarnAmount(homeCurrentVO.getOrderEarns());
        appMainData.setMonthEarnAmount(homeCurrentVO.getMonthOrderEarns());
        appMainData.setOrderTotal(homeCurrentVO.getOrderNums());
        appMainData.setMonthOrderTotal(homeCurrentVO.getMonthOrderNums());
        appMainData.setOrderRefund(homeCurrentVO.getOrderRefund());
        appMainData.setProductTotal(simpleMapper.countOrderProductNums());
        appMainData.setSiteTotal(simpleMapper.countSite());
        appMainData.setLocationTotal(simpleMapper.countLocation());
        appMainData.setStaffTotal(simpleMapper.countStaff());
        appMainData.setLowBattleTotal(simpleMapper.countLowBattleTotal());
        appMainData.setErrorTotal(simpleMapper.countErrorTotal());
        appMainData.setOnlineTotal(simpleMapper.countOnline(1));
        appMainData.setOfflineTotal(simpleMapper.countOnline(0));
        List<Pair<Integer, Long>> pairs = simpleMapper.countContainer();
        int totalCount = 0;
        for (Pair<Integer, Long> pair : pairs) {
            int count = pair.getSecond() == null ? 0 : pair.getSecond().intValue();
            totalCount += count;
            if (pair.getFirst() == 0) //无货
                appMainData.setNoneTotal(count);
            else if (pair.getFirst() == 1) //满货
                appMainData.setNoLackTotal(count);
            else if (pair.getFirst() == 2) // 缺货
                appMainData.setLackTotal(count);
        }
        appMainData.setTotal(totalCount);
        return appMainData;
    }

    public List<FillCargoTimeDataVO> fillCargoDataByDay(StatisticsCommonParam param) {
        return simpleMapper.fillCargoDataByDay(param);
    }

    public List<FillCargoTopVO> fillCargoTop(FillCargoTopParam param) {
        return simpleMapper.fillCargoTop(param);
    }

    public Integer fillCargoCount(FillCargoParam param) {
        return complexMapper.fillCargoCount(param);
    }
}