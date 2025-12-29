package com.yunji.cabinet.service;

import com.yunji.cabinet.domain.UpgradeFileLogDO;
import com.yunji.cabinet.params.CabinetVersionLogParam;

import java.util.List;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.cabinet.service
 * @Title: ICabinetVersionLogService
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-07-02 11:53:25      V1.0        HuaAo       新建类
 */

public interface IUpgradeFileLogService {

    List<UpgradeFileLogDO> search(CabinetVersionLogParam cabinetVersionLogParam);

    boolean create(UpgradeFileLogDO upgradeFileLog);

    UpgradeFileLogDO select(Long id);

    boolean update(UpgradeFileLogDO log);

}