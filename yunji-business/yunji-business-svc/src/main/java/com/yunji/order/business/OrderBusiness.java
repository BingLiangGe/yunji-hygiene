package com.yunji.order.business;

import com.google.common.base.Joiner;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableTable;
import com.google.common.collect.Lists;
import com.yunji.base.business.BalanceBusiness;
import com.yunji.base.business.MemberBusiness;
import com.yunji.cabinet.cache.CabinetCache;
import com.yunji.cabinet.device.ContainerTypeEnum;
import com.yunji.cabinet.device.DeviceCommandEngine;
import com.yunji.cabinet.device.factory.DeviceStrategyFactory;
import com.yunji.cabinet.service.impl.ContainerService;
import com.yunji.common.base.BaseBusiness;
import com.yunji.common.cache.LockUtil;
import com.yunji.common.constant.HTTPStatus;
import com.yunji.common.constant.LockCacheConstant;
import com.yunji.common.enums.business.BalanceEventEnum;
import com.yunji.common.enums.business.BalanceEventTypeEnum;
import com.yunji.common.enums.business.TradeTypes;
import com.yunji.common.event.entity.BalanceEventDTO;
import com.yunji.common.exception.ServiceException;
import com.yunji.common.exception.device.DeviceException;
import com.yunji.common.model.cache.CabinetCacheDTO;
import com.yunji.common.model.cache.ProductAgentCacheDTO;
import com.yunji.common.model.cache.ProductBelongCacheDTO;
import com.yunji.common.model.cache.ProductCacheDTO;
import com.yunji.common.trade.entity.bo.PayBO;
import com.yunji.common.trade.entity.bo.ShipmentBO;
import com.yunji.common.trade.entity.dto.ApiResponseDTO;
import com.yunji.common.trade.entity.dto.WechatPrePayDTO;
import com.yunji.common.trade.entity.request.ApiCallbackRequest;
import com.yunji.common.trade.enums.PayMode;
import com.yunji.common.trade.factory.ApiInterfaceFactory;
import com.yunji.common.trade.service.IPaymentEngine;
import com.yunji.common.trade.service.WechatService;
import com.yunji.common.utils.DecimalUtils;
import com.yunji.common.utils.JsonUtil;
import com.yunji.common.utils.Pair;
import com.yunji.common.utils.bean.BeanUtils;
import com.yunji.common.utils.uuid.UUIDUtils;
import com.yunji.coupon.bo.CouponBO;
import com.yunji.coupon.bo.OrderAmtBO;
import com.yunji.coupon.business.CouponBusiness;
import com.yunji.coupon.dto.OrderAmtDTO;
import com.yunji.coupon.dto.OrderAndCouponDTO;
import com.yunji.coupon.engine.CouponConvert;
import com.yunji.coupon.engine.CouponRuleEngine;
import com.yunji.coupon.service.CouponService;
import com.yunji.coupon.vo.CouponVO;
import com.yunji.order.bo.*;
import com.yunji.order.command.order.OrderStateMachine;
import com.yunji.order.context.builder.OrderBuilder;
import com.yunji.order.context.convert.OrderConvert;
import com.yunji.order.context.convert.RefundConvert;
import com.yunji.order.context.engine.OrderCalculate;
import com.yunji.order.domain.OrderDO;
import com.yunji.order.domain.OrderDetailDO;
import com.yunji.order.domain.OrderScaleDO;
import com.yunji.order.dto.OrderCreateDTO;
import com.yunji.order.dto.OrderDetailDTO;
import com.yunji.order.dto.OrderDetailRefundDTO;
import com.yunji.order.dto.OrderPageDTO;
import com.yunji.order.dto.cmd.OrderCancelCommandDTO;
import com.yunji.order.dto.cmd.OrderCreateCommandDTO;
import com.yunji.order.dto.cmd.OrderPaidCommandDTO;
import com.yunji.order.emuns.*;
import com.yunji.order.service.OrderScaleService;
import com.yunji.order.service.OrderService;
import com.yunji.order.service.RefundService;
import com.yunji.order.service.TradeService;
import com.yunji.order.vo.OrderDetailVO;
import com.yunji.order.vo.OrderVO;
import com.yunji.product.cache.ProductCache;
import com.yunji.system.context.SystemContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author : peter-zhu
 * @date : 2025/3/29 14:00
 * @description : 订单业务处理 我要让订单变得更简单
 */
@Component
@Slf4j
public class OrderBusiness extends BaseBusiness {
    @Resource
    private OrderService orderService;
    @Resource
    private RefundService refundService;
    @Resource
    private ContainerService cabinetService;
    @Resource
    private CouponBusiness couponBusiness;
    @Resource
    private OrderScaleService orderScaleService;
    @Value("${codePrefix.order:D}")
    private String codePrefix;
    @Resource
    private CouponService couponService;
    @Resource
    private BalanceBusiness balanceBusiness;
    @Autowired
    private TradeService tradeService;
    @Autowired
    private MemberBusiness memberBusiness;

