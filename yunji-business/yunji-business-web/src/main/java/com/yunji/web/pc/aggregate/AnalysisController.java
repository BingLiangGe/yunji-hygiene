package com.yunji.web.pc.aggregate;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.page.PageMethod;
import com.yunji.aggregate.model.dto.analysis.*;
import com.yunji.aggregate.model.dto.order.ScanProductParam;
import com.yunji.aggregate.model.dto.stock.StatisticsDataParam;
import com.yunji.aggregate.model.vo.analysis.*;
import com.yunji.aggregate.model.vo.base.AgentEarnsVO;
import com.yunji.aggregate.model.vo.base.AgentSalesVO;
import com.yunji.aggregate.model.vo.base.SiteEarnsStatisticsVO;
import com.yunji.aggregate.model.vo.base.SiteSalesStatisticsVO;
import com.yunji.aggregate.model.vo.product.ProductOrderStatisticsVO;
import com.yunji.aggregate.model.vo.product.ScanProductVO;
import com.yunji.aggregate.service.AnalysisService;
import com.yunji.aggregate.service.BaseAggregateService;
import com.yunji.aggregate.service.ProductAggregateService;
import com.yunji.common.base.BaseController;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import com.yunji.common.utils.AmountAdjustUtil;
import com.yunji.common.utils.ExcelUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;

@Api(tags = "PC端-数据分析")
@RestController
@RequestMapping("/container/analysis")
public class AnalysisController extends BaseController {

    @Resource
    AnalysisService business;

    @Resource
    private BaseAggregateService baseAggregate;

    @Resource
    private ProductAggregateService productAggregate;

    /**
     * @Desc 获取今日数据
     */
    @ApiOperation("获取今日数据")
    @GetMapping("/todayData")
    public Response<HomeCurrentVO> todayData() {
        return ResponseHelper.success(business.todayData());
    }

    /**
     * @Desc 销售趋势图
     */
    @ApiOperation("销售走势图")
    @GetMapping("/saleTrend")
    public Response<List<SaleTrendVO>> saleTrend(@RequestParam Integer trendType) {
        return ResponseHelper.success(business.saleTrend(trendType));
    }

    /**
     * @Desc 收益趋势图
     */
    @ApiOperation("收益统计图")
    @GetMapping("/earnTrend")
    public Response<Map<String, List<EarnTrendVO>>> earnTrend(@RequestParam Integer trendType) {
        return ResponseHelper.success(business.earnTrend(trendType));
    }

    /**
     * @Desc 商品销售占比
     */
    @ApiOperation("商品销售占比")
    @GetMapping("/amountRatio")
    public Response<List<ProductRatioVO>> amountRatio(@RequestParam Integer trendType) {
        return ResponseHelper.success(business.amountRatio(trendType));
    }

    /**
     * @Desc 待处理事项
     */
    @ApiOperation("待处理事项")
    @GetMapping("/awaitHandle")
    public Response<AwaitHandleVO> awaitHandle() {
        return ResponseHelper.success(business.awaitHandle());
    }

    @ApiOperation("商品概况")
    @GetMapping("/productInfo")
    public Response<ProductInfoVO> productInfo() {
        return ResponseHelper.success(business.productInfo());
    }

    @ApiOperation("销售统计")
    @PostMapping("/salesStats")
    public Response<List<SaleTrendVO>> salesStats(@RequestBody StatisticsDataParam param) {
        param.setExport(true);
        return ResponseHelper.success(business.salesStats(param));
    }

    @ApiOperation("收益统计")
    @PostMapping("/earnsStats")
    public Response<List<EarnTrendVO>> earnsStats(@RequestBody StatisticsDataParam param) {
        param.setExport(true);
        return ResponseHelper.success(business.earnsStats(param));
    }

    @ApiOperation("代理销售列表")
    @PostMapping("/agentSalesList")
    public Response<List<AgentSalesVO>> agentSalesList(@RequestBody StatisticsDataParam param) {
        List<AgentSalesVO> list = baseAggregate.agentSalesList(param);
        return ResponseHelper.successWithPage(list);
    }

    @ApiOperation("代理收益列表")
    @PostMapping("/agentEarnsList")
    public Response<List<AgentEarnsVO>> agentEarnsList(@RequestBody StatisticsDataParam param) {
        List<AgentEarnsVO> list = baseAggregate.agentEarnsList(param);
        if (list != null && !list.isEmpty()) {
            for (AgentEarnsVO vo : list) {
                vo.setEarnAmount(AmountAdjustUtil.roundTo2OnlyWhenScaleGt3(vo.getEarnAmount()));
            }
        }
        return ResponseHelper.successWithPage(list);
    }

