package com.yunji.cabinet.service;

import com.yunji.cabinet.domain.TakeDeliveryInfoDO;
import com.yunji.cabinet.params.TakeDeliverParam;

import java.util.List;

public interface ITakeDeliveryInfoService {
    void create(TakeDeliveryInfoDO infoDO);

    List<TakeDeliveryInfoDO> pageList(TakeDeliverParam param);
}