    public Long createOrder(OrderCreateDTO dto) {
        logs.info("【商品订单】购买信息：{}", dto);

        // 1.【获取货柜上下文 + 设备前置校验】
        // 1.1 通过二维码 -> IMEI -> 从缓存拿到货柜信息（柜子类型、状态、芯片IMEI、containerId等）
        CabinetCacheDTO cabinet = CabinetCache.getCabinet(cabinetService.getImeiByQrcode(dto.getQrcode()));

        // 1.2 湿纸巾柜进仓到位校验（防卡纸/进仓不到位导致无法出货）
        ServiceException.throwException(
                ContainerTypeEnum.WIPE.getTypeCode().equals(cabinet.getTypeCode()) && cabinet.getInLimitStatus() != 1,
                "进仓没有到位,检查湿纸巾是否卡纸"
        );

        // 1.3 设备维修/异常状态校验（避免在异常设备上继续下单）
        ServiceException.throwException(cabinet.getRepairStatus() == 1, "当前设备异常！请使用其他设备购买，谢谢！");

        // 1.4 可选：设备唤醒状态校验（你这里暂时放开）
        // ServiceException.throwException(cabinet.getSleepStatus() == 1, "货柜没有被唤醒");

        // 1.5 电池校验（可能涉及设备交互：电池不足/异常则阻断下单）
        DeviceCommandEngine.validateBattery(cabinet.getChipImei());

        // 构造“是否存在未支付订单”的查询条件：同用户 + 同柜子 + 待支付
        ExistsOrderBO build = ExistsOrderBO.builder()
                .memberId(SystemContext.getUserId())
                .orderStatus(OrderStatusEnum.WAIT_PAYING.getCode())
                .containerId(cabinet.getContainerId())
                .build();

        // 2.【防重复下单：检查未支付订单】
        // 2.1 判断该用户在该柜子是否已有待支付订单（避免重复创建待支付单）
        boolean existsOrder = orderService.existsOrder(build);
        if (existsOrder) {
            // 2.2 已存在待支付订单：取出该订单ID并抛出业务异常（前端可据此跳转继续支付）
            Long orderId = orderService.getOrderId(build);
            throw new ServiceException(HTTPStatus.BUSINESS, orderId.toString());
        }

        // 3.【读取下单明细（商品id/数量等）】
        // 3.1 明细是后续计算金额、生成订单明细DO、校验库存/价格的核心数据
        List<OrderDetailDTO> orderDetailDTOs = dto.getOrderDetails();

        // 4.【计算订单金额 + 明细金额（含优惠券逻辑）】
        // 4.1 核算：订单总金额、折扣金额、实付金额，以及每个明细的金额
        OrderAmtBO orderAndDetailAmt = getOrderAndDetailAmt(cabinet, orderDetailDTOs, dto.getCouponId());

        // 构建订单主表（填充用户信息、柜子信息、订单金额）
        OrderDO order = OrderBuilder.builder()
                .buildMember()
                .buildContainer(cabinet)
                .buildAmt(orderAndDetailAmt.getOrderAmt())
                .build();

        // 将核算后的明细金额结构转换为可落库的订单明细DO
        List<OrderDetailDO> orderDetailList = OrderConvert.convert2DetailDO(orderAndDetailAmt.getOrderDetailsAmt());

        // 明细一致性校验：DTO明细条数必须与转换后的DO条数一致，否则订单数据将不一致
        if (orderDetailList.size() != orderDetailDTOs.size()) {
            logs.error("OrderBusiness createOrder error,length not equals orderDetailDTOs.size,dto{},domain:{}",
                    JsonUtil.toJsonString(orderDetailDTOs), JsonUtil.toJsonString(orderDetailList));
            throw new ServiceException("订单明细长度不一致，请联系管理员查看日志");
        }

        // 设置支付方式：微信
        order.setPayMode(PayMode.WECHAT.getCode());
        // 生成订单号（业务订单号）
        order.setOrderCode(UUIDUtils.orderCode(codePrefix));
        // 设置订单状态：待支付
        order.setOrderStatus(OrderStatusEnum.WAIT_PAYING.getCode());

        logs.info("【商品订单】汇总商品数量前 orderDetailsNull={}, orderDetailsSize={}, orderDetails={}",
                dto.getOrderDetails() == null,
                dto.getOrderDetails() == null ? null : dto.getOrderDetails().size(),
                JsonUtil.toJsonString(dto.getOrderDetails()));

        // 汇总商品总数：所有明细 productNum 求和（为空则抛异常兜底）
        order.setProductNums(dto.getOrderDetails().stream()
                .map(OrderDetailDTO::getProductNum)
                .reduce(Integer::sum)
                .orElseThrow(() -> new ServiceException("商品不足！请选择其他设备购买，谢谢！")));

        // 保存商品明细到订单对象（用于状态机/落库扩展/回显等）
        order.setProductDetails(dto.getOrderDetails());

        logs.info("【商品订单】订单信息：{}", order);

        // 状态机：创建订单并进入待支付（通常会落库主表+明细表+状态流转记录）
        OrderStateMachine.statusChange(
                new OrderCreateCommandDTO(order, orderDetailList, OrderStatusEnum.WAIT_PAYING, dto.getCouponId())
        );

        // 返回订单ID（一般由状态机落库后生成）
        return order.getOrderId();
    }


