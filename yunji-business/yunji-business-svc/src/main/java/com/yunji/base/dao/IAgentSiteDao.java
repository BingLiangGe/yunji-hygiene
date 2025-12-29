package com.yunji.base.dao;

import com.yunji.base.domain.AgentSiteDO;
import com.yunji.common.base.IBaseDao;

import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/12/6 15:50
 * @description : TODO
 **/
public interface IAgentSiteDao extends IBaseDao<AgentSiteDO> {

    List<AgentSiteDO> search(AgentSiteDO agentSite);

    List<AgentSiteDO> listBySiteIds(List<Long> list);

    boolean deleteBySiteIds(Long... ids);
}
