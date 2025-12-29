package com.yunji.order.command.order.impl;

import com.google.common.collect.Lists;
import com.yunji.base.event.GuavaEventBus;
import com.yunji.cabinet.device.DeviceCommandEngine;
import com.yunji.cabinet.device.DeviceCommandEnum;
import com.yunji.cabinet.device.DeviceEventEnum;
import com.yunji.cabinet.domain.ContainerDO;
import com.yunji.cabinet.dto.ContainerCellDTO;
import com.yunji.cabinet.dto.device.DeviceCommandDTO;
import com.yunji.cabinet.dto.device.DeviceEventDTO;
import com.yunji.cabinet.dto.device.DeviceShoppingDTO;
import com.yunji.cabinet.event.ContainerCellUpdateEvent;
import com.yunji.common.enums.business.StorageStatus;
import com.yunji.common.event.EventConstant;
import com.yunji.common.event.RedissonEventBus;
import com.yunji.common.event.SpringEventBus;
import com.yunji.common.event.entity.EventData;
import com.yunji.common.event.entity.RedissonEvent;
import com.yunji.common.event.notice.SellProductNoticeEvent;
import com.yunji.common.trade.entity.dto.ApiResponseDTO;
import com.yunji.common.utils.ConvertDataUtil;
import com.yunji.common.utils.JsonUtil;
import com.yunji.order.command.order.AbsOrderCommand;
import com.yunji.order.context.convert.OrderConvert;
import com.yunji.order.context.engine.OrderCellCalculate;
import com.yunji.order.domain.OrderDO;
import com.yunji.order.domain.OrderDetailDO;
import com.yunji.order.domain.OrderOrdinalDO;
import com.yunji.order.dto.cmd.OrderPaidCommandDTO;
import com.yunji.order.emuns.AckStatus;
import com.yunji.order.emuns.OrderStatusEnum;
import com.yunji.order.event.OrderScaleEvent;
import com.yunji.storage.dto.StorageProductDTO;
import com.yunji.storage.enums.StorageBusinessType;
import com.yunji.storage.event.StockStatusEvent;
import com.yunji.storage.event.StorageQuantityEvent;
import com.yunji.system.context.SystemContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 订单支付成功命令（状态机里：WAIT_PAYING/ORDER_CANCEL -> PAY_SUCCESS 的处理器）
 *
 * 主要职责：
 * 1）记录支付回调信息（payCode、payTime、订单状态）
 * 2）计算出货格口/序号并下发“开出货仓/出货”指令到设备
 * 3）发布格口库存/通知等事件（异步为主）
 * 4）触发分润、解冻、发货等延迟队列
 * 5）更新库存数量与库存记录状态（异步）
 * 6）把订单投递到大屏展示队列
 */
@Component
@Slf4j
public class OrderPaidCommand extends AbsOrderCommand<OrderPaidCommandDTO, Boolean> {