    public WechatPrePayDTO pay(Long orderId, String openId) {

        // 0.【基础数据准备】先把订单主表查出来（后面很多校验都依赖 order）
        OrderDO order = orderService.getOrderById(orderId);
        // 0.1 订单不存在直接阻断（避免后续 NPE / 业务非法）
        ServiceException.throwException(order == null, "订单不存在");

        // 0.2 查询订单明细（后面设备校验/商品描述/风控校验/支付描述都要用）
        List<OrderDetailDO> orderDetails = orderService.getOrderDetailsByOid(orderId);

        // 1.【并发控制】针对同一个 orderId 加分布式锁，防止重复支付/重复调起
        // 参数含义（根据你们 LockUtil 语义推断）：
        // - LockCacheConstant.ORDER_LOCK + orderId：锁Key（同订单唯一）
        // - 20：尝试获取锁的等待时间（秒）
        // - 60：锁的自动过期时间（秒）避免死锁
        boolean lock = LockUtil.tryLock(LockCacheConstant.ORDER_LOCK + orderId, 20, 60);

        try {
            // 2.【拿到锁才继续】没拿到锁说明同订单正在支付中/并发请求
            if (lock) {

                // 3.【设备状态校验】支付前必须保证设备可用，否则用户付钱设备出不了货
                // 3.1 校验设备在线（离线直接不能支付）
                DeviceCommandEngine.validateOnline(order.getChipImei());

                // 3.2 校验设备是否休眠（休眠可能无法立即执行出货/电机动作）
                DeviceCommandEngine.validateSleep(order.getChipImei());

                // 3.3 电压校验（电压不足可能导致出货失败）
                DeviceCommandEngine.isVolt(order.getChipImei());

                // 4.【根据柜子类型选择策略】不同柜子类型支付校验规则可能不同
                // 4.1 通过 chipImei -> CabinetCache.getTypeCode(...) 获取柜子类型
                // 4.2 DeviceStrategyFactory.getStrategy(...) 获取对应的设备策略实现
                DeviceCommandEngine strategy = DeviceStrategyFactory.getStrategy(
                        CabinetCache.getTypeCode(order.getChipImei())
                );

                // 4.3 支付前设备侧/业务侧校验（例如：货道、库存、门状态、卡纸状态、出货仓状态等）
                // 这里会结合订单明细校验具体商品是否可出货
                strategy.orderPayValidate(order.getChipImei(), orderDetails);

                // 5.【拿到支付金额】订单的实际应付金额（这里是 BigDecimal）
                BigDecimal tradeAmount = order.getActualAmount();

                // 6.【日志】打印支付关键字段（openId、金额、订单ID）
                // 注意：tradeAmount 是否“分”取决于你们 actualAmount 的单位；
                // 你这里日志写了“分”，但 BigDecimal 常见是“元”，建议统一确认一下单位
                logs.info("【微信购买】用户微信OpenId:{}，交易金额{}分,订单号：{}",
                        openId, tradeAmount, order.getOrderId());

                // 7.【拼接商品名称】用于微信支付的商品描述（subject/body）
                List<String> productNames = orderDetails.stream()
                        .map(OrderDetailDO::getProductName)
                        .collect(Collectors.toList());

                // 8.【更新用户下单次数】（可能用于风控/等级/统计）
                // 注意：这一步放在 prePay 前，如果 prePay 失败会导致“次数已加但未支付成功”
                // 是否合理取决于你们业务定义（建议：支付成功回调再计数更稳）
                memberBusiness.updateOrderTimes();

                // 9.【构建支付请求对象】PayBO：订单号、商品描述、金额、openId
                PayBO wechat = new PayBO(
                        order.getOrderCode(),
                        Joiner.on(',').join(productNames),
                        tradeAmount,
                        openId
                );

                // 10.【预支付下单】调用支付策略生成微信预支付参数（给前端拉起支付用）
                WechatPrePayDTO wechatPrePayDTO = ApiInterfaceFactory
                        .getPaymentsStrategy(PayMode.WECHAT.getCode())
                        .prePay(wechat, PayMode.getPrepayClass(PayMode.WECHAT.getCode()));

                // 10.1 预支付返回为空，说明创建微信交易失败（直接抛业务异常）
                ServiceException.throwException(wechatPrePayDTO == null, "微信交易失败");

                // 11.【返回给前端】前端拿到预支付参数后拉起微信支付
                // 注意：这里并没有把订单状态改成 PAID，真正支付成功一般要依赖微信回调通知
                return wechatPrePayDTO;
            }

            // 2.1 没拿到锁直接返回 null（不太友好，建议抛“订单正在支付中，请稍后重试”）
            return null;

        } catch (Exception e) {

            // 12.【异常处理】任何异常都进入这里：设备异常、业务异常、系统异常、微信预支付异常等

            // 12.1 构造更新对象：把订单备注/失败原因写回订单（用于后台排查/用户提示）
            OrderDO updateFail = new OrderDO();
            updateFail.setOrderId(orderId);

            String message;

            // 12.2 如果是业务异常（ServiceException）或设备异常（DeviceException）
            // 直接用原始异常信息作为备注与返回提示
            if (e instanceof ServiceException || e instanceof DeviceException) {
                updateFail.setRemark(e.getMessage());
                message = e.getMessage();
            } else {
                // 12.3 如果是未知异常（系统异常）
                // - 备注保存真实异常信息
                // - 返回给前端的 message 用更“用户友好”的提示（避免暴露系统细节）
                updateFail.setRemark(e.getMessage());
                message = "支付订单失败:" + order.getOrderCode() + ",系统异常,请联系管理员";
            }

            // 12.4 更新订单（写入失败备注）
            orderService.updateOrder(updateFail);

            // 12.5 错误日志：把订单对象打出来 + 失败原因（用于排查）
            logs.error("【微信购买】校验失败,支付订单失败{},失败原因:{}",
                    JsonUtil.toJsonString(order), e.getMessage());

            // 12.6 对外统一抛出 ServiceException（上层 Controller 会返回失败响应）
            throw new ServiceException(message);

        } finally {

            // 13.【释放锁】无论成功失败都必须释放，否则会导致订单一直无法支付
            // 注意：你现在是 finally 里“无条件 unlock”，如果没加到锁也会 unlock，
            // 取决于 LockUtil 实现是否安全（一般会判断持有者/判断 key 是否存在）
            LockUtil.unlock(LockCacheConstant.ORDER_LOCK + orderId);
        }
    }


