package com.yunji.order.business;

import com.yunji.common.trade.entity.dto.ApiResponseDTO;
import com.yunji.common.trade.entity.request.ApiCallbackRequest;
import com.yunji.common.trade.enums.PayMode;
import com.yunji.common.trade.factory.ApiInterfaceFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@Component
@Slf4j
public class ApiCallbackBusiness {

    @Resource
    private PayoutBusiness payoutBusiness;

    @Resource
    private OrderBusiness orderBusiness;

    @Resource
    private RefundBusiness refundBusiness;

    public void wechatTransferCallback(ApiCallbackRequest request) {
        ApiResponseDTO info = ApiInterfaceFactory.getPaymentsStrategy(PayMode.WECHAT.getCode()).transferCallback(request);
        if (info == null) return;
        log.info("ApiCallbackBusiness wechatTransferCallback info:{}", info);
        payoutBusiness.callback(info);
    }

    public void alipayTransferCallback(ApiCallbackRequest request) {
        ApiResponseDTO res = ApiInterfaceFactory.getPaymentsStrategy(PayMode.ALIPAY.getCode()).transferCallback(request);
        if (res == null) return;
        log.info("ApiCallbackBusiness alipayTransferCallback info:{}", res);
        payoutBusiness.callback(res);
    }

    public void wechatPayCallback(HttpServletRequest request) {
        orderBusiness.paidCallback(request);
    }

    public void wechatRefundCallback(HttpServletRequest request) {
        refundBusiness.refundCallback(request);
    }
}
