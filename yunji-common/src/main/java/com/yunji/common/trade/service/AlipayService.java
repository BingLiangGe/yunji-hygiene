package com.yunji.common.trade.service;


import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.domain.*;
import com.alipay.api.request.AlipayFundTransCommonQueryRequest;
import com.alipay.api.request.AlipayFundTransUniTransferRequest;
import com.alipay.api.request.AlipayTradePrecreateRequest;
import com.alipay.api.request.AlipayTradeRefundRequest;
import com.alipay.api.response.AlipayFundTransCommonQueryResponse;
import com.alipay.api.response.AlipayFundTransUniTransferResponse;
import com.alipay.api.response.AlipayTradePrecreateResponse;
import com.alipay.api.response.AlipayTradeRefundResponse;
import com.fasterxml.jackson.databind.JsonNode;
import com.yunji.common.exception.ServiceException;
import com.yunji.common.trade.config.AlibabaPayConfig;
import com.yunji.common.trade.context.validate.AlipayValidate;
import com.yunji.common.trade.entity.bo.PayBO;
import com.yunji.common.trade.entity.bo.QrCodePayBO;
import com.yunji.common.trade.entity.bo.RefundBO;
import com.yunji.common.trade.entity.bo.TransferBO;
import com.yunji.common.trade.entity.dto.AlipayTransferCallbackInfoDTO;
import com.yunji.common.trade.entity.dto.ApiResponseDTO;
import com.yunji.common.trade.entity.request.ApiCallbackRequest;
import com.yunji.common.trade.entity.response.AlipayTransferSelectResponse;
import com.yunji.common.trade.entity.response.ApiTransferResponse;
import com.yunji.common.trade.enums.AlipayApiTransferStatus;
import com.yunji.common.trade.enums.PayMode;
import com.yunji.common.trade.factory.ApiInterfaceFactory;
import com.yunji.common.utils.JsonUtil;
import com.yunji.common.utils.TimeUtils;
import com.yunji.common.utils.bean.BeanUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Date;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Service(ApiInterfaceFactory.ALIPAY)
public class AlipayService implements IPaymentEngine, ITransferEngine {

    private static AlibabaPayConfig config;

    @Autowired
    protected void setConfig(AlibabaPayConfig config) {
        AlipayService.config = config;
    }

    private static final String TRANSFER_BIZSCENE = "DIRECT_TRANSFER";

    private static final String TRANSFER_PRODUCT_CODE = "TRANS_ACCOUNT_NO_PWD";

    private static final String IDENTITY_TYPE = "ALIPAY_LOGON_ID";

    private static final String QR_CODE_OFFLINE = "QR_CODE_OFFLINE";

    @Override
    public Integer getMineType() {
        return PayMode.ALIPAY.getCode();
    }

    @Override
    public <T> T prePay(PayBO bo, Class<T> cls) {
        //        DefaultAlipayClient alipayClient = new DefaultAlipayClient(config.initConfig());
//        AlipayTradeAppPayRequest request = new AlipayTradeAppPayRequest();
//        AlipayTradeAppPayModel model = new AlipayTradeAppPayModel();
//        model.setOutTradeNo(bo.getTradeNo());
//        model.setTotalAmount(bo.getAmount().toString());
//        model.setSubject(bo.getProductName());
//        request.setBizModel(model);
//        try {
//            AlipayTradeAppPayResponse response = alipayClient.certificateExecute(request);
//        } catch (AlipayApiException e) {
//            throw new RuntimeException(e.getMessage());
//        }
        return null;
    }

