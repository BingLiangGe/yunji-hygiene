package com.yunji.product.dao;

import com.yunji.common.base.IBaseDao;
import com.yunji.product.bo.AttrValuesListQueryBO;
import com.yunji.product.domain.AttrValuesDO;

import java.util.List;

public interface IAttrValuesDao extends IBaseDao<AttrValuesDO> {
    boolean deleteByAttrIds(Long... attrIds);

    List<AttrValuesDO> search(AttrValuesListQueryBO bo);
}
