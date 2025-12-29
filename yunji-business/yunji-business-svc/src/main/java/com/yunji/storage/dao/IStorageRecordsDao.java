package com.yunji.storage.dao;

import com.yunji.common.base.IBaseDao;
import com.yunji.storage.bo.StorageRecordsListQueryBO;
import com.yunji.storage.domain.StorageRecordsDO;

import java.util.List;

public interface IStorageRecordsDao extends IBaseDao<StorageRecordsDO> {
    List<StorageRecordsDO> search(StorageRecordsListQueryBO bo);

    boolean deleteByTicketIds(Long... ticketIds);
}
