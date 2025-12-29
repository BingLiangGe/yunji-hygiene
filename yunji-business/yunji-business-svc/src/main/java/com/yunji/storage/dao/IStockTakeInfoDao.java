package com.yunji.storage.dao;

import com.yunji.common.base.IBaseDao;
import com.yunji.storage.bo.StockTakeInfoListQueryBO;
import com.yunji.storage.domain.StockTakeInfoDO;

import java.util.List;

public interface IStockTakeInfoDao extends IBaseDao<StockTakeInfoDO> {
    List<StockTakeInfoDO> search(StockTakeInfoListQueryBO bo);

    boolean deleteBYStockTakeIds(Long... stockTakeIds);
}
