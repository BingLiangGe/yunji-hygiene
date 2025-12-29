package com.yunji.common.model.dto;

import lombok.Data;

/**
 * @author : peter-zhu
 * @date : 2025/8/6 10:10
 * @description : TODO
 **/
@Data
public class WechatNoAuthBody {
    private WechatLoginBody wechatLoginBody;
    private boolean noAuth;

    public WechatNoAuthBody(boolean noAuth, WechatLoginBody wechatLoginBody) {
        this.noAuth = noAuth;
        this.wechatLoginBody = wechatLoginBody;
    }
}