    /**
     * 执行“支付成功”命令
     * @param cmd 支付成功处理上下文（包含回调信息、订单信息等）
     * @return true=订单更新成功；false=订单更新失败
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean execute(OrderPaidCommandDTO cmd) {

        // 1）记录支付回调日志，方便排查微信回调链路问题
        log.info("【微信支付回调】支付信息:{}", cmd);

        // 2）支付回调基础信息（例如：支付渠道返回码、支付时间等）
        ApiResponseDTO callback = cmd.getCallbackDTO();

        // 3）本次支付对应的订单主单
        OrderDO order = cmd.getOrderDO();

        // ack：表示设备是否确认收到下发的出货指令（用于订单侧查看设备是否收到指令）
        boolean ack = false;

        // 设备事件对象（组装后会下发给设备执行）
        DeviceEventDTO deviceEventDTO = null;

        // 4）查询订单明细（后续需要计算出货格口、更新库存、投递大屏等）
        List<OrderDetailDO> orderDetails = orderService.getOrderDetailsByOid(order.getOrderId());

        try {
            // 5）计算本订单购买的格口/序号等出货信息（核心：把明细映射到设备可执行的“格口出货列表”）
            List<OrderOrdinalDO> purchase = OrderCellCalculate.purchase(order.getChipImei(), orderDetails);

            // 6）保存出货序号/格口记录（便于追踪：哪个格口出了多少、剩余多少等）
            orderService.saveOrderOrdinals(purchase);

            // 7）把 purchase 转换成设备侧需要的购物清单（ordinal=格口号，productNums=数量）
            List<DeviceShoppingDTO> shoppingList = purchase.stream()
                    .map(a -> new DeviceShoppingDTO(a.getOrdinal(), a.getProductNums()))
                    .collect(Collectors.toList());

            // 8）组装设备命令事件：订单事件 + OPEN_SHIPPING（开出货仓/执行出货）
            deviceEventDTO = new DeviceEventDTO(
                    order.getOrderCode(),           // 订单号（便于设备回传/日志追踪）
                    order.getOrderId(),             // 订单ID
                    null,                           // 预留字段（具体含义看你们 DTO 定义）
                    new DeviceCommandDTO(
                            DeviceEventEnum.ORDER.name(),          // 事件类型：订单类事件
                            DeviceCommandEnum.OPEN_SHIPPING.name(),// 命令：开出货/出货
                            order.getChipImei(),                   // 目标设备IMEI
                            shoppingList                           // 出货清单
                    )
            );

            // 9）附带会员ID（可能用于设备侧日志/风控/统计）
            deviceEventDTO.setMemberId(order.getMemberId());

            // 10）真正下发命令到设备（返回 ack：设备是否“收到/确认”）
            ack = DeviceCommandEngine.executeEvent(deviceEventDTO);

            // 11）发布格口库存变更事件：把购买数量作为负数扣减（更新货柜格口数量）
            SpringEventBus.getInstance().publish(
                    new EventData<>(
                            new ContainerCellUpdateEvent(
                                    Lists.newArrayList(
                                            new ContainerDO(
                                                    order.getContainerId(),
                                                    purchase.stream()
                                                            .map(a -> new ContainerCellDTO(a.getOrdinal(), -a.getProductNums()))
                                                            .collect(Collectors.toList())
                                            )
                                    )
                            )
                    )
            );

            // 12）发布“售卖商品通知事件”（异步）：用于通知/消息、运营提醒等
            GuavaEventBus.postAsync(
                    new SellProductNoticeEvent(
                            SystemContext.getUser(),                 // 当前操作人（或回调上下文用户）
                            order.getOrderId(),
                            ConvertDataUtil.list2KeyValueMap(
                                    purchase,
                                    OrderOrdinalDO::getOrdinal,       // key：格口号
                                    OrderOrdinalDO::getRemainingNums  // value：剩余数量
                            )
                    )
            );
        } catch (Exception e) {
            // 设备下发/格口计算失败不应阻断“支付成功入账”，所以这里只记录错误
            log.error("OrderPaidCommand DeviceCommandEngine executeEvent error data:{}",
                    JsonUtil.toJsonString(deviceEventDTO), e);
        }

        // 13）支付回调返回的支付流水/支付码（用于对账/追踪）
        String wechatPayCode = callback.getApiCode();

        // 14）组装订单更新对象（只更新必要字段，避免覆盖其它字段）
        OrderDO updateOrder = new OrderDO();
        updateOrder.setOrderId(order.getOrderId());
        updateOrder.setPayCode(wechatPayCode);                               // 支付流水号/支付码
        updateOrder.setPayTime(callback.getApiTime());                       // 支付时间（回调时间/支付完成时间）
        updateOrder.setAck(ack ? AckStatus.RECEIVED.getCode()                // 设备ACK状态：收到/未收到
                : AckStatus.INIT.getCode());
        updateOrder.setOrderStatus(OrderStatusEnum.PAY_SUCCESS.getCode());   // 订单状态：支付成功

        // 15）更新订单状态与支付信息（支付成功落库关键一步）
        boolean b = orderService.updateOrder(updateOrder);

        // 16）只有订单更新成功后，才触发后续业务（分润、库存状态、发货等）
        if (b) {
            // 16.1 发送分润事件：分润失败不影响订单支付成功（通常会有独立分润状态字段）
            SpringEventBus.getInstance().publish(
                    new EventData<>(new OrderScaleEvent(order, wechatPayCode, callback.getApiTime()))
            );

            // 16.2 解冻金额/分润相关的延迟队列（到期触发处理）
            redissonQueue.setScaleQueue(order.getOrderId());

            // 16.3 发货信息延迟处理队列（例如：同步物流/生成发货单/回写发货状态）
            redissonQueue.setDeliveredQueue(order.getOrderId());

            // 16.4 修改库存数量事件（异步）：对每个商品做扣减（这里用负数表示减少）
            SpringEventBus.getInstance().publishAsync(
                    new EventData<>(
                            new StorageQuantityEvent(
                                    order.getBelongId(),
                                    orderDetails.stream()
                                            .map(a -> new StorageProductDTO(
                                                    a.getProductId(),
                                                    BigDecimal.valueOf(a.getProductNums()).negate(), // 可用库存减少
                                                    BigDecimal.valueOf(a.getProductNums()).negate()  // 另一个维度减少（如占用/总量，视字段定义）
                                            ))
                                            .collect(Collectors.toList())
                            )
                    )
            );

            // 16.5 修改库存记录状态事件（异步）：把库存单据状态从 WAIT_STORAGE 改成 ALREADY_STORAGE
            SpringEventBus.getInstance().publishAsync(
                    new EventData<>(
                            new StockStatusEvent(
                                    order.getOrderId(),
                                    order.getOrderCode(),
                                    StorageBusinessType.SALES_BUSINESS.getCode(),   // 业务类型：销售出库
                                    StorageStatus.ALREADY_STORAGE.getCode()         // 状态：已出库/已完成
                            )
                    )
            );
        }

        // 17）把支付时间回写到内存中的 order 对象（后续大屏 DTO 需要）
        order.setPayTime(updateOrder.getPayTime());

        // 18）投递到大屏展示队列（异步）：用于实时展示订单/销量等可视化
        RedissonEventBus.getInstance().publishAsync(
                new RedissonEvent<>(
                        EventConstant.ORDER_VISUAL_QUEUE_KEY,
                        OrderConvert.convertQueueDTO(order, orderDetails)
                )
        );

        // 19）返回订单更新结果
        return b;
    }

}
