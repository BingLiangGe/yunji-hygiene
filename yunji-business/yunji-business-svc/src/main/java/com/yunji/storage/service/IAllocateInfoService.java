package com.yunji.storage.service;

import com.yunji.storage.bo.AllocateInfoListQueryBO;
import com.yunji.storage.domain.AllocateInfoDO;

import java.util.List;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.storage.service
 * @Title: IAllocateInfoService
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-20 15:06:11      V1.0        HuaAo       新建类
 */

public interface IAllocateInfoService {

    List<AllocateInfoDO> search(AllocateInfoListQueryBO bo);

    boolean delete(Long... infoIds);

    boolean create(AllocateInfoDO create);

    boolean update(AllocateInfoDO update);

    boolean deleteByAllocateIds(Long... allocateIds);
}