package com.yunji.product.dao;

import com.yunji.common.base.IBaseDao;
import com.yunji.product.domain.ProductUnitDO;
import com.yunji.product.params.UnitParam;

import java.util.List;

public interface IProductUnitDao extends IBaseDao<ProductUnitDO> {
    List<ProductUnitDO> search(UnitParam param);
}
