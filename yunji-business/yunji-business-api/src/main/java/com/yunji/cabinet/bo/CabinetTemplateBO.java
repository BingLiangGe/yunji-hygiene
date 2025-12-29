package com.yunji.cabinet.bo;

import com.yunji.cabinet.domain.CabinetTemplateCellDO;
import com.yunji.cabinet.domain.CabinetTemplateDO;
import lombok.Data;

import java.util.List;

@Data
public class CabinetTemplateBO {
    private CabinetTemplateDO cabinetTemplate;
    private List<CabinetTemplateCellDO> cellList;
}
