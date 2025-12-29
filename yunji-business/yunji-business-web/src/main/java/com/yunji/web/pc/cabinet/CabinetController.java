package com.yunji.web.pc.cabinet;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.yunji.aggregate.model.dto.container.CabinetParam;
import com.yunji.aggregate.model.vo.container.CabinetStatisticsVO;
import com.yunji.aggregate.model.vo.container.SpecificCabinetVO;
import com.yunji.aggregate.service.ContainerAggregateService;
import com.yunji.cabinet.business.CabinetBusiness;
import com.yunji.cabinet.cache.CabinetCache;
import com.yunji.cabinet.device.DeviceCommandEngine;
import com.yunji.cabinet.device.DeviceInfoCache;
import com.yunji.cabinet.domain.ContainerDO;
import com.yunji.cabinet.dto.*;
import com.yunji.cabinet.params.SpecificUpgradeCabinetParam;
import com.yunji.cabinet.vo.CabinetCycleVO;
import com.yunji.cabinet.vo.SpecificUpgradeCabinetVO;
import com.yunji.common.annotation.Anonymous;
import com.yunji.common.annotation.Log;
import com.yunji.common.annotation.RepeatSubmit;
import com.yunji.common.base.BaseController;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import com.yunji.common.constant.LogicCode;
import com.yunji.common.enums.common.BusinessType;
import com.yunji.common.exception.ServiceException;
import com.yunji.common.model.cache.CabinetCacheDTO;
import com.yunji.common.utils.ExcelUtil;
import com.yunji.common.utils.TimeUtils;
import com.yunji.hygiene.entity.dto.DeviceInfoDTO;
import com.yunji.system.context.SystemContext;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.annotations.ApiOperation;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.text.MessageFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Api(tags = "管理端-货柜管理")
@RestController
@RequestMapping("/container/container")
public class CabinetController extends BaseController {
    @Resource
    private CabinetBusiness business;

    @Resource
    private ContainerAggregateService aggregateService;

    public List<String> getSelectImeiList(CabinetParam cabinetParam) {
        List<String> imeiList;
        if (CollectionUtils.isEmpty(cabinetParam.getImeiList()) && cabinetParam.isAll()) {
            cabinetParam.setExport(true);
            List<CabinetStatisticsVO> list = aggregateService.searchCabinet(cabinetParam);
            imeiList = list.stream().map(CabinetStatisticsVO::getChipImei).collect(Collectors.toList());
        } else if (!CollectionUtils.isEmpty(cabinetParam.getImeiList()) && !cabinetParam.isAll()) {
            imeiList = cabinetParam.getImeiList();
        } else
            throw new ServiceException("不是全部必须指定imeiList或者如果是全部就无需传imei");
        return imeiList;
    }

    @PostMapping("/batchPing")
    @ApiOperation("批量PING")
    public Response<Map<String, Object>> batchPing(@RequestBody CabinetParam cabinetParam) {
        List<String> imeiList = getSelectImeiList(cabinetParam);
        Date start = new Date();
        String title = "间隔：" + cabinetParam.getInterval()
                + ",ping开始时间：" + TimeUtils.parseDateToStr(TimeUtils.YYYY_MM_DD_HH_MM_SS, start)
                + "大于上报间隔时间的列表:(1代表是 0代表否)";
        for (String imei : imeiList) {
            DeviceCommandEngine.online(imei);
        }
        List<String> rsList = Lists.newArrayList();
        for (String imei : imeiList) {
            DeviceInfoDTO info = DeviceInfoCache.getInfo(imei);
            if (info == null) {
                rsList.add(MessageFormat.format("imei:{0},无上报", imei));
            } else if (Math.abs(start.getTime() - info.getLastTime().getTime()) / 1000 > cabinetParam.getInterval()) {
                String ts = TimeUtils.parseDateToStr(TimeUtils.YYYY_MM_DD_HH_MM_SS, info.getLastTime());
                rsList.add(MessageFormat.format("imei:{0},信号:{1},是否休眠:{2},最后上报时间:{3}", imei, info.getRssi(),
                        info.getSleepStatus(), ts));
            }
        }
        return ResponseHelper.success(ImmutableMap.of(
                "title", title,
                "list", rsList
        ));
    }

