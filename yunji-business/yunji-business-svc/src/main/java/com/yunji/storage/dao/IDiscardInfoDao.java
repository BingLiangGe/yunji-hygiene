package com.yunji.storage.dao;

import com.yunji.common.base.IBaseDao;
import com.yunji.storage.bo.DiscardInfoListQueryBO;
import com.yunji.storage.domain.DiscardInfoDO;

import java.util.List;

public interface IDiscardInfoDao extends IBaseDao<DiscardInfoDO> {
    List<DiscardInfoDO> search(DiscardInfoListQueryBO bo);

    boolean deleteByDiscardIds(Long... discardIds);
}
