package com.yunji.web.pc.product;

import com.yunji.common.annotation.Log;
import com.yunji.common.base.BaseController;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import com.yunji.common.enums.common.BusinessType;
import com.yunji.common.utils.ExcelUtil;
import com.yunji.product.business.ProductUnitBusiness;
import com.yunji.product.domain.ProductUnitDO;
import com.yunji.product.params.UnitParam;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;


/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.web.product
 * @Title: ProductUnitController
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-13 16:19:32      V1.0        HuaAo       新建类
 */
@Api(tags = "管理端-商品单位")
@RestController
@RequestMapping("/container/unit")
public class ProductUnitController extends BaseController {

    @Resource
    ProductUnitBusiness business;

    /**
     * 查询商品单位列表
     */
    @ApiOperation("查询商品单位列表")
    @GetMapping("/list")
    public Response<List<ProductUnitDO>> list(@Valid UnitParam param) {
        List<ProductUnitDO> list = business.search(param);
        return ResponseHelper.successWithPage(list);
    }

    /**
     * 导出商品单位列表
     */
    @ApiOperation("导出商品单位列表")
    @Log(title = "商品类型", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(UnitParam param) {
        List<ProductUnitDO> list = business.search(param);
        ExcelUtil<ProductUnitDO> util = new ExcelUtil<ProductUnitDO>(ProductUnitDO.class);
        util.exportExcel(response, list, "商品单位数据");
    }

    /**
     * 获取商品单位详细信息
     */
    @ApiOperation("获取商品单位详细信息")
    @GetMapping(value = "/{id}")
    public Response<ProductUnitDO> getInfo(@PathVariable("id") Long id) {
        return ResponseHelper.success(business.select(id));
    }

    /**
     * 新增商品单位
     */
    @ApiOperation("新增商品单位")
    @Log(title = "商品单位", businessType = BusinessType.INSERT)
    @PostMapping
    public Response<Long> create(@RequestBody ProductUnitDO productUnit) {
        return ResponseHelper.success(business.create(productUnit));
    }

    /**
     * 修改商品单位
     */
    @ApiOperation("修改商品单位")
    @Log(title = "商品单位", businessType = BusinessType.UPDATE)
    @PutMapping
    public Response<String> update(@RequestBody ProductUnitDO productUnit) {
        business.update(productUnit);
        return ResponseHelper.success("修改成功");
    }

    /**
     * 删除商品单位
     */
    @ApiOperation("删除商品单位")
    @Log(title = "商品单位", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public Response<String> remove(@PathVariable Long... ids) {
        business.delete(ids);
        return ResponseHelper.success("删除成功");
    }

    @ApiOperation("查看商品单位是否被应用")
    @GetMapping("/inUse/{unitId}")
    public Response<Boolean> inUse(@PathVariable Long unitId) {
        return ResponseHelper.success(business.inUse(unitId));
    }

}