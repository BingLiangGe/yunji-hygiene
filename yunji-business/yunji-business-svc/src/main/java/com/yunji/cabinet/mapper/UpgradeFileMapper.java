package com.yunji.cabinet.mapper;

import com.github.yulichang.base.MPJBaseMapper;
import com.yunji.cabinet.domain.UpgradeFileDO;
import org.apache.ibatis.annotations.Update;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.cabinet.mapper
 * @Title: CabinetVersionMapper
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-07-01 14:06:56      V1.0        HuaAo       新建类
 */

public interface UpgradeFileMapper extends MPJBaseMapper<UpgradeFileDO> {

    @Update("update t_upgrade_file set current_version = 0 where file_code like concat(SUBSTRING_INDEX(#{fileCode} ,'-','4'),'%')")
    void cancelAllUpgrade(String fileCode);
}