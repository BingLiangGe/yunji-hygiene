package com.yunji.system.dao;

import com.yunji.common.base.IBaseDao;
import com.yunji.common.model.domain.NoticeImeiDO;

import java.util.List;

public interface INoticeImeiDao extends IBaseDao<NoticeImeiDO> {
    List<NoticeImeiDO> selectNoConsume();

    void consumeNotice();

    NoticeImeiDO getNoticeImei(String imei, Integer code);
}
