package com.yunji.product.dao;

import com.yunji.common.base.IBaseDao;
import com.yunji.product.domain.BrandDO;
import com.yunji.product.params.BrandParam;

import java.util.List;

public interface IProductBrandDao extends IBaseDao<BrandDO> {
    List<BrandDO> search(BrandParam param);

}
