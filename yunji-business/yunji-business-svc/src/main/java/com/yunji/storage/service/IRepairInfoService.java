package com.yunji.storage.service;

import com.yunji.storage.bo.RepairInfoListQueryBO;
import com.yunji.storage.domain.RepairInfoDO;

import java.util.List;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.storage.service
 * @Title: IRepairInfoService
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-27 19:55:29      V1.0        HuaAo       新建类
 */

public interface IRepairInfoService {

    List<RepairInfoDO> search(RepairInfoListQueryBO bo);

    boolean delete(List<Long> infoIds);

    boolean create(RepairInfoDO repairInfo);

    boolean update(RepairInfoDO repairInfo);

    boolean deleteByRepairIds(Long... repairIds);
}