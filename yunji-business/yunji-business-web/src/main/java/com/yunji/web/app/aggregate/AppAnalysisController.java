package com.yunji.web.app.aggregate;

import com.alibaba.fastjson2.JSON;
import com.yunji.aggregate.model.dto.analysis.StatisticsCommonParam;
import com.yunji.aggregate.model.dto.container.FillCargoCountParam;
import com.yunji.aggregate.model.dto.container.FillCargoParam;
import com.yunji.aggregate.model.dto.container.FillCargoTopParam;
import com.yunji.aggregate.model.vo.analysis.*;
import com.yunji.aggregate.model.vo.container.FillCargoContainerVO;
import com.yunji.aggregate.model.vo.container.FillCargoProductVO;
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
import java.util.List;

@Api(tags = "移动端-数据分析")
@RestController
@RequestMapping("/gateway/analysis")
@Slf4j
public class AppAnalysisController extends BaseController {

    @Resource
    private AnalysisService analysis;

    /**
     * 为了避免 DTO 没有 toString 或 toString 太乱/太长，统一用 JSON 打印
     * 注意：如果 DTO 内部有循环引用，这里会报错（一般不会）。
     * 如果你担心循环引用，把 JSON.toJSONString 换成 String.valueOf(param) 即可。
     */
    private String toLogJson(Object obj) {
        try {
            return obj == null ? "null" : JSON.toJSONString(obj);
        } catch (Exception e) {
            return String.valueOf(obj);
        }
    }

    @GetMapping(value = "/fillCargoContainerList")
    @ApiOperation("分页查询货柜补货列表")
    public Response<List<FillCargoContainerVO>> fillCargoContainerList(FillCargoParam cabinetParam) {
        log.info("【移动端-数据分析】/gateway/analysis/fillCargoContainerList 入参: {}", toLogJson(cabinetParam));

        List<FillCargoContainerVO> list = analysis.fillCargoContainerList(cabinetParam);
        return ResponseHelper.successWithPage(list);
    }

    @GetMapping(value = "/fillCargoProductList")
    @ApiOperation("分页查询商品补货列表")
    public Response<List<FillCargoProductVO>> fillCargoProductList(FillCargoParam cabinetParam) {
        log.info("【移动端-数据分析】/gateway/analysis/fillCargoProductList 入参: {}", toLogJson(cabinetParam));

        List<FillCargoProductVO> list = analysis.fillCargoProductList(cabinetParam);
        return ResponseHelper.successWithPage(list);
    }

    @GetMapping(value = "/fillCargoProductInfo")
    @ApiOperation("商品补货详情")
    public Response<List<FillCargoContainerVO>> fillCargoProductInfo(FillCargoParam cargoParam) {
        log.info("【移动端-数据分析】/gateway/analysis/fillCargoProductInfo 入参: {}", toLogJson(cargoParam));

        List<FillCargoContainerVO> list = analysis.fillCargoProductInfo(cargoParam);
        return ResponseHelper.successWithPage(list);
    }

    @GetMapping(value = "/fillCargoData")
    @ApiOperation("货柜补货数据")
    public Response<FillCargoDataVO> fillCargoData() {
        log.info("【移动端-数据分析】/gateway/analysis/fillCargoData 入参: 无");

        return ResponseHelper.success(analysis.fillCargoData());
    }

    @PostMapping(value = "fillCargoDataByMonth")
    @ApiOperation("每月补货数据")
    public Response<FillCargoMonthVO> fillCargoDataByMonth(@RequestBody FillCargoCountParam param) {
        log.info("【移动端-数据分析】/gateway/analysis/fillCargoDataByMonth 入参: {}", toLogJson(param));

        return ResponseHelper.success(analysis.fillCargoDataByMonth(param));
    }

    @PostMapping(value = "fillCargoCountByDate")
    @ApiOperation("员工按年分月补货次数")
    public Response<List<FillCargoTimeDataVO>> fillCargoCountByDate(@RequestBody FillCargoCountParam param) {
        log.info("【移动端-数据分析】/gateway/analysis/fillCargoCountByDate 入参: {}", toLogJson(param));

        return ResponseHelper.success(analysis.fillCargoCountByDate(param));
    }

    @GetMapping("fillCargoLocation")
    @ApiOperation("补货点位列表")
    public Response<List<FillCargoLocationVO>> fillCargoLocation(FillCargoParam param) {
        log.info("【移动端-数据分析】/gateway/analysis/fillCargoLocation 入参: {}", toLogJson(param));

        return ResponseHelper.successWithPage(analysis.fillCargoLocation(param));
    }

    @ApiOperation("补货每日对比统计")
    @PostMapping("fillCargoDataByDay")
    public Response<List<FillCargoTimeDataVO>> fillCargoDataByDay(@RequestBody StatisticsCommonParam param) {
        log.info("【移动端-数据分析】/gateway/analysis/fillCargoDataByDay 入参: {}", toLogJson(param));

        return ResponseHelper.success(analysis.fillCargoDataByDay(param));
    }

    @ApiOperation("员工补货排行")
    @PostMapping("fillCargoTop")
    public Response<List<FillCargoTopVO>> fillCargoTop(@RequestBody FillCargoTopParam param) {
        log.info("【移动端-数据分析】/gateway/analysis/fillCargoTop 入参: {}", toLogJson(param));

        return ResponseHelper.success(analysis.fillCargoTop(param));
    }

    @ApiOperation("获取需要补货数量")
    @GetMapping("fillCargoCount")
    public Response<Integer> fillCargoCount(FillCargoParam param) {
        log.info("【移动端-数据分析】/gateway/analysis/fillCargoCount 入参: {}", toLogJson(param));

        return ResponseHelper.success(analysis.fillCargoCount(param));
    }

}
