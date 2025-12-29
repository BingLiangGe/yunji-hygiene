package com.yunji.base.dao;

import com.yunji.base.bo.ChangeBindBO;
import com.yunji.base.bo.StaffAccountModifyBO;
import com.yunji.common.base.IBaseDao;
import com.yunji.common.base.Triple;
import com.yunji.common.event.entity.BalanceAmountDTO;
import com.yunji.common.model.domain.StaffDO;
import com.yunji.common.model.dto.StaffFiledDTO;
import com.yunji.order.dto.BalancePageDTO;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/12/13 15:01
 * @description : TODO
 **/
public interface IStaffDao extends IBaseDao<StaffDO> {
    List<String> searchTableField(StaffFiledDTO param);

    boolean changeAgent(ChangeBindBO bo);

    List<StaffDO> listByManagerId(Long managerId);

    List<StaffDO> listByAgentId(Long staffId);

    List<StaffDO> listByBelongId(Long belongId);

    boolean updateStaffAccount(StaffAccountModifyBO build);

    StaffDO getByPhone(String phone);

    boolean existsPhone(Long excludeId, String phone);

    List<StaffDO> scopeList();

    boolean updateAccount(BalanceAmountDTO amt);

    BalanceAmountDTO getAccount(Long accountId);

    List<Triple<Long, Long, BigDecimal>> listStaffExceed(Long staffId);

    List<StaffDO> staffPage(BalancePageDTO dto);

    List<Long> listUnDeployStaffIdByLid(Long locationId);
}
