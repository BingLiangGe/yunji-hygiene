package com.yunji.product.cache;

import com.yunji.common.model.cache.ProductAgentCacheDTO;
import com.yunji.common.model.cache.ProductAttrCacheDTO;
import com.yunji.common.model.cache.ProductBelongCacheDTO;
import com.yunji.common.model.cache.ProductCacheDTO;
import com.yunji.product.domain.BrandDO;
import com.yunji.product.domain.ProductTypeDO;
import com.yunji.product.domain.ProductUnitDO;
import com.yunji.product.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;


@Service
public class ProductCache {

    // 商品模块
    private static IProductService productService;
    private static IProductTypeService productTypeService;
    private static IProductAttrsService productAttrsService;
    private static IProductAgentService productAgentService;
    private static IProductBrandService productBrandService;
    private static IProductUnitService productUnitService;


    @Autowired
    protected void setProductUnitService(IProductUnitService productUnitService) {
        ProductCache.productUnitService = productUnitService;
    }

    @Autowired
    protected void setProductBrandService(IProductBrandService productBrandService) {
        ProductCache.productBrandService = productBrandService;
    }


    @Autowired
    protected void setProductAgentService(IProductAgentService productAgentService) {
        ProductCache.productAgentService = productAgentService;
    }

    @Autowired
    protected void setProductAttrsService(IProductAttrsService productAttrsService) {
        ProductCache.productAttrsService = productAttrsService;
    }

    @Autowired
    protected void setProductTypeService(IProductTypeService productTypeService) {
        ProductCache.productTypeService = productTypeService;
    }

    @Autowired
    protected void setProductService(IProductService productService) {
        ProductCache.productService = productService;
    }

    public static ProductTypeDO getProductType(Integer productTypeId) {
        return productTypeService.getById(productTypeId);
    }

    public static String getProductTypeName(Integer productTypeId) {
        return Optional.ofNullable(getProductType(productTypeId)).map(ProductTypeDO::getName).orElse(null);
    }


    public static ProductCacheDTO getProduct(Long productId) {
        ProductCacheDTO cache = productService.getCacheById(productId);
        if (cache != null) {
            cache.setAttrValues(listProductAttr(productId));
            cache.setProductTypeName(getProductTypeName(cache.getProductType()));
            cache.setBrandName(getBrandName(cache.getBrandId()));
            cache.setUnitName(getUnitName(cache.getUnitId()));
        }
        return cache;
    }

    public static Integer getProductType(Long productId) {
        return Optional.ofNullable(getProduct(productId)).map(ProductCacheDTO::getProductType).orElse(null);
    }

    public static BigDecimal getProductHeight(Long productId) {
        return Optional.ofNullable(getProduct(productId)).map(ProductCacheDTO::getProductHeight).orElse(null);
    }

    public static String getAlbumPics(Long productId) {
        return Optional.ofNullable(getProduct(productId)).map(ProductCacheDTO::getAlbumPics).orElse(null);
    }

    public static BigDecimal getBottomHeight(Long productId) {
        return Optional.ofNullable(getProduct(productId)).map(ProductCacheDTO::getBottomHeight).orElse(null);
    }

    public static String getProductName(Long productId) {
        return Optional.ofNullable(getProduct(productId)).map(ProductCacheDTO::getProductName).orElse(null);
    }

    public static List<ProductAttrCacheDTO> listProductAttr(Long productId) {
        return productAttrsService.listCacheByProductId(productId);
    }

    public static ProductAgentCacheDTO getProductAgent(Long belongId, Long productId) {
        return productAgentService.getCacheByBelong(belongId, productId);
    }

    public static List<ProductAgentCacheDTO> getProductAgent(Long belongId, List<Long> productIds) {
        return productAgentService.getCacheByBelong(belongId, productIds);
    }

    public static ProductBelongCacheDTO getProductBelong(Long belongId, Long productId) {
        ProductBelongCacheDTO cache = new ProductBelongCacheDTO();
        cache.setProductDTO(getProduct(productId));
        cache.setProductAgentDTO(getProductAgent(belongId, productId));
        return cache;
    }

    public static BrandDO getProductBrand(Long brandId) {
        return productBrandService.getCacheById(brandId);
    }

    public static String getBrandName(Long brandId) {
        return Optional.ofNullable(getProductBrand(brandId)).map(BrandDO::getBrandName).orElse(null);
    }


    public static ProductUnitDO getProductUnit(Long unitId) {
        return productUnitService.getCacheById(unitId);
    }

    public static String getUnitName(Long unitId) {
        return Optional.ofNullable(getProductUnit(unitId)).map(ProductUnitDO::getUnitName).orElse(null);
    }
}
