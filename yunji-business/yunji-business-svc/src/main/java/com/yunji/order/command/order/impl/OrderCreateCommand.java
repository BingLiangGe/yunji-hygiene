package com.yunji.order.command.order.impl;

import com.yunji.common.enums.business.StorageStatus;
import com.yunji.common.enums.business.StorageType;
import com.yunji.common.event.SpringEventBus;
import com.yunji.common.event.entity.EventData;
import com.yunji.order.command.order.AbsOrderCommand;
import com.yunji.order.domain.OrderDO;
import com.yunji.order.domain.OrderDetailDO;
import com.yunji.order.dto.cmd.OrderCreateCommandDTO;
import com.yunji.order.event.OrderCouponEvent;
import com.yunji.storage.dto.StockDTO;
import com.yunji.storage.event.StockCreateEvent;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;
/**
 * 订单创建命令（状态机里：WAIT_PAYING -> WAIT_PAYING 的处理器）
 *
 * 主要职责：
 * 1）落库：创建订单主表 + 明细表
 * 2）发布事件：优惠券事件、库存出库记录事件（异步）
 * 3）延迟取消：把订单ID放入延迟队列，到期自动取消未支付订单
 */
@Log4j2
@Component
public class OrderCreateCommand extends AbsOrderCommand<OrderCreateCommandDTO, Long> {

    /**
     * 执行“创建订单”命令
     * - 事务：保证主表、明细表等关键数据写入一致性
     * - 事件：通过事件总线解耦（优惠券、库存等不阻塞主流程）
     *
     * @param cmd 创建订单所需的上下文数据（订单DO、明细、优惠券等）
     * @return 创建成功的订单ID
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Long execute(OrderCreateCommandDTO cmd) {

        // 1）取出订单主表对象
        OrderDO order = cmd.getOrderDO();

        // 2）创建订单主表记录（通常会生成 orderId / orderCode 等）
        orderService.createOrder(order);

        // 3）取出订单明细列表
        List<OrderDetailDO> detailList = cmd.getDetailList();

        // 4）给每一条明细补齐关联字段（与主单绑定：orderId/orderCode/belongId）
        //    这样写入明细表时，明细记录和主单能够正确关联
        for (OrderDetailDO detail : detailList) {
            detail.setOrderId(order.getOrderId());
            detail.setOrderCode(order.getOrderCode());
            detail.setBelongId(order.getBelongId());
        }

        // 5）批量写入订单明细表
        orderService.createOrderDetails(detailList);

        // 6）发布“优惠券处理事件”
        //    说明：一般用于占用/核销/冻结优惠券，事件化解耦业务（不在此处写死优惠券逻辑）
        SpringEventBus.getInstance().publish(
                new EventData<>(new OrderCouponEvent(cmd.getCouponId(), order))
        );

        // 7）把订单明细转换成库存扣减所需的 StockDTO 列表（出库：OUT_STORAGE）
        //    - belongId：所属方/商户/代理等归属
        //    - productId：商品ID
        //    - productNums：购买数量（转 BigDecimal）
        //    - storageType：出库类型
        List<StockDTO> collect = detailList.stream()
                .map(a -> new StockDTO(
                        order.getBelongId(),
                        a.getProductId(),
                        new BigDecimal(a.getProductNums()),
                        StorageType.OUT_STORAGE.getCode()
                ))
                .collect(Collectors.toList());

        // 8）发布“生成库存记录事件”（异步）
        //    说明：这里是“记录/扣减库存”相关链路的入口，通过异步事件避免阻塞下单主流程
        SpringEventBus.getInstance().publishAsync(
                new EventData<>(
                        new StockCreateEvent(
                                order.getOrderId(),
                                order.getOrderCode(),
                                StorageStatus.WAIT_STORAGE.getCode(), // 待出库/待处理状态
                                StorageType.OUT_STORAGE.getCode(),     // 出库
                                order.getBelongId(),
                                collect                               // 需要出库的商品明细
                        )
                )
        );

        // 9）订单自动取消：把订单ID放入 Redisson 延迟队列
        //    到期后若仍未支付，由消费端执行取消逻辑（防止订单长期占用资源）
        redissonQueue.setCancelQueue(order.getOrderId());

        // 10）返回订单ID（上层可用于后续支付/查询等）
        return cmd.getOrderDO().getOrderId();
    }
}
