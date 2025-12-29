package com.yunji.web.pc.order;

import com.google.common.collect.Lists;
import com.yunji.common.annotation.Log;
import com.yunji.common.base.BaseController;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import com.yunji.common.enums.common.BusinessType;
import com.yunji.common.utils.ExcelUtil;
import com.yunji.order.business.OrderBusiness;
import com.yunji.order.domain.OrderDO;
import com.yunji.order.dto.OrderPageDTO;
import com.yunji.system.context.SystemContext;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import jodd.system.SystemUtil;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2025/3/31 19:00
 * @description : TODO
 */
@Api(tags = "管理端-订单模块")
@RestController
@RequestMapping("/container/order")
public class OrderController extends BaseController {
    @Resource
    private OrderBusiness orderBusiness;

    @ApiOperation("查询订单列表")
    //@PreAuthorize("@ss.hasPermi('container:order:query')")
    @PostMapping("/list")
    public Response<List<OrderDO>> list(@Valid @RequestBody OrderPageDTO param) {
        List<OrderDO> list = orderBusiness.orderScopeList(param);
        return ResponseHelper.successWithPage(list, param.getTotal());
    }

    @ApiOperation("导出订单列表")
    @Log(title = "订单", businessType = BusinessType.EXPORT)
    //@PreAuthorize("@ss.hasPermi('container:order:export')")
    @PostMapping("/export")
    public void export(@RequestBody OrderPageDTO param) throws InterruptedException {
        param.setExport(true);
        List<OrderDO> list = orderBusiness.orderScopeList(param);
        ExcelUtil<OrderDO> util = new ExcelUtil<>(OrderDO.class);
        List<String> fieldList = Lists.newArrayList("updateTime", "updateName", "remarks", "createBy",
                "createName", "updateBy", "createTime");
        if (!SystemContext.isPlate())
            fieldList.add("costPrice");
        if (SystemContext.isSite()) {
            fieldList.add("agentName");
            fieldList.add("agentPhone");
            fieldList.add("agentScale");
        }
        util.hideColumn(fieldList);
        util.exportExcel(response, list, "订单数据");
    }

    @ApiOperation("获取订单详细信息")
    //@PreAuthorize("@ss.hasPermi('container:order:details')")
    @GetMapping(value = "/{id}")
    public Response<OrderDO> getInfo(@PathVariable("id") Long id) {
        return ResponseHelper.success(orderBusiness.getOrderAndDetailNums(id));
    }

    @ApiOperation("修改订单")
    @Log(title = "订单", businessType = BusinessType.UPDATE)
    @PutMapping
    public Response<String> edit(@RequestBody OrderDO order) {
        orderBusiness.updateOrder(order);
        return ResponseHelper.success();
    }
}
