package com.yunji.cabinet.dao;

import com.yunji.cabinet.bo.FillCargoQueryBO;
import com.yunji.cabinet.bo.FillCargoSelectBO;
import com.yunji.cabinet.domain.FillCargoInfoDO;
import com.yunji.common.base.IBaseDao;

import java.util.List;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.cabinet.dao
 * @Title: IFillCargoDao
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-11-01 15:13:56      V1.0        HuaAo       新建类
 */

public interface IFillCargoInfoDao extends IBaseDao<FillCargoInfoDO> {

    FillCargoInfoDO select(FillCargoSelectBO bo);

    List<FillCargoInfoDO> search(FillCargoQueryBO param);
}