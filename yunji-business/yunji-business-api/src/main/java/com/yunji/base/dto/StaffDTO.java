package com.yunji.base.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @version 1.0
 * @Project yunji-hygiene
 * @Package com.yunji.user.dto
 * @FileName StaffDTO.java
 * @Copyright Copyright © 2024 云集互联. All Rights Reserved
 * Company		com
 * @CreateTime 2024-06-03 17:36:29
 * @Description 员工请求信息
 * @Modification Author                    History Time			Version				Description
 * --------------------------------------------------------------------------------
 * HuaAo0803@163.com	2024-06-03 17:36:29		1.0					1.0 Version
 * @since JDK 1.8.0_202
 */
@Data
@ApiModel(value = "员工请求信息", description = "员工请求信息")
public class StaffDTO implements Serializable {
    private static final long serialVersionUID = 1100083675642241066L;
    @NotNull(message = "员工登录账户不能为空")
    @ApiModelProperty("员工ID")
    private Long id;

    @ApiModelProperty(value = "员工电话", required = true)
    private String staffId;

    @ApiModelProperty(value = "员工昵称/真实姓名", required = true)
    private String staffName;

    @ApiModelProperty("员工性别 0-男 1-女")
    private Integer sex;

    @ApiModelProperty("员工年龄")
    private Integer age;

    @ApiModelProperty("站点ID")
    private Long siteId;

    @ApiModelProperty("站点名称")
    private String siteName;

    @ApiModelProperty("管理区域")
    private String manageRegion;

    @ApiModelProperty("分成比例/每笔金额")
    private BigDecimal scaleRatio;

    @ApiModelProperty("状态 0-正常 1-停用")
    private Integer status;
}