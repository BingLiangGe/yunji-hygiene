package com.yunji.base.dto;

import com.yunji.common.annotation.Excel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @version 1.0
 * @Project yunji-hygiene
 * @Package com.yunji.user.dto
 * @FileName UserDTO.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-08-21 11:01:46
 * @Description 多账户新增请求参数
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * HuaAo0803@163.com	2024-08-21 11:01:46		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
@Data
public class UserDTO implements Serializable {
    private static final long serialVersionUID = 2020873184150479019L;

    @ApiModelProperty(value = "登录名称", required = true)
    @Excel(name = "登录名称")
    private Long userId;

    @ApiModelProperty(value = "用户名称", required = true)
    @Excel(name = "用户名称")
    private String nickName;

    @ApiModelProperty("用户头像")
    private String avatar;

    @ApiModelProperty(value = "密码")
    private String password;

    @ApiModelProperty("用户性别")
    @Excel(name = "用户性别", readConverterExp = "0=男,1=女,2=未知")
    private String sex;

    @ApiModelProperty(value = "手机号码", required = true)
    @Excel(name = "手机号码", cellType = Excel.ColumnType.TEXT)
    private String phonenumber;

    @ApiModelProperty("账号状态(0:正常;1:停用)")
    @Excel(name = "帐号状态", readConverterExp = "0:正常;1:停用")
    private Integer status;

    @ApiModelProperty("角色组")
    private Long[] roleIds;

}