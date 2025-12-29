package com.yunji.cabinet.dao;

import com.yunji.cabinet.domain.UpgradeFileDO;
import com.yunji.cabinet.params.CabinetVersionParam;
import com.yunji.common.base.IBaseDao;

import java.util.List;

public interface IUpgradeFileDao extends IBaseDao<UpgradeFileDO> {
    List<UpgradeFileDO> search(CabinetVersionParam param);

    boolean checkUniqueName(Long fileId, String fileName);

    void cancelAllUpgrade(String fileCode);

    void autoUpgrade(Long fileId);

    UpgradeFileDO getCurrentVersionFile(String versionPrefix);
}
