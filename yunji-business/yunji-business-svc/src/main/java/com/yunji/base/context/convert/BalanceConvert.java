package com.yunji.base.context.convert;

import com.yunji.base.cache.BaseCache;
import com.yunji.base.vo.BalanceVO;
import com.yunji.common.enums.common.UserType;
import com.yunji.common.model.domain.BelongDO;
import com.yunji.common.model.domain.StaffDO;

/**
 * @author : peter-zhu
 * @date : 2025/7/10 14:32
 * @description : TODO
 **/
public class BalanceConvert {
    public static BalanceVO convertBelongDO(BelongDO a) {
        BalanceVO balance = new BalanceVO();
        balance.setBelongId(a.getBelongId());
        balance.setAccountName(a.getBelongName());
        balance.setAccountType(a.getBelongType());
        balance.setAccountTypeDesc(UserType.getText(a.getBelongType()));
        balance.setCashAmount(a.getCashAmount());
        balance.setEarnAmount(a.getEarnAmount());
        balance.setFrozenAmount(a.getFrozenAmount());
        balance.setRemainAmount(a.getRemainAmount());
        balance.setRefundAmount(a.getRefundAmount());
        balance.setPhoneNumber(BaseCache.getUserName(a.getUserId()));
        balance.setScaleRatio(a.getScaleRatio());
        balance.setCustomPrice(a.getCustomPrice());
        return balance;
    }

    public static BalanceVO convertStaffDO(StaffDO staff) {
        BalanceVO balance = new BalanceVO();
        balance.setBelongId(staff.getBelongId());
        balance.setAccountName(staff.getStaffName());
        balance.setAccountType(UserType.STAFF.getCode());
        balance.setAccountTypeDesc(UserType.STAFF.getText());
        balance.setCashAmount(staff.getCashAmount());
        balance.setEarnAmount(staff.getEarnAmount());
        balance.setFrozenAmount(staff.getFrozenAmount());
        balance.setRemainAmount(staff.getRemainAmount());
        balance.setRefundAmount(staff.getRefundAmount());
        balance.setPhoneNumber(staff.getStaffId());
        balance.setScaleRatio(staff.getScaleRatio());
        balance.setCustomPrice(0);
        return balance;
    }
}
