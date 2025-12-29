package com.yunji.common.trade.service;


import com.yunji.common.trade.entity.response.LoginResponse;

import java.util.Map;

public interface ILoginEngine {

    Map<String, Object> getLoginCode();

    LoginResponse qrcodeLogin(String code, String state);

}
