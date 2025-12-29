package com.yunji.common.model.vo;

import com.yunji.common.model.dto.LoginInfo;
import lombok.Data;

/**
 * @author : peter-zhu
 * @date : 2025/8/5 09:17
 * @description : TODO
 **/
@Data
public class LoginResponseVO {
    private Long userId;
    private LoginInfo userInfo;
    private String tokenHead;
    private String token;

    public LoginResponseVO(Long userId, LoginInfo userInfo, String tokenHead, String token) {
        this.userInfo = userInfo;
        this.token = token;
        this.tokenHead = tokenHead;
        this.userId = userId;
    }
}
