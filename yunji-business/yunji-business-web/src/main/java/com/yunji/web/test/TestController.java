package com.yunji.web.test;

import com.google.common.collect.Lists;
import com.yunji.cabinet.device.*;
import com.yunji.cabinet.device.factory.DeviceStrategyFactory;
import com.yunji.cabinet.dto.device.DeviceCommandDTO;
import com.yunji.common.annotation.Anonymous;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import com.yunji.common.enums.business.StorageStatus;
import com.yunji.common.event.EventConstant;
import com.yunji.common.event.RedissonEventBus;
import com.yunji.common.event.SpringEventBus;
import com.yunji.common.event.entity.EventData;
import com.yunji.common.event.entity.RedissonEvent;
import com.yunji.common.exception.ServiceException;
import com.yunji.common.trade.entity.dto.ApiResponseDTO;
import com.yunji.common.utils.TimeUtils;
import com.yunji.order.bo.ListScaleOrderBO;
import com.yunji.order.bo.OrderUnFrozenBO;
import com.yunji.order.business.OrderBusiness;
import com.yunji.order.business.PayoutBusiness;
import com.yunji.order.command.order.OrderStateMachine;
import com.yunji.order.context.convert.OrderConvert;
import com.yunji.order.domain.OrderDO;
import com.yunji.order.domain.OrderDetailDO;
import com.yunji.order.domain.PayoutDO;
import com.yunji.order.dto.OrderPageDTO;
import com.yunji.order.dto.cmd.OrderPaidCommandDTO;
import com.yunji.order.emuns.OrderStatusEnum;
import com.yunji.order.service.OrderService;
import com.yunji.storage.enums.StorageBusinessType;
import com.yunji.storage.event.StockStatusEvent;
import com.yunji.system.context.SystemUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author : peter-zhu
 * @date : 2025/6/28 17:30
 * @description : TODO
 **/
@Api(tags = "测试")
@RestController
@RequestMapping("/test")
@Anonymous
public class TestController {
    @Resource
    private TestService testService;

    @Resource
    private OrderBusiness orderBusiness;

    @Resource
    private OrderService orderService;

    @Resource
    private PayoutBusiness payoutBusiness;

    @GetMapping("/testGetIncrementKey")
    @ApiOperation("测试自增")
    public Response<?> testGetIncrementKey() {
        return ResponseHelper.success(SystemUtil.getIncrementKey("a", 1, TimeUnit.DAYS));
    }

    @ApiOperation("同步历史订单")
    @GetMapping("/syncHistoryOrder")
    public Response<?> syncHistoryOrder() throws Exception {
        OrderPageDTO orderPageDTO = new OrderPageDTO();
        orderPageDTO.setExport(true);
        List<OrderDO> orderDOS = orderService.orderScopeList(orderPageDTO);
        for (OrderDO orderDO : orderDOS) {
            List<OrderDetailDO> details = orderService.getOrderDetailsByOid(orderDO.getOrderId());
            RedissonEventBus.getInstance().publishAsync(new RedissonEvent<>(EventConstant.ORDER_VISUAL_QUEUE_KEY,
                    OrderConvert.convertQueueDTO(orderDO, details)));
        }
        return ResponseHelper.success();
    }

    @GetMapping("/testUnFrozenScale/{orderCode}")
    @ApiOperation("测试解冻")
    public Response<?> testUnFrozenScale(@PathVariable String orderCode) {
        ListScaleOrderBO getScaleOrderBO = new ListScaleOrderBO(OrderStatusEnum.PAY_SUCCESS.getCode(), 0,
                TimeUtils.toDate(LocalDate.now()));
        getScaleOrderBO.setOrderCodes(Lists.newArrayList(orderCode.split(",")));
        List<OrderDO> list = orderBusiness.searchScaleOrder(getScaleOrderBO);
        for (OrderDO orderDO : list) {
            OrderUnFrozenBO orderScaleBO = OrderConvert.buildOrderScaleBO(orderDO);
            orderBusiness.unFrozenScale(orderScaleBO);
        }
        return ResponseHelper.success();
    }

    @ApiOperation("解冻冻结金额-后端测试用")
    @GetMapping("/settlements/{orderId}")
    public Response<Boolean> settlements(@PathVariable("orderId") Long orderId) {
        OrderDO order = orderBusiness.getOrderById(orderId);
        OrderUnFrozenBO orderUnFrozenBO = OrderConvert.buildOrderScaleBO(order);
        orderBusiness.unFrozenScale(orderUnFrozenBO);
        return ResponseHelper.success();
    }


    @GetMapping("/testPublish")
    @ApiOperation("测试spring异步")
    public Response<?> testPublish() {
        testService.async();
        OrderDO order = new OrderDO();
        // 修改库存状态事件
        SpringEventBus.getInstance().publishAsync(new EventData<>(
                new StockStatusEvent(order.getOrderId(), order.getOrderCode(), StorageBusinessType.SALES_BUSINESS.getCode(), StorageStatus.ALREADY_STORAGE.getCode())));
        return ResponseHelper.success();
    }

    @ApiOperation("模拟支付成功后的微信回调(前端不用关注)")
    @GetMapping("/testPayCallBack/{orderCode}")
    public Response<?> testPayCallBack(@PathVariable("orderCode") String orderCode) {
        ApiResponseDTO peterTest = new ApiResponseDTO(true, orderCode, "peter_test", new Date(), "", "");
        OrderDO orderByCode = orderBusiness.getOrderByCode(orderCode);
        return ResponseHelper.success(OrderStateMachine.statusChange(new OrderPaidCommandDTO(orderByCode, OrderStatusEnum.PAY_SUCCESS, peterTest)));
    }

    @GetMapping("/test/{imei}")
    @ApiOperation("test")
    public void test(@PathVariable("imei") String imei) {
//        String url = " http://127.0.0.1:62521/device/hygiene";
//        String s = DeviceSignatureUtil.get(url + "/test");
//        System.out.println(s);
        String typeCode = ContainerTypeEnum.WIPE.getTypeCode();
        DeviceCommandEngine strategy = DeviceStrategyFactory.getStrategy(typeCode);
        // DeviceCommandEngine.validateOnline(imei);
        Integer rssi = DeviceStrategyFactory.getStrategy(typeCode).getRssi(imei);
        System.out.println(rssi);
        boolean rs = false;
        if (ContainerTypeEnum.hasRestock(typeCode)) {
            rs = DeviceCommandEngine.executeCommand(new DeviceCommandDTO(DeviceEventEnum.FACTORY_TEST.name(),
                    DeviceCommandEnum.OPEN_RESTOCK.name(), imei));
        }
        if (rs)
            DeviceSpinService.validateCargoStatus(imei, typeCode);
        Boolean b = strategy.shippingTest(imei);
        if (b)
            DeviceSpinService.validateShopStatus(imei, typeCode);
    }

    @ApiOperation("查看提现")
    @GetMapping("/getWechatPayoutInfo")
    public Response<?> getWechatPayoutInfo(@RequestParam("payoutCode") String payoutCode) {
        PayoutDO payoutDO = payoutBusiness.selectPayout(payoutCode);
        ServiceException.throwException(payoutDO == null, "没有此提现单号");
        payoutBusiness.getPayoutInfo(payoutCode, payoutDO.getChannel());
        return ResponseHelper.success();
    }
}