    /**
     * 微信支付回调（异步通知）
     *
     * 重要背景（必须理解）：
     * 1）该方法不是你们业务代码主动调用，而是“微信支付平台服务器”在用户支付成功/失败后，
     *    按你们下单时配置的 notify_url（回调地址）向你们服务器发起一次 HTTP 请求。
     *
     * 2）微信回调可能会重复通知（常见原因：网络抖动、你没及时返回 SUCCESS、微信重试机制）。
     *    所以回调处理必须具备【幂等性】：
     *    - 同一笔订单“支付成功”只允许处理一次（尤其是：只允许出货一次）
     *
     * 3）回调场景通常没有登录态：
     *    - SystemContext.getUser() 一般为 null
     *    - 任何依赖登录上下文的逻辑，都要小心 NPE
     *
     * 4）返回值必须符合微信要求：
     *    - 你现在返回 {"code":"SUCCESS"}（具体是否符合你们 paymentsStrategy 的协议实现）
     *    - 如果微信认为你没正确响应，会重复回调
     *
     * @param request 微信支付平台回调原始 HttpServletRequest（包含：headers、body、签名信息等）
     * @return 返回给微信平台的响应对象（你们这里用 Map 包装）
     */
    public Map<String, Object> paidCallback(HttpServletRequest request) {

        /**
         * 【1】获取支付引擎（策略模式）
         *
         * 说明：
         * - ApiInterfaceFactory.getPaymentsStrategy(...) 会根据支付方式返回对应实现
         * - PayMode.WECHAT.getCode() 表示“微信支付”
         * - IPaymentEngine 通常封装：预支付(prePay)、回调(payCallback)、查询(query)等能力
         */
        IPaymentEngine paymentsStrategy = ApiInterfaceFactory.getPaymentsStrategy(PayMode.WECHAT.getCode());

        /**
         * 【2】解析并验签回调请求
         *
         * payCallback(new ApiCallbackRequest(request)) 典型会做的事情（通常在支付SDK/自研引擎里实现）：
         * - 读取 request body（微信回调报文）
         * - 校验微信签名/证书（v3 还涉及解密）
         * - 校验商户号、appid、回调事件类型、交易状态等
         * - 校验金额（防止被篡改）
         * - 最终把解析结果封装成 ApiResponseDTO（你们统一的回调结果对象）
         *
         * ApiResponseDTO rs 常见字段语义（根据你的代码推断）：
         * - rs.isSuccess()：是否“验签通过 + 支付状态成功 + 数据合法”
         * - rs.getTradeNo()：商户订单号（你们用它去查订单）
         * - rs.getApiCode()/getApiTime()：支付平台返回的交易号/时间等
         */
        ApiResponseDTO rs = paymentsStrategy.payCallback(new ApiCallbackRequest(request));

        /**
         * 【3】只有验签 & 支付成功，才进入“订单支付成功处理”
         *
         * 注意：
         * - 如果 rs.isSuccess() 为 false：说明支付未成功 或 验签失败 或 报文非法
         * - 此时你们直接走到返回 SUCCESS（可能导致微信不再重试）
         *   是否合理要结合 paymentsStrategy 的实现：
         *   - 有些实现会对失败回调也返回 SUCCESS，避免微信不断重试（但你要保证你已记录失败原因）
         *   - 也有实现会返回 FAIL 触发微信重试（通常不建议无限重试）
         */
        if (rs.isSuccess()) {

            /**
             * 【4】根据回调里的商户订单号 tradeNo 查询订单
             *
             * 关键点：
             * - rs.getTradeNo() 必须对应你们订单的 orderCode（商户侧订单号）
             * - 如果查不到订单：
             *   可能原因：订单号不一致、订单未落库、回调伪造、环境配置错误等
             *
             * 强烈建议你补充的保护（你现在代码没写）：
             * - order == null 时直接记录日志并返回 SUCCESS（或 FAIL，看你们策略）
             * - 否则下面 order.getOrderId() 会 NPE
             */
            OrderDO order = orderService.getOrderByCode(rs.getTradeNo());

            /**
             * 【5】回调幂等控制：对同一个订单加分布式锁
             *
             * 为什么必须加锁？
             * - 微信回调可能并发/重复到达：
             *   例如：微信重试 + 你服务多实例 + 负载均衡
             * - 不加锁可能导致：
             *   - 重复执行“支付成功状态变更”
             *   - 更严重：重复触发出货 OPEN_SHIPPING（用户付一次钱出两次货）
             *
             * tryLock 参数说明（按你们之前的语义）：
             * - LockCacheConstant.ORDER_LOCK + orderId：同订单唯一锁Key
             * - 20：最多等待 20 秒抢锁（避免并发下直接失败）
             * - 60：锁自动过期 60 秒（防止异常导致死锁）
             */
            boolean lock = LockUtil.tryLock(LockCacheConstant.ORDER_LOCK + order.getOrderId(), 20, 60);

            try {
                /**
                 * 【6】拿到锁才继续处理
                 *
                 * 如果 lock == false：
                 * - 说明同订单正在被另一条回调线程处理（或刚处理完但锁还没释放）
                 * - 你这里不做任何事，直接走到返回 SUCCESS
                 *
                 * 说明：
                 * - 这是一种“让微信回调快速成功返回”的策略，避免微信不断重试
                 * - 但要保证“另一条拿到锁的线程最终能处理成功并持久化订单状态”
                 */
                if (lock) {

                    /**
                     * 【7】触发订单状态机：从“旧状态”切换到“PAY_SUCCESS”
                     *
                     * statusChange(...) 内部通常做：
                     * - 根据 (oldStatus -> newStatus) 找到对应 Command（命令模式）
                     * - 执行 Command.execute(cmd)
                     *
                     * 你传入的是 OrderPaidCommandDTO：
                     * - 包含：order、目标状态 PAY_SUCCESS、以及微信回调对象 rs
                     *
                     * 最终会走到类似 OrderPaidCommand.execute(...) 的逻辑：
                     * - 计算出货货道与数量（purchase）
                     * - 落库订单序号（order_ordinals）
                     * - 下发设备指令 OPEN_SHIPPING（真正触发出货）
                     * - 更新订单状态为 PAY_SUCCESS、记录 payTime/payCode/ack 等
                     * - 触发分润、库存事件、延迟队列等
                     */
                    OrderStateMachine.statusChange(new OrderPaidCommandDTO(order, OrderStatusEnum.PAY_SUCCESS, rs));
                }

            } finally {
                /**
                 * 【8】释放锁（必须在 finally）
                 *
                 * 原则：
                 * - 不管状态机执行成功还是抛异常，都必须释放锁
                 * - 否则订单会一直处于“无法处理回调/无法支付/无法出货”的状态
                 *
                 * 注意点（你现在的实现）：
                 * - 你是无条件 unlock：
                 *   如果 lock == false（没拿到锁），也会 unlock 同一个 key
                 *   是否安全取决于 LockUtil 的实现：
                 *   - 如果 LockUtil 内部带“持有者 token”校验，那么无条件 unlock 不会误解锁他人的锁
                 *   - 如果 LockUtil 只是 DEL key（没有 token 校验），那会存在“误解锁别人”的重大并发风险
                 *
                 * 建议更安全写法（不改变语义的情况下）：
                 * if (lock) LockUtil.unlock(...)
                 */
                LockUtil.unlock(LockCacheConstant.ORDER_LOCK + order.getOrderId());
            }
        }

        /**
         * 【9】构造返回给微信的响应
         *
         * 说明：
         * - 微信回调要求你返回特定格式表示“我已收到并处理成功”
         * - 你们这里用 {"code":"SUCCESS"} 表示成功
         * - 具体格式是否满足微信要求，取决于 paymentsStrategy.payCallback 的协议实现：
         *   - 有些实现会要求返回 XML/JSON 特定字段（例如 SUCCESS/OK）
         *   - 你们这里统一包装 Map，可能在 Controller 层被序列化为 JSON
         *
         * 风险提示：
         * - 如果微信认为你返回不正确，会触发重复回调
         * - 所以务必确认：接口返回体、HTTP状态码、content-type 是否符合微信要求
         */
        Map<String, Object> result = new HashMap<>();
        result.put("code", "SUCCESS");

        /**
         * 【10】返回响应给微信平台
         */
        return result;
    }


