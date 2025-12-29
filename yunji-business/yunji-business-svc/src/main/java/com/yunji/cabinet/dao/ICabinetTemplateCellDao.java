package com.yunji.cabinet.dao;

import com.yunji.cabinet.bo.CabinetCellListQueryBO;
import com.yunji.cabinet.bo.TemplateCellResetBO;
import com.yunji.cabinet.domain.CabinetTemplateCellDO;
import com.yunji.common.base.IBaseDao;

import java.util.List;

public interface ICabinetTemplateCellDao extends IBaseDao<CabinetTemplateCellDO> {
    int resetCell(TemplateCellResetBO cell);

    List<CabinetTemplateCellDO> searchTemplateCells(CabinetCellListQueryBO param);

    boolean deleteByTemplateIds(List<Long> list);

    void deleteByBelongId(Long belongId);
}
