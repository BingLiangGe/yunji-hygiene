package com.yunji.cabinet.consumer;

import com.yunji.order.provide.OrderProvide;
import com.yunji.product.bo.ProductOrderBO;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;

/**
 * @Project: yunji-hygiene
 * @Package: com.yunji.cabinet.consumer
 * @Title: CabinetConsumer
 * <p>
 * History:
 * Date                     Version     Author          Summary
 * ============================================================
 * 2024-10-25 14:29:46      V1.0        HuaAo       新建类
 */
@Component
public class CabinetConsumer {

    @Resource
    private OrderProvide orderProvide;

    public Integer countProductOrderSale(ProductOrderBO bo) {
        return orderProvide.countProductOrderSale(bo);
    }
}