package com.yunji.cabinet.dao;

import com.yunji.cabinet.domain.TakeDeliveryInfoDO;
import com.yunji.cabinet.params.TakeDeliverParam;
import com.yunji.common.base.IBaseDao;

import java.util.List;

public interface ITakeDeliveryInfoDao extends IBaseDao<TakeDeliveryInfoDO> {
    List<TakeDeliveryInfoDO> getPageList(TakeDeliverParam param);
}