    public void cancelOrder(Long orderId, OrderCancelTypeEnum closeTypeEnum) {
        boolean lock = LockUtil.tryLock(LockCacheConstant.ORDER_LOCK + orderId, 20, 60);
        try {
            if (lock) {
                OrderDO currentOrder = orderService.getOrderById(orderId);
                ServiceException.throwException(currentOrder == null, "未找到订单信息,关闭失败");
                logs.info("OrderBusiness cancelOrder info:{}", JsonUtil.toJsonString(currentOrder));
                if (currentOrder.getOrderStatus().equals(OrderStatusEnum.WAIT_PAYING.getCode()))
                    OrderStateMachine.statusChange(new OrderCancelCommandDTO(currentOrder, OrderStatusEnum.ORDER_CANCEL, closeTypeEnum));
            }
        } finally {
            LockUtil.unlock(LockCacheConstant.ORDER_LOCK + orderId);
        }
    }

    public List<OrderDO> orderScopeList(OrderPageDTO pageDTO) {
        // 获取开始时间
        long startTime = System.currentTimeMillis();

        // 查询订单列表
        List<OrderDO> list = orderService.orderScopeList(pageDTO);

        // 查看查询耗时
        long endTime = System.currentTimeMillis();
        log.info("查询订单列表耗时: {} ms", endTime - startTime);

        boolean plate = SystemContext.isPlate();
        List<Long> orderIds = list.stream().map(OrderDO::getOrderId).collect(Collectors.toList());

        // 查询退款状态
        startTime = System.currentTimeMillis();
        List<OrderDetailRefundDTO> refundStatusList = refundService.getStatusNumsByOid(orderIds);

        // 查询耗时
        endTime = System.currentTimeMillis();
        log.info("查询退款状态耗时: {} ms", endTime - startTime);

        // ===== 退款数据处理：一次聚合成 Map<orderCode, List<Pair<status, nums>>> =====
        Map<String, List<Pair<Integer, Integer>>> refundMap =
                (refundStatusList == null ? Collections.<OrderDetailRefundDTO>emptyList() : refundStatusList)
                        .stream()
                        .collect(Collectors.groupingBy(
                                OrderDetailRefundDTO::getOrderCode,
                                Collectors.mapping(
                                        new java.util.function.Function<OrderDetailRefundDTO, Pair<Integer, Integer>>() {
                                            @Override
                                            public Pair<Integer, Integer> apply(OrderDetailRefundDTO dto) {
                                                return new Pair<>(dto.getApplyStatus(), dto.getRefundNums());
                                            }
                                        },
                                        Collectors.<Pair<Integer, Integer>>toList()
                                )
                        ));

        // ===== 相册预取：收集去重后的 productId，避免内层反复 ProductCache.getAlbumPics =====
        Set<Long> productIds =
                list.stream()
                        .filter(o -> o.getProductDetails() != null)
                        .flatMap(o -> o.getProductDetails().stream())
                        .map(d -> d.getProductId())
                        .filter(Objects::nonNull)
                        .collect(Collectors.toSet());
        // 如有批量接口可替换为 ProductCache.batchGetAlbumPics(productIds)
        Map<Long, String> albumMap = new HashMap<Long, String>(Math.max(16, productIds.size() * 2));
        for (Long pid : productIds) {
            albumMap.put(pid, ProductCache.getAlbumPics(pid));
        }
        // ===== 单层循环：装配退款 + 按 plate 脱敏/清理 + 设置相册 =====
        for (OrderDO o : list) {
            // 1) 退款装配
            List<Pair<Integer, Integer>> pairs = refundMap.get(o.getOrderCode());
            if (pairs != null && !pairs.isEmpty()) {
                o.setRefundStatusNums(pairs);
            }
            // 2) 非平台用户做脱敏/清理
            if (!plate) {
                o.setMemberPhone(OrderConvert.encryptMemberPhone(o.getMemberPhone()));
                o.setCostPrice(null);
                o.setRemark(null);
            }
            if (o.getProductDetails() != null) {
                o.getProductDetails().forEach(d -> {
                    Long pid = d.getProductId();
                    if (pid != null) d.setAlbumPics(albumMap.get(pid));
                });
            }
        }
        return list;
    }


