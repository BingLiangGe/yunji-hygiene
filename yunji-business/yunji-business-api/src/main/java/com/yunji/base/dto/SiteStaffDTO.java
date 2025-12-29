package com.yunji.base.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * @version 1.0
 * @Project yunji-hygiene
 * @Package com.yunji.user.dto
 * @FileName SiteStaffDTO.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-06-03 14:39:20
 * @Description 站点员工请求信息
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * HuaAo0803@163.com	2024-06-03 14:39:20		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
@Data
@ApiModel(value = "站点员工请求信息", description = "站点员工请求信息")
public class SiteStaffDTO implements Serializable {
    private static final long serialVersionUID = 9216254850834561313L;

    @ApiModelProperty(value = "站点ID", required = true)
    private Long siteId;

    @ApiModelProperty(value = "员工ID数组", required = true)
    private Long[] staffId;
}