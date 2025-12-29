package com.yunji.storage.dao;

import com.yunji.common.base.IBaseDao;
import com.yunji.storage.bo.RepairInfoListQueryBO;
import com.yunji.storage.domain.RepairInfoDO;

import java.util.List;

public interface IRepairInfoDao extends IBaseDao<RepairInfoDO> {
    List<RepairInfoDO> search(RepairInfoListQueryBO bo);

    boolean removeByRepairIds(Long... repairIds);
}
