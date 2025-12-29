package com.yunji.web.pc.product;

import com.yunji.common.annotation.Log;
import com.yunji.common.base.BaseController;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import com.yunji.common.enums.common.BusinessType;
import com.yunji.common.utils.ExcelUtil;
import com.yunji.product.business.ProductBrandBusiness;
import com.yunji.product.domain.BrandDO;
import com.yunji.product.params.BrandParam;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;


/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.web.product
 * @Title: ProductBrandController
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-14 10:08:18      V1.0        HuaAo       新建类
 */
@Api(tags = "管理端-商品品牌")
@RestController
@RequestMapping("/container/brand")
public class ProductBrandController extends BaseController {
    @Resource
    ProductBrandBusiness business;

    /**
     * 查询商品品牌列表
     */
    @ApiOperation("查询商品品牌列表")
    @GetMapping("/list")
    public Response<List<BrandDO>> list(@Valid BrandParam param) {
        List<BrandDO> list = business.search(param);
        return ResponseHelper.successWithPage(list);
    }

    /**
     * 导出商品品牌列表
     */
    @ApiOperation("导出商品品牌列表")
    @Log(title = "商品类型", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(BrandParam param) {
        List<BrandDO> list = business.search(param);
        ExcelUtil<BrandDO> util = new ExcelUtil<BrandDO>(BrandDO.class);
        util.exportExcel(response, list, "商品品牌数据");
    }

    /**
     * 获取商品品牌详细信息
     */
    @ApiOperation("获取商品品牌详细信息")
    @GetMapping(value = "/{id}")
    public Response<BrandDO> getInfo(@PathVariable("id") Long id) {
        return ResponseHelper.success(business.select(id));
    }

    /**
     * 新增商品品牌
     */
    @ApiOperation("新增商品品牌")
    @Log(title = "商品品牌", businessType = BusinessType.INSERT)
    @PostMapping
    public Response<Long> create(@RequestBody BrandDO brand) {
        return ResponseHelper.success(business.create(brand));
    }

    /**
     * 修改商品品牌
     */
    @ApiOperation("修改商品品牌")
    @Log(title = "商品品牌", businessType = BusinessType.UPDATE)
    @PutMapping
    public Response<String> update(@RequestBody BrandDO brand) {
        business.update(brand);
        return ResponseHelper.success("修改成功");
    }

    /**
     * 删除商品品牌
     */
    @ApiOperation("删除商品品牌")
    @Log(title = "商品品牌", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public Response<String> remove(@PathVariable Long... ids) {
        business.delete(ids);
        return ResponseHelper.success("删除成功");
    }


    @ApiOperation("查看商品品牌是否被应用")
    @GetMapping("/inUse/{brandId}")
    public Response<Boolean> inUse(@PathVariable Long brandId) {
        return ResponseHelper.success(business.inUse(brandId));
    }
}