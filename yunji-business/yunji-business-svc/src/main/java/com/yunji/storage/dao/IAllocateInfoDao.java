package com.yunji.storage.dao;


import com.yunji.common.base.IBaseDao;
import com.yunji.storage.bo.AllocateInfoListQueryBO;
import com.yunji.storage.domain.AllocateInfoDO;

import java.util.List;

public interface IAllocateInfoDao extends IBaseDao<AllocateInfoDO> {
    List<AllocateInfoDO> search(AllocateInfoListQueryBO bo);

    boolean deleteByAllocateIds(Long... allocateIds);
}
