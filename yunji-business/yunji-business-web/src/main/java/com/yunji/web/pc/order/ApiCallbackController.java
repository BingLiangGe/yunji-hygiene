package com.yunji.web.pc.order;

import com.yunji.common.annotation.Anonymous;
import com.yunji.common.base.response.Response;
import com.yunji.common.base.response.ResponseHelper;
import com.yunji.common.trade.entity.request.ApiCallbackRequest;
import com.yunji.common.trade.enums.PayMode;
import com.yunji.common.trade.factory.ApiInterfaceFactory;
import com.yunji.order.business.ApiCallbackBusiness;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

@Api(tags = "三方回调-回调")
@RestController
@Slf4j
@RequestMapping("/api/callback")
@Anonymous
public class ApiCallbackController {

    @Resource
    private ApiCallbackBusiness business;


    @ApiOperation("用户转账支付宝回调")
    @PostMapping("/alipay/transfer")
    public String alipayTransferCallback(HttpServletRequest request) {
        log.info("ApiCallbackController alipayTransferCallback request:{}", request);
        business.alipayTransferCallback(new ApiCallbackRequest(request));
        return "success";
    }

    @ApiOperation("用户转账微信回调")
    @PostMapping("/wechat/transfer")
    public Response<String> wechatTransferCallback(HttpServletRequest request) {
        log.info("ApiCallbackController wechatTransferCallback request:{}", request);
        business.wechatTransferCallback(new ApiCallbackRequest(request));
        return ResponseHelper.success();
    }

    @ApiOperation("支付宝支付回调/包含退款")
    @PostMapping("/alipay/pay")
    public Response<?> alipayPayCallback(HttpServletRequest request) {
        return ResponseHelper.success(ApiInterfaceFactory.getPaymentsStrategy(PayMode.ALIPAY.getCode()).payCallback(new ApiCallbackRequest(request)));
    }

    @ApiOperation("微信支付回调")
    @PostMapping("/wechat/pay")
    public Response<?> wechatPayCallback(HttpServletRequest request) {
        business.wechatPayCallback(request);
        return ResponseHelper.success();
    }

    @ApiOperation("支付宝退款回调")
    @PostMapping("/alipay/refund")
    public Response<?> alipayRefundCallback(HttpServletRequest request) {
        return ResponseHelper.success(ApiInterfaceFactory.getPaymentsStrategy(PayMode.ALIPAY.getCode()).refundCallback(new ApiCallbackRequest(request)));
    }

    @ApiOperation("微信退款回调")
    @PostMapping("/wechat/refund")
    public Response<?> wechatRefundCallback(HttpServletRequest request) {
        business.wechatRefundCallback(request);
        return ResponseHelper.success();
    }

}
