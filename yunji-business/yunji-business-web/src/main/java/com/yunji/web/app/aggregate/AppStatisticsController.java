package com.yunji.web.app.aggregate;

import com.alibaba.fastjson2.JSON;
import com.yunji.aggregate.model.dto.analysis.OrderStatisticsParam;
import com.yunji.aggregate.model.dto.analysis.StatisticsCommonParam;
import com.yunji.aggregate.model.vo.analysis.AppMainDataVO;
import com.yunji.aggregate.model.vo.analysis.OrderStatisticsGroupVO;
import com.yunji.aggregate.model.vo.analysis.StaffContainerVO;
import com.yunji.aggregate.service.AnalysisService;
import com.yunji.common.base.BaseController;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * @version 1.0
 * @Project yunji-hygiene
 * @Package com.yunji.app.user
 * @FileName GateWayStaffStatisticsController.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-04-16 14:52:48
 * @Description 移动端-员工数据统计
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * HuaAo				2024-04-16 14:52:48		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
@Api(tags = "移动端-数据统计模块")
@RestController
@Slf4j
@RequestMapping("/gateway/staffStatistics")
public class AppStatisticsController extends BaseController {

    @Resource
    private AnalysisService analysis;

    /**
     * 统一把入参转 JSON 打印，避免 DTO 没有 toString / toString 太乱
     * 如果对象里有循环引用，JSON 可能报错，这里做了兜底
     */
    private String toLogJson(Object obj) {
        try {
            return obj == null ? "null" : JSON.toJSONString(obj);
        } catch (Exception e) {
            return String.valueOf(obj);
        }
    }

    /**
     * @Title getStaffContainerData
     * @Desc 获取员工货柜数据统计
     * @Date 2024-06-04 14:46:18.579
     * @Return ResponseStaffContainerData>
     */
    @GetMapping("/StaffContainerData")
    @ApiOperation("获取员工货柜数据统计")
    public Response<StaffContainerVO> getStaffContainerData() {
        log.info("【移动端-数据统计】GET /gateway/staffStatistics/StaffContainerData 入参: 无");
        return ResponseHelper.success(analysis.getStaffContainerData());
    }

    @GetMapping(value = "/getAppMainData")
    @ApiOperation("获取员工端主页数据(巨尼玛恶心 还优先级)")
    public Response<AppMainDataVO> getAppMainData() {
        log.info("【移动端-数据统计】GET /gateway/staffStatistics/getAppMainData 入参: 无");
        return ResponseHelper.success(analysis.getAppMainData());
    }

    @GetMapping(value = "/getEarnDashboard")
    @ApiOperation("获取主页看板(之前主页写了18个字段统计还不够 你敢信？)")
    public Response<Map<String, BigDecimal>> getEarnDashboard() {
        log.info("【移动端-数据统计】GET /gateway/staffStatistics/getEarnDashboard 入参: 无");
        return ResponseHelper.success(analysis.getEarnDashboard());
    }

    @PostMapping(value = "/getOrderStatistics")
    @ApiOperation("订单按日期统计数据")
    public Response<Map<String, Object>> getOrderStatistics(@RequestBody StatisticsCommonParam param) {
        log.info("【移动端-数据统计】POST /gateway/staffStatistics/getOrderStatistics 入参(原始): {}", toLogJson(param));

        // 原逻辑：强制导出
        if (param != null) {
            param.setExport(true);
        }

        log.info("【移动端-数据统计】POST /gateway/staffStatistics/getOrderStatistics 入参(设置export后): {}", toLogJson(param));
        return ResponseHelper.success(analysis.getOrderStatistics(param));
    }

    @PostMapping(value = "/getOrderSiteData")
    @ApiOperation("订单按日期统计网点数据")
    public Response<List<OrderStatisticsGroupVO>> getOrderSiteData(@RequestBody OrderStatisticsParam param) {
        log.info("【移动端-数据统计】POST /gateway/staffStatistics/getOrderSiteData 入参: {}", toLogJson(param));
        return ResponseHelper.success(analysis.statisticsOrderSite(param));
    }

    @PostMapping(value = "/getOrderLocationData")
    @ApiOperation("订单按日期统计点位数据")
    public Response<List<OrderStatisticsGroupVO>> getOrderLocationData(@RequestBody OrderStatisticsParam param) {
        log.info("【移动端-数据统计】POST /gateway/staffStatistics/getOrderLocationData 入参: {}", toLogJson(param));
        return ResponseHelper.success(analysis.statisticsOrderLocation(param));
    }
}