    public List<OrderVO> appGetOrderList(ListOrderMemberBO order) {
        order.setMemberId(SystemContext.getUserId());
        order.setReadStatus(ReadStatus.READ.getCode());
        List<OrderDO> orderDOS = orderService.orderListByMember(order);
        List<Long> orderIds = orderDOS.stream().map(OrderDO::getOrderId).collect(Collectors.toList());
        List<OrderDetailRefundDTO> refundStatusList = refundService.getStatusNumsByOid(orderIds);
        return OrderConvert.domains2VOs(orderDOS, orderService, refundStatusList);
    }

    public OrderVO appGetOrder(Long id) {
        OrderDO orderDO = orderService.getOrderById(id);
        ServiceException.throwException(orderDO == null, "订单不存在");
        List<OrderDetailRefundDTO> refundStatusList = refundService.getStatusNumsByOid(Lists.newArrayList(id));
        List<OrderDetailDO> orderDetails = orderService.getOrderDetailsByOid(orderDO.getOrderId());
        return OrderConvert.domain2VO(orderDO, orderDetails, refundStatusList);
    }

    public List<OrderDO> searchOrderStatus(Integer... status) {
        return orderService.listStatusOrder(status);
    }

    public List<OrderDO> sendProductOrder(ListDeliveryOrderBO bo) {
        return orderService.listDeliveryOrder(bo);
    }

    public List<OrderDO> searchScaleOrder(ListScaleOrderBO bo) {
        return orderService.listScaleOrder(bo);
    }

    public OrderDO getOrderAndDetailNums(Long id) {
        OrderDO order = orderService.getOrderById(id);
        if (BeanUtils.isNull(order)) {
            return null;
        }
        order.setCouponName(couponService.getCouponNameByOid(order.getOrderId()));
        if (!SystemContext.isPlate())
            order.setMemberName(OrderConvert.encryptMemberPhone(order.getMemberPhone()));
        List<OrderDetailRefundDTO> refundStatusList = refundService.getStatusNumsByOid(Lists.newArrayList(id));
        List<OrderDetailVO> orderDetailVOS = OrderConvert.detailDO2VO(orderService.getOrderDetailsByOid(order.getOrderId()));
        OrderConvert.setDetailsNums(order.getOrderCode(), orderDetailVOS, refundStatusList);
        order.setDetailList(orderDetailVOS);
        return order;
    }

