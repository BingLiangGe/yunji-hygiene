package com.yunji.common.trade.config;

import com.alipay.api.AlipayConfig;
import com.yunji.common.trade.context.constant.PayCode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


@Component
public class AlibabaPayConfig {

    @Value("${alipay.apply.appid:xxx}")
    private String appid;

    @Value("${yunji.profile:xxx}")
    private String profile;
    @Value("${alipay.apply.privateKey:xxx}")
    private String privateKey;
    @Value("${alipay.callback.payable:xxx}")
    public String noticeURLPayable;
    @Value("${alipay.callback.refund:xxx}")
    public String noticeURLRefund;
    @Value("${alipay.callback.transfer:xxx}")
    public String noticeURLTransfer;

    private static final String KEY_CRT = "/alipay/appCertPublicKey.crt";
    private static final String CERT_CRT = "/alipay/alipayRootCert.crt";
    private final String RSA2_CRT = "/alipay/alipayCertPublicKey_RSA2.crt";

    public AlipayConfig initConfig() {
        // 安全创建实例
        AlipayConfig alipay = new AlipayConfig();
        // 应用ID
        alipay.setAppId(appid);
        // 应用公钥证书
        String appPublicKey = profile + KEY_CRT;
        // 支付根证书
        String alipayRootKey = profile + CERT_CRT;
        // 支付公钥证书
        String alipayPublicKey = profile + RSA2_CRT;
        alipay.setAppCertPath(appPublicKey);
        alipay.setRootCertPath(alipayRootKey);
        alipay.setAlipayPublicCertPath(alipayPublicKey);
        // 转账固定参数
        alipay.setPrivateKey(privateKey);
        alipay.setServerUrl(PayCode.ALIPAY_GATEWAY);
        alipay.setCharset(PayCode.ENCODING_UTF8);
        alipay.setSignType(PayCode.ALIPAY_SIGN_RSA);
        alipay.setFormat(PayCode.ALIPAY_DATA_JSON);
        return alipay;
    }

    public String getAppPublicRSACert() {
        return profile + RSA2_CRT;
    }
}
