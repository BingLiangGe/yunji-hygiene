package com.yunji.base.dao;


import com.yunji.base.domain.MalfunctionDO;
import com.yunji.common.base.IBaseDao;
import com.yunji.common.model.params.MalfunctionParam;

import java.util.List;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.message.dao
 * @Title: IMalfunctionDao
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-10-30 14:30:37      V1.0        HuaAo       新建类
 */

public interface IMalfunctionDao extends IBaseDao<MalfunctionDO> {

    List<MalfunctionDO> search(MalfunctionParam param);
}