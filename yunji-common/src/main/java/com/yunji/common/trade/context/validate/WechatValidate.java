package com.yunji.common.trade.context.validate;

import com.wechat.pay.contrib.apache.httpclient.util.AesUtil;
import com.yunji.common.exception.ServiceException;
import com.yunji.common.trade.config.WechatPayConfig;
import com.yunji.common.trade.context.constant.PayCode;
import com.yunji.common.trade.entity.dto.WechatCallbackDTO;
import com.yunji.common.trade.entity.dto.WechatCallbackInfo;
import com.yunji.common.utils.JsonUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;

@Slf4j
public class WechatValidate {

    private static final String TIMESTAMP = "Wechatpay-Timestamp";
    private static final String SERIAL = "Wechatpay-Serial";
    private static final String SIGNATURE = "Wechatpay-Signature";
    private static final String NONCE = "Wechatpay-Nonce";

    public static String checkSignAndGetBody(HttpServletRequest request, WechatPayConfig config) {
        String requestBody = "";
        try {
            String timestamp = request.getHeader(TIMESTAMP);
            String serial = request.getHeader(SERIAL);
            String signature = request.getHeader(SIGNATURE);
            String nonce = request.getHeader(NONCE);
            requestBody = IOUtils.toString(request.getInputStream(), StandardCharsets.UTF_8);
            String message = timestamp + "\n" + nonce + "\n" + requestBody + "\n";
            boolean verify = config.getVerifier().verify(serial, message.getBytes(StandardCharsets.UTF_8), signature);
            ServiceException.throwException(!verify, "验签失败");
            WechatCallbackDTO dto = JsonUtil.readValue(request.getInputStream(), WechatCallbackDTO.class);
            log.info("WechatValidate checkSign dto {},eventType{}", JsonUtil.toJsonString(dto), dto.getEventType());
            WechatCallbackInfo info = dto.getInfo();
            AesUtil util = new AesUtil(PayCode.API_V3KEY.getBytes(StandardCharsets.UTF_8));
            requestBody = util.decryptToString(info.getAssociatedData().getBytes(StandardCharsets.UTF_8)
                    , info.getNonce().getBytes(StandardCharsets.UTF_8)
                    , info.getCiphertext());
        } catch (IOException | GeneralSecurityException e) {
            throw new ServiceException("解析微信回调失败");
        }
        return requestBody;
    }

}
