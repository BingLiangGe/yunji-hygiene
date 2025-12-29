package com.yunji.cabinet.dao;

import com.yunji.cabinet.domain.UpgradeFileLogDO;
import com.yunji.cabinet.params.CabinetVersionLogParam;
import com.yunji.common.base.IBaseDao;

import java.util.List;

public interface IUpgradeFileLogDao extends IBaseDao<UpgradeFileLogDO> {

    List<UpgradeFileLogDO> search(CabinetVersionLogParam param);
}
