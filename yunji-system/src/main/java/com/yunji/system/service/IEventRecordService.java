package com.yunji.system.service;

import com.yunji.common.model.params.EventRecordParam;
import com.yunji.common.model.vo.EventRecordVO;

import java.util.List;

public interface IEventRecordService {
    List<EventRecordVO> search(EventRecordParam param);
}