    @Override
    public String generatePayQrCode(QrCodePayBO bo) {
        AlipayTradePrecreateResponse response = null;
        try {
            AlipayClient alipayClient = new DefaultAlipayClient(config.initConfig());
            AlipayTradePrecreateRequest request = new AlipayTradePrecreateRequest();
            AlipayTradePrecreateModel model = new AlipayTradePrecreateModel();
            model.setOutTradeNo(bo.getTradeNo());
            model.setTotalAmount(bo.getAmount().toString());
            model.setSubject(bo.getProductName());
            model.setProductCode(QR_CODE_OFFLINE);
            request.setBizModel(model);
            request.setNotifyUrl(config.noticeURLPayable);
            log.debug("AlipayPaymentService transfer AlipayTradePrecreateRequest:{},tradeNo{}", JsonUtil.toJsonString(request), bo.getTradeNo());
            response = alipayClient.certificateExecute(request);
            log.debug("AlipayPaymentService transfer AlipayTradePrecreateResponse:{},tradeNo{}", JsonUtil.toJsonString(response), bo.getTradeNo());
        } catch (AlipayApiException e) {
            log.error("");
            throw new ServiceException(e.getMessage());
        }
        return response.getQrCode();
    }

    @Override
    public ApiResponseDTO transfer(TransferBO bo) {
        ApiResponseDTO dto;
        try {
            AlipayClient alipayClient = new DefaultAlipayClient(config.initConfig());
            AlipayFundTransUniTransferRequest request = new AlipayFundTransUniTransferRequest();
            AlipayFundTransUniTransferModel model = new AlipayFundTransUniTransferModel();
            model.setOutBizNo(bo.getTransferNO());
            model.setTransAmount(bo.getTransferAmount().setScale(2, RoundingMode.DOWN).toString());
            model.setBizScene(TRANSFER_BIZSCENE);
            model.setProductCode(TRANSFER_PRODUCT_CODE);
            model.setOrderTitle(bo.getTransferRemark());
            Participant payeeInfo = new Participant();
            payeeInfo.setIdentityType(IDENTITY_TYPE);
            payeeInfo.setIdentity(bo.getPayeeSign());
            payeeInfo.setName(bo.getPayee());
            model.setPayeeInfo(payeeInfo);
            request.setBizModel(model);
            request.setNotifyUrl(config.noticeURLTransfer);
            AlipayFundTransUniTransferResponse response = alipayClient.certificateExecute(request);
            log.info("AlipayPaymentService transfer AlipayFundTransUniTransferRequest:{},tradeNo{}", JsonUtil.toJsonString(request), bo.getTransferNO());
            log.info("AlipayPaymentService transfer AlipayFundTransUniTransferResponse:{},tradeNo{}", JsonUtil.toJsonString(response), bo.getTransferNO());
            dto = ApiResponseDTO.builder().success(response.isSuccess())
                    .tradeNo(response.getOutBizNo())
                    .apiCode(response.getPayFundOrderId())
                    //  .apiTime(response.getTransDate())  // 转成date
                    .failReason(response.getSubMsg()).build();
        } catch (AlipayApiException e) {
            throw new ServiceException(e.getMessage());
        }
        return dto;
    }

    @Override
    public ApiResponseDTO refund(RefundBO bo) {
        boolean result = false;
        try {
            AlipayClient alipayClient = new DefaultAlipayClient(config.initConfig());
            AlipayTradeRefundRequest request = new AlipayTradeRefundRequest();
            AlipayTradeRefundModel model = new AlipayTradeRefundModel();
            model.setOutTradeNo(bo.getTradeNo());
            model.setRefundAmount(bo.getRefundAmount().toString());
            model.setRefundReason(bo.getRefundRemark());
            if (bo.getRefundMode().equals(0)) {
                model.setOutRequestNo(bo.getRefundNo());
            }
            request.setBizModel(model);
            log.debug("AlipayPaymentService transfer AlipayTradeRefundRequest:{},tradeNo:{}", JsonUtil.toJsonString(request), bo.getRefundNo());
            AlipayTradeRefundResponse response = alipayClient.certificateExecute(request);
            log.debug("AlipayPaymentService transfer AlipayTradeRefundResponse:{},tradeNo:{}", JsonUtil.toJsonString(response), bo.getRefundNo());
            result = response.getMsg().equals("Success");
        } catch (AlipayApiException e) {
            throw new ServiceException(e.getMessage());
        }
        return null;
    }

