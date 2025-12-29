package com.yunji.cabinet.dao;

import com.yunji.cabinet.domain.CabinetCycleDO;
import com.yunji.cabinet.dto.CabinetCycleDTO;
import com.yunji.common.base.IBaseDao;

import java.util.Date;
import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/10/31 17:38
 * @description : TODO
 **/
public interface IContainerCycleDao extends IBaseDao<CabinetCycleDO> {


    List<CabinetCycleDO> cyclePageList(CabinetCycleDTO pageParam);

    void modifyNewestCycle(Long id, Date date);
}