    public OrderDO getOrderById(Long id) {
        return orderService.getOrderById(id);
    }

    public OrderDO getOrderByCode(String orderCode) {
        return orderService.getOrderByCode(orderCode);
    }

    public void updateOrder(OrderDO order) {
        ServiceException.throwException(!orderService.updateOrder(order), "更新失败");
    }

    /**
     * @author : peter-zhu
     * @date : 2025/3/29 13:48
     * @description : 解冻订单的分润金额
     */
    @Transactional
    public void unFrozenScale(OrderUnFrozenBO orderScale) {
        List<OrderScaleDO> orderScaleList = orderScaleService.getOrderScaleList
                (OrderScaleBO.builder().orderId(orderScale.getOrderId()).
                        scaleTypeList(Lists.newArrayList(TradeTypes.AGENT_SCALE.getCode(), TradeTypes.SITE_SCALE.getCode()
                                , TradeTypes.STAFF_SCALE.getCode())).build());
//        if (orderScaleList.size() != 2) {
//            logs.error("order frozen data:{} duplicate: the expected value is 2, but the actual value is {}",
//                    orderScale, orderScaleList.size());
//            return;
//        }
        Long orderId = orderScale.getOrderId();
        if (!OrderStatusEnum.PAY_SUCCESS.getCode().equals(orderScale.getOrderStatus())) {
            logs.error("order frozen data:{} have not finished", orderScale);
            return;
        }
        if (orderScale.getFrozen() == 1) {
            logs.error("order frozen data:{} had froze already", orderScale);
            return;
        }
        for (OrderScaleDO scaleDO : orderScaleList) {
            balanceBusiness.modifyBalance(new BalanceEventDTO(scaleDO.getAccountType(), scaleDO.getAccountId(), scaleDO.getScaleAmount(),
                    orderScale.getOrderCode(), BalanceEventTypeEnum.UN_FROZEN_SCALE.name(), true, 1), BalanceEventEnum.R_ADD_F_DEDUCT);
        }
        tradeService.unFrozenByOCode(orderScale.getOrderCode());
        OrderDO update = new OrderDO();
        update.setOrderId(orderId);
        update.setFrozen(OrderFrozenEnum.FROZEN.getCode());
        orderService.updateOrder(update);
    }

    public void orderDeliveries(OrderDO order) {
        logs.info("【订单发货】订单信息:{}", order);
        WechatService.productShipment(new ShipmentBO(order.getOrderCode(), order.getOpenId()));
        Long orderId = order.getOrderId();
        OrderDO update = new OrderDO();
        update.setOrderId(orderId);
        update.setSendProduct(SendStatus.DELIVERED.getCode());
        Assert.isTrue(orderService.updateOrder(update), "发货失败");
    }

    public void deleteMemberOrder(Long orderId) {
        OrderDO update = new OrderDO();
        update.setOrderId(orderId);
        update.setReadStatus(ReadStatus.UNREAD.getCode());
        orderService.updateOrder(update);
    }

    public OrderAmtBO getOrderAmt(Long cabinetId, List<OrderDetailDTO> orderDetails, Long couponId) {
        CabinetCacheDTO cabinet = CabinetCache.getCabinet(cabinetService.getImeiById(cabinetId));
        return getOrderAmt(cabinet, orderDetails, couponId);
    }

    public OrderAmtBO getOrderAmt(CabinetCacheDTO byId, List<OrderDetailDTO> orderDetails, Long couponId) {
        return getOrderAndDetailAmt(byId, orderDetails, couponId);
    }

