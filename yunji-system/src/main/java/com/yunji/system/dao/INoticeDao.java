package com.yunji.system.dao;

import com.yunji.common.base.IBaseDao;
import com.yunji.common.model.domain.NoticeDO;
import com.yunji.common.model.params.NoticeParams;

import java.util.List;

public interface INoticeDao extends IBaseDao<NoticeDO> {
    List<NoticeDO> getPageList(NoticeParams params);

}
