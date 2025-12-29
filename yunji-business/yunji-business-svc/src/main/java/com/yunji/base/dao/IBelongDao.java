package com.yunji.base.dao;

import com.yunji.base.bo.BelongSelectQueryBO;
import com.yunji.base.params.BelongPageParam;
import com.yunji.common.base.IBaseDao;
import com.yunji.common.event.entity.BalanceAmountDTO;
import com.yunji.common.model.domain.BelongDO;
import com.yunji.common.model.params.BelongSearchParam;

import java.math.BigDecimal;
import java.util.List;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.user.dao
 * @Title: BelongDao
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-10-23 16:50:34      V1.0        HuaAo       新建类
 */

public interface IBelongDao extends IBaseDao<BelongDO> {

    Integer selectStockStatus(Long belongId);

    List<BelongDO> listByAgentIds(String roleType, List<Long> agentIds);

    List<BelongDO> listByAgentIds(String roleType, Long agentId);

    List<BelongDO> listByPid(String roleType, Long pid);

    List<BelongDO> listById(String roleType, Long belongId);

    BelongDO getBySiteId(String roleType, Long siteId);

    BelongDO getByAgentId(String roleType, Long agentId);

    List<Long> getSiteIdsById(Long belongId);

    List<BelongDO> getByBelongType(String belongType);

    List<BelongDO> search(BelongPageParam belong);

    List<BelongDO> getByScaleType(Integer scaleType);

    List<String> searchTableField(BelongSearchParam param);

    boolean updateAccount(BalanceAmountDTO belong);

    BelongDO select(BelongSelectQueryBO bo);

    List<BelongDO> scopeList();

    BalanceAmountDTO getAccount(Long accountId);

    List<Long> getBelongIds(Long parentId);

    void recharge(Long belongId, BigDecimal rechargeAmount);
}