package com.yunji.cabinet.dao;

import com.yunji.cabinet.domain.TakeDeliveryDO;
import com.yunji.cabinet.params.RecordParam;
import com.yunji.cabinet.vo.TakeDeliveryVO;
import com.yunji.common.base.IBaseDao;

import java.util.List;

public interface ITakeDeliveryDao extends IBaseDao<TakeDeliveryDO> {
    List<TakeDeliveryVO> searchPageList(RecordParam param);
}
