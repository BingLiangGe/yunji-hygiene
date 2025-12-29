package com.yunji.system.dao;


import com.yunji.common.base.IBaseDao;
import com.yunji.common.model.domain.CaptchaPicsDO;
import com.yunji.common.model.params.CaptchaPicsParam;

import java.util.List;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.common.dao
 * @Title: ICapchaPicsDao
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-11-19 11:25:25      V1.0        HuaAo       新建类
 */

public interface ICaptchaPicsDao extends IBaseDao<CaptchaPicsDO> {

    List<CaptchaPicsDO> pageList(CaptchaPicsParam param);

    List<CaptchaPicsDO> search(CaptchaPicsDO param);
}