package com.yunji.order.consumer;

import com.yunji.coupon.bo.UseCouponBO;
import com.yunji.coupon.provide.CouponProvide;
import com.yunji.storage.domain.StockDO;
import com.yunji.storage.dto.StorageOperateDTO;
import com.yunji.storage.provide.StockProvide;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2024/10/26 16:54
 * @description : TODO
 **/
@Component
public class OrderConsumer {
    @Resource
    private CouponProvide couponProvide;

    @Resource
    private StockProvide stockProvide;

    public boolean userCoupon(UseCouponBO bo) {
        return couponProvide.useCoupon(bo);
    }

    public boolean backCoupon(Long orderId) {
        return couponProvide.backCoupon(orderId);
    }

    public void handleStock(List<StockDO> stock) {
        stockProvide.handleStock(stock);
    }

    public void operateStorage(StorageOperateDTO operateDTO) {
        stockProvide.operateStorage(operateDTO);
    }
}
