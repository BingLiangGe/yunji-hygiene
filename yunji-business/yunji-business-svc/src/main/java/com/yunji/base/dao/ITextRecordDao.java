package com.yunji.base.dao;

import com.yunji.common.base.IBaseDao;
import com.yunji.common.model.domain.TextRecordDO;
import com.yunji.common.model.dto.TextRecordDTO;

import java.util.List;

public interface ITextRecordDao extends IBaseDao<TextRecordDO> {
    List<TextRecordDO> getPageList(TextRecordDTO dto);

    boolean checkUniqueTextType(Integer textType, Long textId);
}
