package com.yunji.order.command.retund.impl;

import com.yunji.order.command.retund.AbsRefundCommand;
import com.yunji.order.domain.RefundDO;
import com.yunji.order.dto.cmd.RefundCommandDTO;
import org.springframework.stereotype.Component;

/**
 * @author : peter-zhu
 * @date : 2025/3/27 15:32
 * @description : TODO
 **/
@Component
public class RefundCancelCommand extends AbsRefundCommand<RefundCommandDTO, Boolean> {

    @Override
    public Boolean execute(RefundCommandDTO cmd) {
        RefundDO origin = cmd.getRefundDO();
        RefundDO refundDO = new RefundDO();
        refundDO.setRefundId(origin.getRefundId());
        refundDO.setApplyStatus(cmd.getNewStatus().getCode());
        return refundService.updateRefund(refundDO);
    }
}
