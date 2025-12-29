package com.yunji.web.app.order;

import com.yunji.common.annotation.RepeatSubmit;
import com.yunji.common.base.BaseController;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import com.yunji.common.trade.entity.dto.WechatPrePayDTO;
import com.yunji.coupon.bo.OrderAmtBO;
import com.yunji.coupon.dto.OrderAndCouponDTO;
import com.yunji.coupon.vo.CouponVO;
import com.yunji.order.bo.ListOrderMemberBO;
import com.yunji.order.business.OrderBusiness;
import com.yunji.order.domain.OrderDO;
import com.yunji.order.dto.OrderCreateDTO;
import com.yunji.order.dto.OrderPageDTO;
import com.yunji.order.emuns.OrderCancelTypeEnum;
import com.yunji.order.vo.OrderVO;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author : peter-zhu
 * @date : 2025/3/29 14:18
 * @description : 订单
 */
@RestController
@Api(tags = "移动端-订单模块")
@RequestMapping("/gateway/order")
@Slf4j
public class AppOrderController extends BaseController {
    @Resource
    private OrderBusiness orderBusiness;

    @ApiOperation("下单时计算订单相关金额(如果传优惠券计算优惠券金额)/缓存数据算金额性能高")
    @PostMapping("/getOrderAmt")
    public Response<OrderAmtBO> getOrderAmt(@Valid @RequestBody OrderAndCouponDTO dto) {
        return ResponseHelper.success(orderBusiness.getOrderAmt(dto.getCabinetId(), dto.getOrderDetails(), dto.getCouponId()));
    }

    @ApiOperation("下单时最优惠的优惠券或选择优惠券/优惠券发布信息不是基础数据,无法缓存性能差")
    @PostMapping("/getOptimalCoupon")
    public Response<CouponVO> getOptimalCoupon(@Valid @RequestBody OrderAndCouponDTO dto) {
        return ResponseHelper.success(orderBusiness.getOptimalCoupon(dto));
    }

    @ApiOperation("下单时选择优惠券")
    @GetMapping("/getSelectCoupon/{couponId}")
    public Response<CouponVO> getSelectCoupon(@PathVariable Long couponId) {
        return ResponseHelper.success(orderBusiness.getSelectCoupon(couponId));
    }

    @RepeatSubmit(message = "请等5秒后再点击,防止重复下单")
    @ApiOperation("订单下单")
    @PostMapping(value = "/createOrder")
    public Response<Long> createOrder(@Valid @RequestBody OrderCreateDTO dto) {
        log.info("订单下单入参: qrcode={}, couponId={}, orderDetailsSize={}, orderDetails=[{}]",
                dto.getQrcode(),
                dto.getCouponId(),
                (dto.getOrderDetails() == null ? 0 : dto.getOrderDetails().size()),
                dto.getOrderDetails());
        return ResponseHelper.success(orderBusiness.createOrder(dto));
    }

    @ApiOperation("订单支付")
    @PostMapping("/pay/{orderId}/{openId}")
    public Response<WechatPrePayDTO> pay(@PathVariable @NotNull Long orderId, @PathVariable @NotBlank String openId) {
        log.info("【订单支付】入参：orderId={}, openId={}", orderId, openId);
        return ResponseHelper.success(orderBusiness.pay(orderId, openId));
    }

    @ApiOperation("用户端APP获取订单列表")
    @PostMapping("/listByPage")
    public Response<List<OrderVO>> listByPage(@RequestBody ListOrderMemberBO order) {
        List<OrderVO> list = orderBusiness.appGetOrderList(order);
        return ResponseHelper.successWithPage(list,order.getTotal());
    }

    @ApiOperation("员工端APP获取订单列表")
    @PostMapping("/orderScopePage")
    public Response<List<OrderDO>> orderScopePage(@RequestBody OrderPageDTO order) {
        return ResponseHelper.successWithPage(orderBusiness.orderScopeList(order));
    }

    @ApiOperation("用户端获取订单详细信息")
    @GetMapping(value = "/queryById")
    public Response<OrderVO> getInfo(@RequestParam("id") Long id) {
        OrderVO order = orderBusiness.appGetOrder(id);
        return ResponseHelper.success(order);
    }

    @ApiOperation("员工端获取订单详细信息")
    @GetMapping(value = "/getOrderById/{orderId}")
    public Response<OrderDO> getOrderById(@PathVariable("orderId") Long orderId) {
        return ResponseHelper.success(orderBusiness.getOrderAndDetailNums(orderId));
    }

    @ApiOperation("删除订单")
    @PostMapping(value = "/deleteOrder")
    public Response<String> deleteOrder(@RequestParam(name = "orderId") Long orderId) {
        orderBusiness.deleteMemberOrder(orderId);
        return ResponseHelper.success();
    }

    @ApiOperation("关闭订单")
    @PostMapping(value = "/closedOrder")
    public Response<String> cancelOrder(@RequestParam(name = "orderId") Long orderId) {
        orderBusiness.cancelOrder(orderId, OrderCancelTypeEnum.MANUAL);
        return ResponseHelper.success();
    }
}
