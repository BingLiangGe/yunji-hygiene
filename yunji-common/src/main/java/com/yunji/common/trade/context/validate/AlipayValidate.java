package com.yunji.common.trade.context.validate;

import com.alibaba.fastjson.JSON;
import com.alipay.api.AlipayApiException;
import com.alipay.api.internal.util.AlipaySignature;
import com.yunji.common.exception.ServiceException;
import com.yunji.common.trade.config.AlibabaPayConfig;
import com.yunji.common.trade.entity.dto.AlipayTransferCallbackDTO;
import com.yunji.common.utils.JsonUtil;
import lombok.extern.slf4j.Slf4j;

import javax.servlet.http.HttpServletRequest;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@Slf4j
public class AlipayValidate {

    private static final String CONTENT = "biz_content";

    public static String checkSignAndGetBody(HttpServletRequest request, AlibabaPayConfig config) {
        Map<String, String> result = getParams(request);
        String appPublicCert = config.getAppPublicRSACert();
        log.debug("【支付宝验签】:证书路径:{},解析数据:{}", appPublicCert, result);
        boolean signVerified = false;
        try {
            signVerified = AlipaySignature.rsaCertCheckV1(result, appPublicCert, "utf-8", "RSA2");
            log.error("支付宝回调参数:{}", JsonUtil.toJsonString(result));
            ServiceException.throwException(!signVerified, "验签失败!");
            AlipayTransferCallbackDTO dto = JSON.parseObject(request.getInputStream(), AlipayTransferCallbackDTO.class);
            log.debug("fastJson转换:{}", dto);
        } catch (AlipayApiException | IOException e) {
            throw new ServiceException(e.getMessage());
        }
        return result.get(CONTENT);
    }

    /**
     * @return Map<String, String>
     * @Title getParams
     * @Desc 获取参数信息
     * @Date 2024-04-24 16:30:55.479
     */
    private static Map<String, String> getParams(HttpServletRequest request) {
        Map<String, String> result = new HashMap<>();
        Map<String, String[]> params = request.getParameterMap();
        for (Map.Entry<String, String[]> entry : params.entrySet()) {
            String name = entry.getKey();
            String[] values = entry.getValue();
            String valueStr = "";
            for (int i = 0; i < values.length; i++) {
                valueStr = (i == values.length - 1) ? valueStr + values[i] : valueStr + values[i] + ",";
            }
            result.put(name, valueStr);
        }
        return result;
    }
}
