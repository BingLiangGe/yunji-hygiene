package com.yunji.product.dao;

import com.yunji.common.base.IBaseDao;
import com.yunji.product.domain.ProductTypeDO;
import com.yunji.product.params.ProductTypeParam;

import java.util.List;

public interface IProductTypeDao extends IBaseDao<ProductTypeDO> {
    List<ProductTypeDO> search(ProductTypeParam param);
}
