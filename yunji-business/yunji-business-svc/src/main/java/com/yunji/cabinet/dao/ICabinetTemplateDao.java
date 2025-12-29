package com.yunji.cabinet.dao;

import com.yunji.base.bo.ChangeBindBO;
import com.yunji.cabinet.domain.CabinetTemplateDO;
import com.yunji.cabinet.dto.CabinetFiledDTO;
import com.yunji.common.base.IBaseDao;

import java.util.List;

public interface ICabinetTemplateDao extends IBaseDao<CabinetTemplateDO> {

    List<String> searchTableField(CabinetFiledDTO params);

    boolean changeAgent(ChangeBindBO bo);

    void deleteByBelongId(Long belongId);
}
