package com.yunji.product.service;

import com.yunji.product.domain.ProductTypeDO;
import com.yunji.product.params.ProductTypeParam;

import java.util.List;

/**
 * @Project yunji-hygiene
 * @Package com.yunji.product.service
 * @FileName IProductTypeService.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * @Company com
 * @Version 1.0
 * @Since JDK1.8.0_201
 * @CreateTime 2024-04-01 23:38:08
 * @Description 商品类型接口
 * @Modification History
 * Author					History Time			Version			Description
 * ----------------------------------------------------------------------------
 * HuaAo				2024-04-01 23:38:08		1.0				1.0
 */
public interface IProductTypeService {
    /**
     * @Title search
     * @Desc 查询商品类型列表
     * @Date 2024-06-12 10:41:23.794
     * @Return List<ProductType> 商品类型列表
     */
    List<ProductTypeDO> search(ProductTypeParam param);

    /**
     * @param id 商品类型ID
     * @Title select
     * @Desc 获取商品类型详情
     * @Date 2024-06-12 10:53:20.779
     * @Return ProductType 商品类型详情
     */
    ProductTypeDO select(Long id);

    /**
     * @param productType 商品类型信息
     * @Title create
     * @Desc 创建商品类型信息
     * @Date 2024-06-12 10:49:08.959
     * @Return boolean 创建结果
     */
    boolean create(ProductTypeDO productType);

    /**
     * @param productType 商品类型信息
     * @Title update
     * @Desc 更新商品类型信息
     * @Date 2024-06-12 10:49:36.909
     * @Return boolean 更新结果
     */
    boolean update(ProductTypeDO productType);

    /**
     * @param ids 商品类型ID数组
     * @Title delete
     * @Desc 删除商品类型信息
     * @Date 2024-06-12 10:35:23.372
     * @Return boolean 删除结果
     */
    boolean delete(Long... ids);

    ProductTypeDO getById(Integer productTypeId);
}