    @ApiOperation("网点销售列表")
    @PostMapping("/siteSalesList")
    public Response<List<SiteSalesStatisticsVO>> siteSalesList(@RequestBody StatisticsDataParam param) {
        List<SiteSalesStatisticsVO> list = baseAggregate.siteSalesList(param);
        return ResponseHelper.successWithPage(list);
    }

    @ApiOperation("网点收益列表")
    @PostMapping("/siteEarnsList")
    public Response<List<SiteEarnsStatisticsVO>> siteEarnsList(@RequestBody StatisticsDataParam param) {

        List<SiteEarnsStatisticsVO> list = baseAggregate.siteEarnsList(param);

        if (list != null && !list.isEmpty()) {
            for (SiteEarnsStatisticsVO vo : list) {
                vo.setEarnAmount(AmountAdjustUtil.roundTo2OnlyWhenScaleGt3(vo.getEarnAmount()));
            }
        }
        return ResponseHelper.successWithPage(list);
    }



    @ApiOperation("商品销售统计")
    @PostMapping("/productSalesStats")
    public Response<List<ProductOrderStatisticsVO>> productSalesStats(@RequestBody ProductOrderStatisticsParam param) {
        List<ProductOrderStatisticsVO> list = productAggregate.productSalesStats(param);
        return ResponseHelper.successWithPage(list);
    }

    @ApiOperation("点位销售统计列表")
    @PostMapping("/locationSalesStats")
    public Response<List<LocationSalesStatsVO>> locationSalesStats(@RequestBody LocationSalesStatsParam param) {
        return ResponseHelper.successWithPage(baseAggregate.locationSalesStats(param));
    }

    @ApiOperation("点位销售统计图")
    @PostMapping("/locationSalesChart")
    public Response<List<LocationSalesChartVO>> locationSalesChart(@RequestBody LocationSalesStatsParam param) {
        param.setExport(true);
        return ResponseHelper.successWithPage(baseAggregate.locationSalesChart(param));
    }

    @ApiOperation("货柜销售统计列表")
    @PostMapping("/containerSalesStats")
    public Response<List<ContainerSalesStatsVO>> containerSalesStats(@RequestBody ContainerSalesStatsParam param) {
        return ResponseHelper.successWithPage(baseAggregate.containerSalesStats(param));
    }

    @ApiOperation("货柜销售统计图")
    @PostMapping("/containerSalesChart")
    public Response<List<ContainerSalesChartVO>> containerSalesChart(@RequestBody ContainerSalesStatsParam param) {
        param.setExport(true);
        return ResponseHelper.successWithPage(baseAggregate.containerSalesChart(param));
    }

    @ApiOperation("员工数据统计")
    @PostMapping("/staffDataStats")
    public Response<List<MaintenanceStatsVO>> staffDataStats(@RequestBody MaintenanceStatsParam param) {
        return ResponseHelper.successWithPage(baseAggregate.staffDataStats(param));
    }

    @ApiOperation("运维统计")
    @PostMapping("/maintenanceStats")
    public Response<List<MaintenanceStatsVO>> maintenanceStats(@RequestBody MaintenanceStatsParam param) {
        return ResponseHelper.successWithPage(baseAggregate.maintenanceStats(param));
    }

    /*--------------------------------------------联动查询--------------------------------------------------*/
    @ApiOperation("统计代理商联动查询")
    @PostMapping("/agentLinkageQuery")
    public Response<List<LinkageQueryVO>> agentLinkageQuery(@RequestBody LinkageQueryParam param) {
        param.setExport(Boolean.TRUE);
        return ResponseHelper.success(business.agentLinkageQuery(param));
    }

    @ApiOperation("统计网点联动查询")
    @PostMapping("/siteLinkageQuery")
    public Response<List<LinkageQueryVO>> siteLinkageQuery(@RequestBody LinkageQueryParam param) {
        param.setExport(Boolean.TRUE);
        return ResponseHelper.success(business.siteLinkageQuery(param));
    }

    @ApiOperation("统计点位联动查询")
    @PostMapping("/locationLinkageQuery")
    public Response<List<LinkageQueryVO>> locationLinkageQuery(@RequestBody LinkageQueryParam param) {
        param.setExport(Boolean.TRUE);
        return ResponseHelper.success(business.locationLinkageQuery(param));
    }

