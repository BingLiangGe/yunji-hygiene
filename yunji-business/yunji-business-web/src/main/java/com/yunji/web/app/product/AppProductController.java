package com.yunji.web.app.product;

import com.yunji.aggregate.model.dto.product.PricingParam;
import com.yunji.aggregate.model.dto.product.ProductDTO;
import com.yunji.aggregate.model.vo.product.PricingProductStatisticsVO;
import com.yunji.aggregate.model.vo.product.ProductStatisticsVO;
import com.yunji.aggregate.service.ProductAggregateService;
import com.yunji.common.annotation.Anonymous;
import com.yunji.common.base.BaseController;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import com.yunji.common.enums.common.UserType;
import com.yunji.product.business.ProductAgentBusiness;
import com.yunji.product.business.ProductBrandBusiness;
import com.yunji.product.business.ProductBusiness;
import com.yunji.product.domain.BrandDO;
import com.yunji.product.domain.ProductDO;
import com.yunji.product.domain.ProductTypeDO;
import com.yunji.product.dto.ProductAgentDTO;
import com.yunji.product.params.BrandParam;
import com.yunji.product.params.ProductBindParam;
import com.yunji.product.params.ProductTypeParam;
import com.yunji.product.service.IProductTypeService;
import com.yunji.product.vo.ProductBindVO;
import com.yunji.product.vo.ProductVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

/**
 * @Package com.yunji.web.product
 * FileName:	GateWayProductController.java
 * Copyright:	Copyright © 2024 云集互联 All Rights Reserved
 * Company:		云集互联
 * @version: 1.0
 * @since: JDK 1.8.0_202
 * Create at:   2024-04-08 09:31:06
 * Description:
 * 用户端商品交互
 * Modification History:
 * Author					Date						Version			Description
 * --------------------------------------------------------------------------------
 * HuaAo				2024-04-08 09:31:06			1.0				1.0 Version
 */
@Api(tags = "移动端-商品模块")
@RestController
@RequestMapping("/gateway/product")
public class AppProductController extends BaseController {
    @Resource
    ProductBusiness business;

    @Resource
    ProductBrandBusiness brandBusiness;

    @Resource
    ProductAggregateService aggregateService;

    @Resource
    private IProductTypeService productTypeService;
    @Resource
    private ProductAgentBusiness productAgentBusiness;

    @ApiOperation("查询商品信息列表")
    @GetMapping("/list")
    public Response<List<ProductStatisticsVO>> list(@Valid ProductDTO dto) {
        List<ProductStatisticsVO> list = aggregateService.searchProductList(dto);
        return ResponseHelper.successWithPage(list);
    }


    @ApiOperation("获取商品详细信息")
    @GetMapping(value = "/{id}")
    public Response<ProductVO> getInfo(@PathVariable("id") Long id) {
        return ResponseHelper.success(business.select(id));
    }

    /**
     * 查询商品信息列表
     */
//    @Anonymous
//    @ApiOperation("查询商品列表")
//    @GetMapping("/productList")
//    public Response<List<ProductVO>> list(ProductParam param) {
//        List<ProductVO> list = business.cabinetProduct(param);
//        return ResponseHelper.success(list);
//    }

    /**
     * 查询商品类型列表
     */
    @Anonymous
    @ApiOperation("查询商品类型列表")
    @GetMapping("/productTypeList")
    public Response<List<ProductTypeDO>> search(ProductTypeParam param) {
        List<ProductTypeDO> list = productTypeService.search(param);
        return ResponseHelper.success(list);
    }

    /**
     * 获取商品信息详细信息
     */
    @ApiOperation("获取商品信息详细信息")
    @GetMapping(value = "/queryById")
    public Response<ProductDO> getInfo(@RequestParam("id") Long id, @RequestParam("qrcode") String qrcode) {
        return ResponseHelper.success(business.select(id, qrcode));
    }

    @ApiOperation("员工获取商品列表")
    @GetMapping("/getProductList")
    public Response<List<ProductBindVO>> getProductList(ProductBindParam param) {
        return ResponseHelper.success(business.getProductList(param));
    }

    /**
     * 查询商品品牌列表
     */
    @ApiOperation("查询商品品牌列表")
    @GetMapping("/brandList")
    public Response<List<BrandDO>> list(@Valid BrandParam param) {
        List<BrandDO> list = brandBusiness.search(param);
        return ResponseHelper.successWithPage(list);
    }

    @ApiOperation("修改代理商初始价格")
    @PutMapping("/agentPrice")
    public Response<String> agentPrice(@RequestBody ProductAgentDTO dto) {
        productAgentBusiness.agentPrice(dto);
        return ResponseHelper.success("修改成功");
    }

    @ApiOperation("代理商定价列表")
    @GetMapping("/agentPricingList")
    public Response<List<PricingProductStatisticsVO>> agentPricingList(PricingParam pricingParam) {
        pricingParam.setUserType(UserType.AGENT.getCode());
        List<PricingProductStatisticsVO> list = aggregateService.searchAgentPrice(pricingParam);
        return ResponseHelper.successWithPage(list);
    }


    @ApiOperation("网点/经理用户定价列表")
    @GetMapping("/managerPricingList")
    public Response<List<PricingProductStatisticsVO>> managerPricingList(PricingParam pricingParam) {
        pricingParam.setUserType(UserType.SITE.getCode());
        List<PricingProductStatisticsVO> list = aggregateService.searchAgentPrice(pricingParam);
        return ResponseHelper.successWithPage(list);
    }


    @ApiOperation("修改授权商品信息")
    @PutMapping("/updateAccreditProduct")
    public Response<String> update(@RequestBody ProductAgentDTO dto) {
        productAgentBusiness.update(dto);
        return ResponseHelper.success("修改成功");
    }


}
