package com.yunji.base.business;

import com.google.common.collect.Lists;
import com.yunji.base.context.convert.BalanceConvert;
import com.yunji.base.service.BelongService;
import com.yunji.base.service.StaffService;
import com.yunji.base.vo.BalanceVO;
import com.yunji.common.enums.business.BalanceEventEnum;
import com.yunji.common.enums.common.UserType;
import com.yunji.common.event.entity.BalanceAmountDTO;
import com.yunji.common.event.entity.BalanceEventDTO;
import com.yunji.common.model.domain.BelongDO;
import com.yunji.common.model.domain.StaffDO;
import com.yunji.common.model.dto.LoginInfo;
import com.yunji.order.dto.BalancePageDTO;
import com.yunji.system.context.SystemContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author : peter-zhu
 * @date : 2025/7/10 13:19
 * @description : TODO
 **/
@Slf4j
@Service
public class BalanceBusiness {
    @Resource
    private BelongService belongService;
    @Resource
    private StaffService staffService;

    public BalanceVO getCurrentBalance() {
        return getCurrentBalance(null, null);
    }

    public BalanceVO getCurrentBalance(Long id, String userType) {
        BalanceVO balanceVO;
        if (id == null && userType == null) {
            LoginInfo user = SystemContext.getUser();
            userType = user.getUserType();
            id = UserType.STAFF.getCode().equals(userType) ? user.getUserId() : user.getBelongId();
        }
        if (UserType.STAFF.getCode().equals(userType)) {
            balanceVO = BalanceConvert.convertStaffDO(staffService.select(id));
        } else {
            balanceVO = BalanceConvert.convertBelongDO(belongService.getById(id));
        }
        return balanceVO;
    }

    public BalanceAmountDTO getByAccountId(Long accountId) {
        BalanceAmountDTO account;
        if (SystemContext.isStaff()) {
            account = staffService.getAccount(accountId);
            account.setAccountType(UserType.STAFF.getCode());
        } else {
            account = belongService.getAccount(accountId);
        }
        return account;
    }

    public List<BalanceVO> staffPageList(BalancePageDTO dto) {
        List<StaffDO> staffDOS = staffService.staffPage(dto);
        return staffDOS.stream().map(BalanceConvert::convertStaffDO).collect(Collectors.toList());
    }

    public List<BalanceVO> balanceList() {
        List<BalanceVO> all = Lists.newArrayList();
        List<BelongDO> belongList = belongService.scopeList();
        all.addAll(belongList.stream().map(BalanceConvert::convertBelongDO).collect(Collectors.toList()));
        List<StaffDO> staffDOS = staffService.scopeList();
        all.addAll(staffDOS.stream().map(BalanceConvert::convertStaffDO).collect(Collectors.toList()));
        return all;
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean modifyBalance(BalanceEventDTO event, BalanceEventEnum type) {
        boolean result;
        BalanceAmountDTO amt = type.execute(event);
        BalanceAmountDTO beforeData;
        BalanceAmountDTO afterData;
        if (UserType.STAFF.getCode().equals(event.getUserType())) {
            beforeData = staffService.getAccount(event.getAccountId());
            result = staffService.updateAccount(amt);
            afterData = staffService.getAccount(event.getAccountId());
        } else {
            beforeData = belongService.getAccount(event.getAccountId());
            result = belongService.updateAccount(amt);
            afterData = belongService.getAccount(event.getAccountId());
        }
        log.info("BalanceBusiness modifyBalance event:{},type:{},before:{},after,{},amtModifyData:{}", event, type.name(), beforeData, afterData, amt);
        return result;
    }

    public void recharge(Long belongId, BigDecimal rechargeAmount) {
        belongService.recharge(belongId, rechargeAmount);
    }
}