    @PostMapping("/reset")
    @ApiOperation("重启并升级指定版本货柜")
    public Response<List<String>> reset(@RequestBody CabinetParam cabinetParam) {
        List<String> imeiList = getSelectImeiList(cabinetParam);
        business.reset(imeiList);
        return ResponseHelper.success(imeiList);
    }

    @Anonymous
    @GetMapping("/cabinetStatus/{imei}")
    @ApiOperation("检测售卖柜是否在线")
    @RepeatSubmit(message = "大哥 点慢点 5秒点一次")
    //@PreAuthorize("@ss.hasPermi('container:container:statusInfo')")
    public Response<List<CabinetCycleVO>> cabinetStatus(@PathVariable String imei) {
        return ResponseHelper.handle(DeviceCommandEngine.online(imei), "售卖柜不在线");
    }

    @GetMapping("/getVersion/{imei}")
    @ApiOperation("获取货柜版本号")
    public Response<String> getVersion(@PathVariable String imei) {
        CabinetCacheDTO cabinet = CabinetCache.getCabinet(imei);
        return ResponseHelper.success(cabinet.getVersion());
    }

    @GetMapping("/cabinetStatusList")
    @ApiOperation("获取已经成功建立TCP的所有列表")
    public Response<?> cabinetStatusList() {
        return ResponseHelper.success(DeviceCommandEngine.cabinetStatusList());
    }

    @PostMapping("/cyclePageList")
    @ApiOperation("查询货柜在线离线记录")
    public Response<List<CabinetCycleVO>> cyclePageList(@Valid @RequestBody CabinetCycleDTO dto) {
        return ResponseHelper.successWithPage(business.cyclePageList(dto), dto.getTotal());
    }

    @PostMapping("/list")
    //@PreAuthorize("@ss.hasPermi('container:container:query')")
    @ApiOperation("分页查询货柜")
    public Response<List<CabinetStatisticsVO>> search(@RequestBody @Valid CabinetParam cabinetParam) {
        cabinetParam.setBindSearch(LogicCode.NO);
        List<CabinetStatisticsVO> list = aggregateService.searchCabinet(cabinetParam);
        return ResponseHelper.successWithPage(list);
    }

    @PostMapping("/export")
    //@PreAuthorize("@ss.hasPermi('container:container:export')")
    public void export(CabinetParam containerParam) {
        containerParam.setBindSearch(LogicCode.NO);
        List<CabinetStatisticsVO> list = aggregateService.searchCabinet(containerParam);
        ExcelUtil<CabinetStatisticsVO> util = new ExcelUtil<>(CabinetStatisticsVO.class);
        if (SystemContext.isSite())
            util.hideColumn("agentName");
        util.exportExcel(response, list, "货柜数据");
    }

    @PostMapping("/unbindList")
    @ApiOperation("未绑定货柜列表")
    public Response<List<CabinetStatisticsVO>> unbindList(@RequestBody CabinetParam param) {
        param.setBindSearch(LogicCode.YES);
        return ResponseHelper.successWithPage(aggregateService.searchCabinet(param));
    }

    @ApiModelProperty("货柜升级专用查询")
    @GetMapping("/specificUpgradeList")
    public Response<List<SpecificUpgradeCabinetVO>> specificUpgradeList(SpecificUpgradeCabinetParam param) {
        return ResponseHelper.successWithPage(business.specificUpgradeList(param), param.getTotal());
    }

    @PostMapping("/unbindExport")
    @ApiOperation("未绑定货柜导出")
    public void unbindExport(@RequestBody CabinetParam param) {
        param.setBindSearch(LogicCode.YES);
        List<CabinetStatisticsVO> list = aggregateService.searchCabinet(param);
        ExcelUtil<CabinetStatisticsVO> util = new ExcelUtil<>(CabinetStatisticsVO.class);
        util.exportExcel(response, list, "未绑定货柜数据");
    }


    @ApiOperation("货柜详细信息")
    //@PreAuthorize("@ss.hasPermi('container:container:info')")
    @GetMapping(value = "/{containerId}")
    public Response<CabinetStatisticsVO> getInfo(@PathVariable("containerId") Long containerId) {
        return ResponseHelper.success(aggregateService.selectCabinet(containerId));
    }

