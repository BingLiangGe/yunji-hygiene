package com.yunji.order.dao;

import com.yunji.common.base.IBaseDao;
import com.yunji.order.bo.OrderScaleBO;
import com.yunji.order.domain.OrderScaleDO;
import com.yunji.order.dto.OrderScaleParam;
import com.yunji.order.vo.OrderScaleVO;

import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/12/16 14:58
 * @description : TODO
 **/
public interface IOrderScaleDao extends IBaseDao<OrderScaleDO> {
    List<OrderScaleDO> getOrderScaleList(OrderScaleBO param);

    List<OrderScaleVO> orderScaleVOList(OrderScaleParam param);
}
