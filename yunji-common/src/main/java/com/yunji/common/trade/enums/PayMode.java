package com.yunji.common.trade.enums;

import com.yunji.common.exception.ServiceException;
import com.yunji.common.trade.entity.dto.WechatPrePayDTO;
import com.yunji.common.trade.entity.response.AlipayTransferSelectResponse;
import com.yunji.common.trade.entity.response.WechatTransferSelectResponse;
import com.yunji.common.trade.factory.ApiInterfaceFactory;
import com.yunji.common.utils.bean.BeanUtils;
import lombok.Getter;

import java.util.Objects;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.order.emuns
 * @Title: PayMode
 * @Description: 支付方式
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-04-10 20:03:06      V1.0        HuaAo       新建类
 */

@Getter
public enum PayMode {
    NOT_EXISTS(-1, "无", "", Class.class, Class.class),
    PURSE(0, "余额支付", "", Class.class, Class.class),
    WECHAT(1, "微信支付", ApiInterfaceFactory.WECHAT, WechatPrePayDTO.class, WechatTransferSelectResponse.class),
    ALIPAY(2, "阿里支付", ApiInterfaceFactory.ALIPAY, Class.class, AlipayTransferSelectResponse.class);
    private final Integer code;
    private final String text;
    private final String service;
    private final Class<?> prepayClass;
    private final Class<?> responseClass;

    PayMode(Integer code, String text, String service, Class<?> typeClass, Class<?> responseClass) {
        this.code = code;
        this.text = text;
        this.service = service;
        this.prepayClass = typeClass;
        this.responseClass = responseClass;
    }

    public static PayMode get(Integer code) {
        if (BeanUtils.isNull(code)) {
            return null;
        }
        PayMode[] enums = PayMode.values();
        for (PayMode e : enums) {
            if (Objects.equals(e.code, code)) {
                return e;
            }
        }
        throw new ServiceException("");
    }

    public static String getService(Integer code) {
        return Objects.requireNonNull(get(code)).getService();
    }

    public static String getText(Integer code) {
        return Objects.requireNonNull(get(code)).getText();
    }

    public static <T> Class<T> getPrepayClass(Integer code) {
        return (Class<T>) Objects.requireNonNull(get(code).getPrepayClass());
    }

    public static <T> Class<T> getResponseClass(Integer code) {
        return (Class<T>) Objects.requireNonNull(get(code).getResponseClass());
    }
}