    @ApiOperation("统计货柜联动查询")
    @PostMapping("/containerLinkageQuery")
    public Response<List<LinkageQueryVO>> containerLinkageQuery(@RequestBody LinkageQueryParam param) {
        param.setExport(Boolean.TRUE);
        return ResponseHelper.success(baseAggregate.containerLinkageQuery(param));
    }

    @ApiOperation("统计商品联动查询")
    @PostMapping("/productLinkageQuery")
    public Response<List<LinkageQueryVO>> productLinkageQuery(@RequestBody LinkageQueryParam param) {
        param.setExport(Boolean.TRUE);
        return ResponseHelper.success(productAggregate.productLinkageQuery(param));
    }

    @ApiOperation("扫描用户统计")
    @PostMapping("/scanStatisticsPage")
    public Response<List<ScanStatisticsVO>> scanStatisticsPage(@RequestBody ScanStatisticsParam param) {
        return ResponseHelper.successWithPage(business.scanStatisticsPage(param));
    }

    @ApiOperation("扫描用户统计(导出)")
    @PostMapping("/scanStatisticsExport")
    public void scanStatisticsExport(@RequestBody ScanStatisticsParam param) {
        param.setExport(true);
        List<ScanStatisticsVO> voList = business.scanStatisticsPage(param);
        ExcelUtil<ScanStatisticsVO> util = new ExcelUtil<>(ScanStatisticsVO.class);
        util.exportExcel(response, voList, "扫码用户统计");
    }

    @ApiOperation("扫描用户统计柱状图")
    @PostMapping("/scanStatisticsGroup")
    public Response<List<ScanStatisticsGroupVO>> scanStatisticsGroup(@RequestBody ScanStatisticsParam param) {
        param.setExport(true);
        return ResponseHelper.success(business.scanStatisticsGroup(param));
    }

    @ApiOperation("扫码货柜统计")
    @PostMapping("/scanContainerPage")
    public Response<List<ScanContainerVO>> scanContainerPage(@RequestBody ScanStatisticsParam param) {
        return ResponseHelper.successWithPage(business.scanContainerPage(param));
    }

    @ApiOperation("扫码商品统计")
    @PostMapping("/scanProductPage")
    public Response<List<ScanProductVO>> scanProductPage(@RequestBody ScanProductParam param) {
        return ResponseHelper.successWithPage(business.scanProductPage(param));
    }

