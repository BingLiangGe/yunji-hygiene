package com.yunji.order.dao;

import com.yunji.common.base.IBaseDao;
import com.yunji.order.domain.RequestDO;

import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/12/16 14:58
 * @description : TODO
 **/
public interface IRequestDao extends IBaseDao<RequestDO> {
    List<RequestDO> listByCodeType(String tradeCode, Integer tradeType);
}
