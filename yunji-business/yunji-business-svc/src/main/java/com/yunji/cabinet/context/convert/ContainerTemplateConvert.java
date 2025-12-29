package com.yunji.cabinet.context.convert;

import com.yunji.cabinet.device.ContainerTypeEnum;
import com.yunji.cabinet.domain.CabinetTemplateCellDO;
import com.yunji.cabinet.domain.CabinetTemplateDO;
import com.yunji.common.enums.common.UserType;

public class ContainerTemplateConvert {

    public static CabinetTemplateDO agentDefaultTemplate(Long agentId, Long belongId) {
        CabinetTemplateDO domain = new CabinetTemplateDO();
        domain.setAgentId(agentId);
        domain.setTemplateName("默认商品模板1");
        domain.setUserType(UserType.AGENT.getCode());
        domain.setBelongId(belongId);
        domain.setTypeCode(ContainerTypeEnum.WIPE.getTypeCode());
        domain.setNums(1);
        return domain;
    }

    public static CabinetTemplateCellDO agentDefaultTemplateCell(Long templateId, Long productId, Integer ordinal) {
        CabinetTemplateCellDO domain = new CabinetTemplateCellDO();
        domain.setTemplateId(templateId);
        domain.setProductId(productId);
        domain.setOrdinal(ordinal);
        return domain;
    }

}
