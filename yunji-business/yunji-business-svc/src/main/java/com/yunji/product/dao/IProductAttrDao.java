package com.yunji.product.dao;

import com.yunji.common.base.IBaseDao;
import com.yunji.product.bo.AttrListQueryBO;
import com.yunji.product.domain.AttrDO;

import java.util.List;

public interface IProductAttrDao extends IBaseDao<AttrDO> {
    List<AttrDO> search(AttrListQueryBO bo);
}
