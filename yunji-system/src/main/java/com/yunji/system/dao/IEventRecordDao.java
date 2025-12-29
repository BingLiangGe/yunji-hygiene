package com.yunji.system.dao;

import com.yunji.common.base.IBaseDao;
import com.yunji.common.model.bo.EventRecordSelectBO;
import com.yunji.common.model.domain.EventRecordDO;
import com.yunji.common.model.params.EventRecordParam;

import java.util.List;

public interface IEventRecordDao extends IBaseDao<EventRecordDO> {
    List<EventRecordDO> search(EventRecordParam param);

    EventRecordDO select(EventRecordSelectBO bo);

}
