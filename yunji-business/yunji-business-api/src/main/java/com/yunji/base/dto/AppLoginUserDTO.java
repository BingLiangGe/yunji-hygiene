package com.yunji.base.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @Package com.yunji.user.domain
 * FileName:	LoginStaff.java
 * Copyright:	Copyright © 2024 云集互联 All Rights Reserved
 * Company:		云集互联
 * @version: 1.0
 * @since: JDK 1.8.0_202
 * Create at:   2024-04-07 01:35:08
 * Description:
 * 员工登录参数
 * Modification History:
 * Author					Date					Version         Description
 * -------------------------------------------------------------------------------------
 * HuaAo0803@163.com	2024-04-07 01:35:08     1.0             1.0 Version
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AppLoginUserDTO implements Serializable {
    private static final long serialVersionUID = -4209459748343929175L;

    @NotNull
    @ApiModelProperty("登陆账号")
    private String account;

    @NotNull
    @ApiModelProperty("登录密码")
    private String password;

    @NotNull
    @ApiModelProperty("用户类型")
    private String userType;

}
