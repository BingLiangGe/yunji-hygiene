package com.yunji.order.dao;

import com.yunji.common.base.IBaseDao;
import com.yunji.order.domain.OrderOrdinalDO;

import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2025/4/3 14:39
 * @description : TODO
 **/
public interface IOrderOrdinalDao extends IBaseDao<OrderOrdinalDO> {
    List<Integer> getOrdinalsByOrderId(Long orderId);
}