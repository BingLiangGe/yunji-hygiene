package com.yunji.base.dao;

import com.yunji.base.dto.AgentFieldDTO;
import com.yunji.common.base.IBaseDao;
import com.yunji.common.model.domain.AgentDO;

import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/12/6 15:47
 * @description : TODO
 **/
public interface IAgentDao extends IBaseDao<AgentDO> {


    List<AgentDO> listByBelongIds(List<Long> belongIds);

    List<String> searchTableFiled(AgentFieldDTO param);

    AgentDO getByBelongId(Long belongId);
}