    @Override
    public ApiResponseDTO payCallback(ApiCallbackRequest request) {
        Map<String, String[]> map = request.getRequest().getParameterMap();
        log.debug("AlipayPaymentService payCallback map{},{}", map.toString(), JsonUtil.toJsonString(map));
        return null;
    }

    @Override
    public ApiResponseDTO transferCallback(ApiCallbackRequest request) {
        String requestBody = AlipayValidate.checkSignAndGetBody(request.getRequest(), config);
        AlipayTransferCallbackInfoDTO info = null;
        try {
            JsonNode jsonNode = JsonUtil.getJsonNode(requestBody);
            info = JsonUtil.readValue(jsonNode, AlipayTransferCallbackInfoDTO.class);
            log.info("AlipayService transferCallback requestBody:{}", requestBody);
            boolean success = Objects.equals(AlipayApiTransferStatus.SUCCESS.getName(), info.getStatus());
            return new ApiResponseDTO(success, info.getOutBizNo(), info.getPayFundOrderId(), new Date(), info.getStatus());
        } catch (Exception e) {
            log.error("AlipayService transferCallback requestBody:{},response:{}", requestBody, info, e);
            assert info != null;
            return new ApiResponseDTO(false, info.getOutBizNo(), info.getPayFundOrderId(), new Date(), e.getMessage());
        }
    }

    @Override
    public ApiResponseDTO refundCallback(ApiCallbackRequest request) {
        return null;
    }

    @Override
    public ApiTransferResponse transferInfo(String payoutCode) {
        AlipayTransferSelectResponse transferSelectResponse = new AlipayTransferSelectResponse();
        try {
            AlipayClient alipayClient = new DefaultAlipayClient(config.initConfig());
            AlipayFundTransCommonQueryRequest request = new AlipayFundTransCommonQueryRequest();
            AlipayFundTransCommonQueryModel model = new AlipayFundTransCommonQueryModel();
            model.setOutBizNo(payoutCode);
            model.setProductCode(TRANSFER_PRODUCT_CODE);
            model.setBizScene(TRANSFER_BIZSCENE);
            request.setBizModel(model);
            log.info("AlipayPaymentService transferInfo AlipayFundTransCommonQueryRequest:{}", JsonUtil.toJsonString(request));
            AlipayFundTransCommonQueryResponse response = alipayClient.certificateExecute(request);
            log.info("AlipayPaymentService transferInfo AlipayFundTransCommonQueryResponse:{}", JsonUtil.toJsonString(response));
            BeanUtils.clone(response, transferSelectResponse);
        } catch (AlipayApiException e) {
            throw new RuntimeException(e);
        }
        if (!BeanUtils.equals(transferSelectResponse.getStatus(), AlipayApiTransferStatus.SUCCESS.getName()
                , AlipayApiTransferStatus.FAIL.getName(), AlipayApiTransferStatus.CLOSED.getName())) {
            return null;
        }
        return ApiTransferResponse.builder().transferNo(transferSelectResponse.getOutBizNo())
                .success(Objects.equals(AlipayApiTransferStatus.SUCCESS.getName(), transferSelectResponse.getStatus()))
                .outTradeNo(transferSelectResponse.getOutBizNo())
                .transferAmount(new BigDecimal(transferSelectResponse.getTransAmount()))
                .transferNo(transferSelectResponse.getOrderId())
                .transferTime(TimeUtils.dateTime(TimeUtils.YYYY_MM_DD_T_HH_MM_SS_XXX, transferSelectResponse.getPayDate()))
                //.status(transferSelectResponse.getStatus())
                .remark(transferSelectResponse.getMsg())
                .build();
    }

    @Override
    public boolean cancelTransfer(String payoutCode) {
        return false;
    }
}
