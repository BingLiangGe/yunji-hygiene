package com.yunji.order.command.order.impl;

import com.yunji.order.command.order.AbsOrderCommand;
import com.yunji.order.domain.OrderDO;
import com.yunji.order.dto.cmd.OrderCancelCommandDTO;
import com.yunji.order.emuns.OrderStatusEnum;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Date;


/**
 * 订单取消命令（状态机里：WAIT_PAYING -> ORDER_CANCEL 的处理器）
 *
 * 主要职责：
 * 1）把订单状态更新为“已取消”
 * 2）记录关闭时间、关闭原因/类型
 * 3）如果该订单使用了优惠券，则触发优惠券退回逻辑
 */
@Component
public class OrderCancelCommand extends AbsOrderCommand<OrderCancelCommandDTO, Boolean> {

    /**
     * 执行订单取消
     *
     * @param cmd 取消订单命令上下文（包含订单对象、关闭类型等）
     * @return true=取消成功；false=取消失败
     */
    @Override
    public Boolean execute(OrderCancelCommandDTO cmd) {

        // 1）原订单信息（用于判断是否需要退回优惠券等）
        OrderDO orderDO = cmd.getOrderDO();

        // 2）构建更新对象：只更新取消相关字段，避免覆盖其它字段
        OrderDO update = new OrderDO();
        update.setOrderId(orderDO.getOrderId());                         // 指定要更新的订单ID
        update.setClosedTime(new Date());                                // 记录关闭时间（取消时间）
        update.setClosedType(cmd.getCloseTypeEnum().getCode());          // 记录关闭类型/原因（枚举转换为 code）
        update.setOrderStatus(OrderStatusEnum.ORDER_CANCEL.getCode());   // 订单状态改为：已取消

        // 3）执行更新
        boolean b = orderService.updateOrder(update);

        // 4）如果更新成功且订单使用了优惠券（couponAmount > 0），则触发退回优惠券
        //    说明：退券通常走异步/消费逻辑，这里只负责触发
        if (b && orderDO.getCouponAmount().compareTo(BigDecimal.ZERO) > 0) {
            orderConsumer.backCoupon(orderDO.getOrderId());
        }

        // 5）返回结果
        return b;
    }
}
