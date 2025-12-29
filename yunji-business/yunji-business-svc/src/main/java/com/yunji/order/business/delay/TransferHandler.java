package com.yunji.order.business.delay;

import com.yunji.base.business.BalanceBusiness;
import com.yunji.common.enums.business.BalanceEventEnum;
import com.yunji.common.enums.business.BalanceEventTypeEnum;
import com.yunji.common.event.entity.BalanceEventDTO;
import com.yunji.common.trade.entity.response.ApiTransferResponse;
import com.yunji.common.trade.enums.WechatApiTransferStatus;
import com.yunji.common.trade.factory.ApiInterfaceFactory;
import com.yunji.order.business.PayoutBusiness;
import com.yunji.order.domain.PayoutDO;
import com.yunji.order.emuns.PayoutStatusEnum;
import com.yunji.system.context.SystemUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class TransferHandler implements BusinessHandler {

    @Resource
    private PayoutBusiness payoutBusiness;
    @Resource
    private BalanceBusiness balanceBusiness;

    public static void main(String[] args) {
        PayoutDO payoutDO = new PayoutDO();
        payoutDO.setApplyStatus(2);
        System.out.println(!payoutDO.getApplyStatus().equals(PayoutStatusEnum.DEPOSIT.getCode()));
    }


    @Override
    public void process(Long payoutId) {
        PayoutDO payoutDO = payoutBusiness.selectPayout(payoutId);
        String payoutCode = payoutDO.getPayoutCode();
        // 只有待转账的才去发起微信撤销
        if (!payoutDO.getApplyStatus().equals(PayoutStatusEnum.DEPOSIT.getCode()))
            return;
        ApiTransferResponse transfer = ApiInterfaceFactory.getOperateStrategy(payoutDO.getChannel()).transferInfo(payoutCode);
        log.info("撤销提现单号:{},提现状态:{}", payoutCode, transfer);
        if (transfer.isCancelAction()) {
            boolean cancelSuccess = ApiInterfaceFactory.getOperateStrategy(payoutDO.getChannel()).cancelTransfer(payoutCode);
            if (cancelSuccess) {
                log.info("微信撤销成功，系统提现单号:{}", payoutCode);
                PayoutDO update = new PayoutDO();
                update.setPayoutId(payoutId);
                update.setApplyStatus(PayoutStatusEnum.FAILURE.getCode());
                update.setAuditRemark(WechatApiTransferStatus.WAIT_USER_CONFIRM.getName());
                payoutBusiness.updatePayout(update);
                // 撤销返回用户账户
                balanceBusiness.modifyBalance(new BalanceEventDTO(payoutDO.getUserType(), payoutDO.getAccountId(), payoutDO.getAmount(),
                        payoutCode, BalanceEventTypeEnum.CANCEL_TRANSFER.name()), BalanceEventEnum.R_ADD_F_DEDUCT);
                SystemUtil.getDecrementKey((payoutDO.getPayoutAccount()), 1, TimeUnit.DAYS);
                log.info("平台撤销成功:{}", payoutCode);
            }
        }

    }

}
