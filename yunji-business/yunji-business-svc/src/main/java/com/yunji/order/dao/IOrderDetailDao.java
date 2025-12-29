package com.yunji.order.dao;

import com.yunji.common.base.IBaseDao;
import com.yunji.order.domain.OrderDetailDO;

import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2025/3/18 15:24
 * @description : TODO
 **/
public interface IOrderDetailDao extends IBaseDao<OrderDetailDO> {
    List<OrderDetailDO> getListByOid(Long orderId);

    List<OrderDetailDO> getListByOds(List<Long> orderIds);

    List<String> getNamesByOrderId(Long orderId);
}
