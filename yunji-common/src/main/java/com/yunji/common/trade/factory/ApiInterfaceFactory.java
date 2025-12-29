package com.yunji.common.trade.factory;

import com.yunji.common.trade.enums.PayMode;
import com.yunji.common.trade.service.IPaymentEngine;
import com.yunji.common.trade.service.ITransferEngine;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ApiInterfaceFactory {

    public static final String ALIPAY = "AlipayService";
    public static final String WECHAT = "WechatService";

    private static Map<String, IPaymentEngine> paymentsMap;
    private static Map<String, ITransferEngine> operateMap;


    @Autowired
    protected void setPaymentsEngine(Map<String, IPaymentEngine> strategyMap) {
        ApiInterfaceFactory.paymentsMap = strategyMap;
    }

    public static IPaymentEngine getPaymentsStrategy(Integer typeCode) {
        return paymentsMap.get(PayMode.getService(typeCode));
    }

    @Autowired
    protected void setOperateEngine(Map<String, ITransferEngine> strategyMap) {
        ApiInterfaceFactory.operateMap = strategyMap;
    }

    public static ITransferEngine getOperateStrategy(Integer typeCode) {
        return operateMap.get(PayMode.getService(typeCode));
    }


}