    public OrderAmtBO getOrderAndDetailAmt(CabinetCacheDTO byId, List<OrderDetailDTO> orderDetails, Long couponId) {
        OrderAmtDTO orderAmt = new OrderAmtDTO();
        List<OrderAmtDTO> detailAmtList = Lists.newArrayList();

        orderAmt.setSiteId(byId.getSiteId());

        // 1.【逐条核算明细金额，并汇总到订单金额】
        // 1.1 遍历每个下单明细：查商品缓存/代理价格 -> 计算该明细的金额（原价/成本/折扣/数量）
        for (OrderDetailDTO orderDetail : orderDetails) {
            // 1.2 获取“商品归属/价格体系”缓存（belongId + productId）
            ProductBelongCacheDTO pb = ProductCache.getProductBelong(byId.getBelongId(), orderDetail.getProductId());

            // 1.3 代理价格（折扣价）与商品基础信息（售价/成本/名称等）
            ProductAgentCacheDTO agentPrice = pb.getProductAgentDTO();
            ProductCacheDTO productDTO = pb.getProductDTO();

            // 1.4 商品或价格缺失则直接阻断（防止出现无价下单/脏数据）
            ServiceException.throwException(productDTO == null || agentPrice == null, "订单明细没有找到商品");

            // 1.5 计算明细金额：售价/成本/折扣价/数量 -> 明细金额结构（OrderAmtDTO）
            OrderAmtDTO detailAmt = OrderCalculate.calculateOrderAmt(
                    productDTO.getPrice(),
                    productDTO.getCostPrice(),
                    agentPrice.getDiscountPrice(),
                    orderDetail.getProductNum()
            );

            // 1.6 把明细数量、成本、商品信息等回填到明细金额对象中（后续转换DO需要）
            detailAmt.setProductNums(orderDetail.getProductNum());
            detailAmt.setCostPrice(productDTO.getCostPrice());
            productDTO.setDiscountPrice(agentPrice.getDiscountPrice());
            detailAmt.setProductCacheDTO(productDTO);

            // 1.7 保存明细金额，并累加到订单汇总金额（orderAmt.add(detailAmt)）
            detailAmtList.add(detailAmt);
            orderAmt.add(detailAmt);

            // 1.8 回填商品名称到下单DTO（用于订单回显/下游展示/落库扩展字段等）
            orderDetail.setProductName(productDTO.getProductName());
        }

        // 5.【优惠券计算与分摊到明细金额】
        // 5.1 couponId 不为空：说明使用优惠券，需要计算券抵扣金额并分摊到每个明细
        if (couponId != null) {

            // 5.2 获取优惠券业务对象（包含模板/规则/折扣类型等）
            CouponBO couponBO = couponBusiness.getCouponBO(couponId);
            CouponVO couponVO = CouponConvert.convert2CouponVO(couponBO);

            // 5.3 根据优惠券模板类型（满减/折扣等） + 订单折扣前金额，计算优惠券抵扣金额 couponAmt
            BigDecimal couponAmt = CouponRuleEngine.getCouponAmt(
                    couponBO.getTmplDO().getDiscountType(),
                    orderAmt.getDiscountAmount(),
                    couponVO.getDiscountValue()
            );

            // 5.4 把优惠券金额写入订单汇总，并重新计算订单各金额字段（实付/折扣等）
            orderAmt.setCoupleAmount(couponAmt);
            CouponRuleEngine.setAmtByCoupon(orderAmt);

            // 5.5 按“明细实付占比”分摊优惠券抵扣（每条明细按比例减）
            BigDecimal sumDetailAmt = BigDecimal.ZERO;
            for (OrderAmtDTO amtDetail : detailAmtList) {
                // 明细占比 = 明细实付 / 订单实付（保留4位小数向下取整）
                BigDecimal ratio = amtDetail.getPayableAmount()
                        .divide(orderAmt.getPayableAmount(), 4, RoundingMode.DOWN);

                // 当前明细应承担的优惠券金额 = couponAmt * ratio
                BigDecimal couponRatioAmt = couponAmt.multiply(ratio);

                // 分摊后明细实付 = 原明细实付 - 分摊券金额（不得小于0）
                BigDecimal subtract = amtDetail.getPayableAmount().subtract(couponRatioAmt);
                amtDetail.setPayableAmount(subtract.compareTo(BigDecimal.ZERO) > 0 ? subtract : BigDecimal.ZERO);

                // 累加分摊后的明细实付，用于后面处理误差
                sumDetailAmt = sumDetailAmt.add(amtDetail.getPayableAmount());
            }

            // 5.6 处理由于比例/精度导致的“分摊误差”
            // 订单实付 - 分摊后明细实付之和 = remainder（余数/差额）
            // 把 remainder 加到第一条明细上，保证：
            // “订单实付金额 == 所有明细实付金额之和”
            BigDecimal remainder = orderAmt.getPayableAmount().subtract(sumDetailAmt);
            OrderAmtDTO orderAmtDTO = detailAmtList.stream().findFirst().orElse(new OrderAmtDTO());
            orderAmtDTO.setPayableAmount(orderAmtDTO.getPayableAmount().add(remainder));
        }

        // 返回：订单汇总金额 + 明细金额列表（供 createOrder 构建订单与明细）
        return new OrderAmtBO(orderAmt, detailAmtList);
    }




    public CouponVO getOptimalCoupon(OrderAndCouponDTO dto) {
        OrderAmtDTO optimalCouponVO = getOrderAmt(dto.getCabinetId(), dto.getOrderDetails(), null).getOrderAmt();
        BigDecimal discountPrice = optimalCouponVO.getDiscountAmount();
        List<CouponBO> couponBOS = couponBusiness.unUsedSelectBOList(optimalCouponVO.getSiteId());
        CouponVO couponVO = null;
        if (CollectionUtils.isEmpty(couponBOS)) {
            return null;
        }
        for (CouponBO b : couponBOS) {
            if (b.isAvailable()) {
                BigDecimal amt = CouponRuleEngine.getCouponAmt(b.getTmplDO().getDiscountType(), discountPrice, b.getTmplDO().getDiscountValue());
                if (DecimalUtils.more(amt, optimalCouponVO.getCoupleAmount())) {
                    couponVO = CouponConvert.convert2CouponVO(b);
                    optimalCouponVO.setCoupleAmount(amt);
                    couponVO.setAmount(amt);
                }
            }
        }
        CouponRuleEngine.setAmtByCoupon(optimalCouponVO);
        return couponVO;
    }

    public CouponVO getSelectCoupon(Long couponId) {
        return CouponConvert.convert2CouponVO(couponBusiness.getCouponBO(couponId));
    }
}