    @ApiOperation("扫码货柜统计(导出)")
    @PostMapping("/scanContainerExport")
    public void scanContainerExport(@RequestBody ScanStatisticsParam param) {
        param.setExport(true);
        List<ScanContainerVO> voList = business.scanContainerPage(param);
        ExcelUtil<ScanContainerVO> util = new ExcelUtil<>(ScanContainerVO.class);
        util.exportExcel(response, voList, "扫码用户统计");
    }

//    @ApiOperation("运营统计")
//    @PostMapping("/operationStats")
//    public Response<List<OperationStatsVO>> operationStats(@RequestBody OperationStatsParam param) {
//
//        // 1) 清干净当前线程上 PageHelper 的 ThreadLocal
//        PageHelper.clearPage();
//
//        // 2) 把分页参数暂存，然后从 param 上“藏起来”
//        Integer reqPageNum = param.getPageNum();
//        Integer reqPageSize = param.getPageSize();
//        try {
//            param.setPageNum(null);
//            param.setPageSize(null);
//
//            // 3) 真正查业务 SQL —— 此时 PageHelper 看不到 pageNum/pageSize
//            List<OperationStatsVO> allList = baseAggregate.operationStats(param);
//            if (allList == null) {
//                allList = Collections.emptyList();
//            }
//
//            // 4) 用暂存的页码/页大小自己 subList 分页
//            int pageNum = (reqPageNum == null || reqPageNum <= 0) ? 1 : reqPageNum;
//            int pageSize = (reqPageSize == null || reqPageSize <= 0) ? 10 : reqPageSize;
//
//            int total = allList.size();
//            if (total == 0) {
//                return ResponseHelper.successWithPage(Collections.emptyList(), 0L);
//            }
//
//            int fromIndex = (pageNum - 1) * pageSize;
//            if (fromIndex >= total) {
//                return ResponseHelper.successWithPage(Collections.emptyList(), (long) total);
//            }
//
//            int toIndex = Math.min(fromIndex + pageSize, total);
//            List<OperationStatsVO> pageList = allList.subList(fromIndex, toIndex);
//
//            // 5) 用你带 total 的重载，完全不依赖 PageInfo / PageHelper
//            return ResponseHelper.successWithPage(pageList, (long) total);
//
//        } finally {
//            // 6) 恢复参数（防止 param 被后面复用出问题）
//            param.setPageNum(reqPageNum);
//            param.setPageSize(reqPageSize);
//        }
//    }
@ApiOperation("运营统计")
@PostMapping("/operationStats")
public Response<List<OperationStatsVO>> operationStats(@RequestBody OperationStatsParam param) {
    // 1) 清干净当前线程上 PageHelper 的 ThreadLocal
    PageHelper.clearPage();

    // 2) 把分页参数暂存，然后从 param 上“藏起来”
    Integer reqPageNum = param.getPageNum();
    Integer reqPageSize = param.getPageSize();
    try {
        param.setPageNum(null);
        param.setPageSize(null);

        // 3) 根据时间范围类型选择查询方式
        List<OperationStatsVO> allList;
        if (param.getTimeScopeType() == 1) {
            allList = baseAggregate.operationStatsByDay(param); // 按天查询
        } else {
            allList = baseAggregate.operationStatsByMonth(param); // 按月查询
        }

        if (allList == null) {
            allList = Collections.emptyList();
        }

        // 4) 用暂存的页码/页大小自己 subList 分页
        int pageNum = (reqPageNum == null || reqPageNum <= 0) ? 1 : reqPageNum;
        int pageSize = (reqPageSize == null || reqPageSize <= 0) ? 10 : reqPageSize;

        int total = allList.size();
        if (total == 0) {
            return ResponseHelper.successWithPage(Collections.emptyList(), 0L);
        }

        int fromIndex = (pageNum - 1) * pageSize;
        if (fromIndex >= total) {
            return ResponseHelper.successWithPage(Collections.emptyList(), (long) total);
        }

        int toIndex = Math.min(fromIndex + pageSize, total);
        List<OperationStatsVO> pageList = allList.subList(fromIndex, toIndex);

        // 5) 用你带 total 的重载，完全不依赖 PageInfo / PageHelper
        return ResponseHelper.successWithPage(pageList, (long) total);

    } finally {
        // 6) 恢复参数（防止 param 被后面复用出问题）
        param.setPageNum(reqPageNum);
        param.setPageSize(reqPageSize);
    }
}

//
//    @ApiOperation("用户扫码漏斗图")
//    @PostMapping("/scanUserFunnelChart")
//    public Response<ScanUserStatsVO> scanUserFunnelChart(@RequestBody OperationStatsParam param) {
//        return ResponseHelper.success(baseAggregate.scanUserFunnelChart(param));
//    }

    //todo 明天完全将条件与时间完全搞做一致。
    @ApiOperation("用户扫码漏斗图")
    @PostMapping("/scanUserFunnelChart")
    public Response<ScanUserStatsVO> scanUserFunnelChart(@RequestBody OperationStatsParam param) {
        if (param.getTimeScopeType() == 1) {
            // 按日统计
            return ResponseHelper.success(baseAggregate.scanUserFunnelChartByDay(param));
        } else if (param.getTimeScopeType() == 2) {
            // 获取原始统计数据
            List<ScanUserStatsVO> statsList = baseAggregate.scanUserFunnelChartByMonth(param);
            // 创建一个新的 ScanUserStatsVO 来存储结果
            ScanUserStatsVO statsVO = new ScanUserStatsVO();
            // 提取总扫码用户数、下单用户数、付款用户数
            Integer totalScanUserNum = 0;
            Integer orderUserNum = 0;
            Integer payUserNum = 0;

            for (ScanUserStatsVO stats : statsList) {
                totalScanUserNum += stats.getTotalScanUserNum();
                orderUserNum += stats.getOrderUserNum();
                payUserNum += stats.getPayUserNum();
            }
            // 将提取的数据设置到 ScanUserStatsVO 中
            statsVO.setTotalScanUserNum(totalScanUserNum);
            statsVO.setOrderUserNum(orderUserNum);
            statsVO.setPayUserNum(payUserNum);
            // 返回封装好的对象
            return ResponseHelper.success(statsVO);
        } else {
            // 默认情况
            return ResponseHelper.failure("无效的时间范围类型，必须是按日（1）或按月（2）");
        }
    }

}