    @PostMapping
    @ApiOperation("新增货柜信息")
    //@PreAuthorize("@ss.hasPermi('container:container:add')")
    @Log(title = "货柜", businessType = BusinessType.INSERT)
    public Response<Object> create(@RequestBody ContainerDO containerDO) {
        Long l = business.create(containerDO);
        return ResponseHelper.success().withDataId(l);
    }

    @PutMapping
    @ApiOperation("修改货柜信息")
    //@PreAuthorize("@ss.hasPermi('container:container:edit')")
    @Log(title = "货柜", businessType = BusinessType.UPDATE)
    public Response<String> update(@RequestBody ContainerUpdateDTO cabinet) {
        business.update(cabinet);
        return ResponseHelper.success("修改成功");
    }

    @DeleteMapping("/{ids}")
    @ApiOperation("删除货柜信息")
    //@PreAuthorize("@ss.hasPermi('container:container:remove')")
    public Response<String> remove(@PathVariable Long... ids) {
        business.delete(ids);
        return ResponseHelper.success("删除成功");
    }

    @GetMapping("/listBySiteId")
    @ApiOperation("根据网点ID查找网点下的货柜信息")
    public Response<List<CabinetStatisticsVO>> list(CabinetParam param) {
        List<CabinetStatisticsVO> list = aggregateService.searchCabinet(param);
        return ResponseHelper.successWithPage(list);
    }

    @ApiOperation("获取代理商下货柜信息")
    @GetMapping("/listByAgent")
    public Response<List<CabinetStatisticsVO>> listByAgent(CabinetParam param) {
        List<CabinetStatisticsVO> list = aggregateService.searchCabinet(param);
        return ResponseHelper.success(list);
    }

    @ApiModelProperty("批量设置商品")
    //@PreAuthorize("@ss.hasPermi('container:container:product')")
    @PostMapping("/batchSetProduct")
    public Response<String> batchSetProduct(@RequestBody SetProductDTO dto) {
        business.batchSetProduct(dto);
        return ResponseHelper.success("操作成功");
    }

    @ApiOperation("批量设置商品商品查询")
    @GetMapping("/specificSearch")
    public Response<List<SpecificCabinetVO>> specificSearch(CabinetParam param) {
        List<SpecificCabinetVO> list = aggregateService.cabinetSpecificSearch(param);
        return ResponseHelper.success(list);
    }

    @ApiOperation("解绑货柜")
    //@PreAuthorize("@ss.hasPermi('container:container:handlefree')")
    @PostMapping("/unbindCabinet")
    public Response<String> unbindCabinet(@RequestParam("containerId") Long containerId) {
        business.unbindCabinet(Lists.newArrayList(containerId));
        return ResponseHelper.success();
    }

    @ApiOperation("一键解绑")
    @PostMapping("/unbindAll")
    public Response<String> unbindAll(@RequestBody CabinetUnbindDTO dto) {
        // FIXME 前端网点一键解绑需要修改
        business.unbindBySite(dto);
        return ResponseHelper.success();
    }

    @ApiOperation("批量换绑")
    @PostMapping("/batchChange")
    public Response<String> batchChange(@Valid @RequestBody CabinetChangeDTO dto) {
        business.batchChange(dto);
        return ResponseHelper.success();
    }


    /**
     * ------------------------------------------搜索栏------------------------------------------
     */

    @ApiOperation("货柜名称匹配搜索")
    @GetMapping("/searchName")
    public Response<List<String>> searchName(@RequestParam("name") String name) {
        return ResponseHelper.successWithPage(business.searchName(name));
    }

    @ApiOperation("网点名称匹配搜索")
    @GetMapping("/searchSiteName")
    public Response<List<String>> searchSiteName(@RequestParam("siteName") String siteName) {
        return ResponseHelper.successWithPage(business.searchSiteName(siteName));
    }

    @ApiOperation("代理商名称匹配搜索")
    @GetMapping("/searchAgentName")
    public Response<List<String>> searchAgentName(@RequestParam("agentName") String agentName) {
        return ResponseHelper.successWithPage(business.searchAgentName(agentName));
    }
}
