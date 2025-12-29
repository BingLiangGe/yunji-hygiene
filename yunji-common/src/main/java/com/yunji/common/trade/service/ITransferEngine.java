package com.yunji.common.trade.service;

import com.yunji.common.trade.entity.response.ApiTransferResponse;

public interface ITransferEngine {

    ApiTransferResponse transferInfo(String payoutCode);

    boolean cancelTransfer(String payoutCode);


}
