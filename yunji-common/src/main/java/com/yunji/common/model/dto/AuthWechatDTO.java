package com.yunji.common.model.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;


/**
 * @Package com.yunji.user
 * FileName:	Wechat.java
 * Copyright:	Copyright © 2024 云集互联 All Rights Reserved
 * Company:		云集互联
 * @version: 1.0
 * @since: JDK 1.8.0_202
 * Create at:   2024-04-06 23:25:45
 * Description:
 * 微信登录信息
 * Modification History:
 * Author					Date					Version         Description
 * -------------------------------------------------------------------------------------
 * HuaAo0803@163.com	2024-04-06 23:25:45             1.0						1.0 Version
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthWechatDTO implements Serializable {
    private static final long serialVersionUID = -3709418248520722632L;

    @NotNull(message = "loginClientType为null 用户端传CUSTOMER_APP 代理网点员工传SYSTEM_APP")
    private String loginClientType;
    /**
     * 登录时获取的 code 前端提供
     */
    @ApiModelProperty("微信code")
    @NotBlank(message = "wechat js code 不能为空")
    private String code;

    /**
     * 包括敏感数据在内的完整用户信息的加密数据 - 手机号
     */
    @ApiModelProperty("包括敏感数据在内的完整用户信息的加密数据")
    @NotBlank(message = "phoneEncryptedData 不能为空")
    private String phoneEncryptedData;

    /**
     * 加密算法的初始向量 - 手机号
     */
    @ApiModelProperty("加密算法的初始向量 - 手机号")
    @NotBlank(message = "userinfoEncryptedData 不能为空")
    private String phoneIv;


    /**
     * 包括敏感数据在内的完整用户信息的加密数据
     */
    @ApiModelProperty("包括敏感数据在内的完整用户信息的加密数据据")
    //@NotBlank(message = "userinfoEncryptedData 不能为空")
    private String userinfoEncryptedData;

    /**
     * 加密算法的初始向量
     */
    @ApiModelProperty("加密算法的初始向量")
    //@NotBlank(message = "userinfoIv 不能为空")
    private String userinfoIv;

    /**
     * 用户信息对象，不包含 openid 等敏感信息
     */
    //@NotBlank(message = "userInfo 不能为空")
    @ApiModelProperty("用户信息对象，不包含 openid 等敏感信息")
    private String userInfo;
}
