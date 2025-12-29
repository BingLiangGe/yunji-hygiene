package com.yunji.order.task;

import com.yunji.common.trade.entity.dto.ApiResponseDTO;
import com.yunji.common.trade.entity.response.ApiTransferResponse;
import com.yunji.common.trade.factory.ApiInterfaceFactory;
import com.yunji.common.utils.JsonUtil;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.order.business.PayoutBusiness;
import com.yunji.order.domain.PayoutDO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Component("tradeTask")
public class TradeTask {
    private static final Logger logs = LoggerFactory.getLogger(TradeTask.class);

    @Resource
    private PayoutBusiness payoutBusiness;

//    @Resource
//    private RefundBusiness refundBusiness;
//
//    @Resource
//    private BalanceBusiness balanceBusiness;

//    public void refund() {
//        List<RefundDO> list = refundBusiness.searchAuditRefund(new GetAuditApplyBO(AuditStatus.REJECT.getCode(),
//                TimeUtils.toDate(LocalDate.now().minusDays(1L))));
//        if (BeanUtils.isNull(list)) {
//            return;
//        }
//        for (RefundDO refund : list) {
//            logs.info("【订单退款】退款信息:{}", refund);
//            Long refundId = refund.getRefundId();
//            try {
//                wechatPayable.searchRefund(refund.getRefundCode());
//                refundBusiness.refundCallback(refund);
//                logs.info("【订单退款】退款{}处理成功", refundId);
//            } catch (Exception e) {
//                logs.error("【订单退款】退款{}处理失败", refundId, e);
//            }
//        }
//    }

    public void payout() {
        List<PayoutDO> list = payoutBusiness.getDepositList(LocalDateTime.now().minusHours(1));
        if (BeanUtils.isNull(list)) {
            return;
        }
        for (PayoutDO payout : list) {
            Long payoutId = payout.getPayoutId();
            ApiTransferResponse rs = null;
            try {
                rs = ApiInterfaceFactory.getOperateStrategy(payout.getChannel()).transferInfo(payout.getPayoutCode());
                if (rs.isCancelAction()) {
                    boolean cancelSuccess = ApiInterfaceFactory.getOperateStrategy(payout.getChannel()).cancelTransfer(payout.getPayoutCode());
                    if (!cancelSuccess) return;
                }
                if (rs.isProcessing() && !rs.isCancelAction()) {
                    continue;
                }
                payoutBusiness.callback(ApiResponseDTO.builder()
                        .success(rs.isSuccess())
                        .apiCode(rs.getTransferNo())
                        .tradeNo(rs.getOutTradeNo())
                        .apiTime(rs.getTransferTime())
                        .failReason(rs.getFailReason())
                        .build());
                logs.info("【用户转账】提现ID{},回调信息:{}", payoutId, rs);
            } catch (Exception e) {
                logs.error("【提现转账回调】  处理失败{} 回调信息:{}", JsonUtil.toJsonString(payout), JsonUtil.toJsonString(rs), e);
            }
        }
    }
}