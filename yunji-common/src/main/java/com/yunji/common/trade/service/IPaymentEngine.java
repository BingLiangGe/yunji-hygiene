package com.yunji.common.trade.service;


import com.yunji.common.trade.entity.bo.PayBO;
import com.yunji.common.trade.entity.bo.QrCodePayBO;
import com.yunji.common.trade.entity.bo.RefundBO;
import com.yunji.common.trade.entity.bo.TransferBO;
import com.yunji.common.trade.entity.dto.ApiResponseDTO;
import com.yunji.common.trade.entity.request.ApiCallbackRequest;

public interface IPaymentEngine {

    Integer getMineType();

    <T> T prePay(PayBO bo, Class<T> cls);

    String generatePayQrCode(QrCodePayBO bo);

    ApiResponseDTO transfer(TransferBO bo);

    ApiResponseDTO refund(RefundBO bo);

    ApiResponseDTO payCallback(ApiCallbackRequest request);

    ApiResponseDTO transferCallback(ApiCallbackRequest request);

    ApiResponseDTO refundCallback(ApiCallbackRequest request);
}
