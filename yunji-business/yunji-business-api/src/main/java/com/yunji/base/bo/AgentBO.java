package com.yunji.base.bo;

import com.yunji.common.model.domain.AgentDO;
import com.yunji.common.model.domain.BelongDO;
import lombok.Data;

/**
 * @author : peter-zhu
 * @date : 2024/12/19 17:17
 * @description : TODO
 **/
@Data
public class AgentBO {
    private AgentDO domain;
    private BelongDO belong;
}
