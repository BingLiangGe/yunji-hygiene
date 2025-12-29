package com.yunji.common.model.dto;

import com.yunji.common.model.enums.LoginClientTypeEnum;

/**
 * @author : peter-zhu
 * @date : 2025/8/6 10:57
 * @description : TODO
 **/
public interface ILoginCommonDTO {
    LoginClientTypeEnum getLoginClient();

    void setLoginClient(LoginClientTypeEnum loginClient);
}
