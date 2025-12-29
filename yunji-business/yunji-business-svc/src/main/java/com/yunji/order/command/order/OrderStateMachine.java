package com.yunji.order.command.order;

import com.yunji.common.exception.ServiceException;
import com.yunji.common.utils.Pair;
import com.yunji.order.command.order.impl.OrderCancelCommand;
import com.yunji.order.command.order.impl.OrderCreateCommand;
import com.yunji.order.command.order.impl.OrderPaidCommand;
import com.yunji.order.dto.cmd.OrderCommandDTO;
import com.yunji.order.emuns.OrderStatusEnum;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;
import java.text.MessageFormat;
import java.util.HashMap;
import java.util.Map;

/**
 * @author : peter-zhu
 * @date : 2025/3/7 17:42
 * @description : 订单状态机（将“状态流转”映射到对应的命令执行器）
 **/
@Component
public class OrderStateMachine {

    /**
     * 状态机规则表：
     * key  = (旧状态, 新状态)
     * value= 对应该状态流转的命令处理器（IOrderCommand）
     *
     * static：便于在 statusChange 静态方法中直接使用
     */
    private static final Map<Pair<OrderStatusEnum, OrderStatusEnum>, IOrderCommand> MACHINE_COMMAND = new HashMap<>();

    /**
     * 订单创建命令（例如：创建订单后状态仍是 WAIT_PAYING）
     */
    @Resource
    private OrderCreateCommand orderCreateCommand;

    /**
     * 支付发起命令（预下单/调起支付等）
     * 目前未启用，所以注释掉
     */
//    @Resource
//    private OrderPayCommand orderPayCommand;

    /**
     * 订单支付成功命令（回调后把订单置为 PAY_SUCCESS 等）
     */
    @Resource
    private OrderPaidCommand orderPaidCommand;

    /**
     * 订单取消命令
     */
    @Resource
    private OrderCancelCommand orderCancelCommand;

    /**
     * 初始化状态机规则：
     * Spring 容器创建 Bean 后会调用该方法，把允许的状态流转注册到规则表中
     */
    @PostConstruct
    public void init() {
        // 订单创建：WAIT_PAYING -> WAIT_PAYING（创建后仍处于待支付）
        MACHINE_COMMAND.put(new Pair<>(OrderStatusEnum.WAIT_PAYING, OrderStatusEnum.WAIT_PAYING), orderCreateCommand);

        // 订单取消：WAIT_PAYING -> ORDER_CANCEL
        MACHINE_COMMAND.put(new Pair<>(OrderStatusEnum.WAIT_PAYING, OrderStatusEnum.ORDER_CANCEL), orderCancelCommand);

        // 发起支付：WAIT_PAYING -> PAID（示例，未启用）
        // MACHINE_COMMAND.put(new Pair<>(OrderStatusEnum.WAIT_PAYING, OrderStatusEnum.PAID), orderPayCommand);

        // 支付成功：WAIT_PAYING -> PAY_SUCCESS
        MACHINE_COMMAND.put(new Pair<>(OrderStatusEnum.WAIT_PAYING, OrderStatusEnum.PAY_SUCCESS), orderPaidCommand);

        // 异常/补偿场景：ORDER_CANCEL -> PAY_SUCCESS（例如支付回调晚到，需要容错处理）
        MACHINE_COMMAND.put(new Pair<>(OrderStatusEnum.ORDER_CANCEL, OrderStatusEnum.PAY_SUCCESS), orderPaidCommand);

        // 订单完成：PAY_SUCCESS -> ORDER_FINISH（示例，暂未实现）
        // MACHINE_COMMAND.put(new Pair<>(OrderStatusEnum.PAY_SUCCESS, OrderStatusEnum.ORDER_FINISH), null);
    }

    /**
     * 状态变更入口：
     * 根据 (oldStatus, newStatus) 找到对应的命令执行器并执行
     *
     * @param cmd 状态变更命令对象（包含旧状态、新状态以及业务上下文）
     * @return 命令执行结果（不同命令返回类型可能不同，所以使用 Object）
     */
    public static Object statusChange(OrderCommandDTO cmd) {
        // 组装状态流转 key
        Pair<OrderStatusEnum, OrderStatusEnum> p = new Pair<>(cmd.getOldStatus(), cmd.getNewStatus());

        // 从规则表中获取对应命令处理器
        IOrderCommand<OrderCommandDTO, ?> machine = MACHINE_COMMAND.get(p);

        if (machine != null) {
            // 命令存在：执行对应的业务逻辑
            return machine.execute(cmd);
        } else {
            // 命令不存在：说明该状态流转未配置/不允许，直接抛出异常拦截
            throw new ServiceException(MessageFormat.format(
                    "不支持的状态变更: {0}({1}) -> {2}({3}) ",
                    cmd.getOldStatus(), cmd.getOldStatus().getValue(),
                    cmd.getNewStatus(), cmd.getNewStatus().getValue()
            ));
        }
    }
}
