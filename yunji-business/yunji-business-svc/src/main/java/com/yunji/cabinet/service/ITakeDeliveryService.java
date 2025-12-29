package com.yunji.cabinet.service;

import com.yunji.cabinet.domain.TakeDeliveryDO;
import com.yunji.cabinet.domain.TakeDeliveryInfoDO;
import com.yunji.cabinet.params.RecordParam;
import com.yunji.cabinet.vo.TakeDeliveryVO;

import java.util.List;

public interface ITakeDeliveryService {
    void create(TakeDeliveryDO takeDeliveryDO, List<TakeDeliveryInfoDO> infoList);

    List<TakeDeliveryVO> searchPageList(RecordParam param);
}
