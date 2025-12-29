package com.yunji.storage.service;

import com.yunji.storage.bo.DiscardInfoListQueryBO;
import com.yunji.storage.domain.DiscardInfoDO;

import java.util.List;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.storage.service
 * @Title: IDiscardInfoServiceImpl
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-08-24 14:36:40      V1.0        HuaAo       新建类
 */

public interface IDiscardInfoService {

    List<DiscardInfoDO> search(DiscardInfoListQueryBO bo);

    boolean deleteByInfoIds(List<Long> infoIds);

    boolean create(DiscardInfoDO discardInfo);

    boolean update(DiscardInfoDO discardInfo);

    boolean deleteByDiscardIds(Long... discardIds);
}